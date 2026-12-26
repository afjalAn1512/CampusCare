import { createUserWithEmailAndPassword, signOut, updateProfile } from 'firebase/auth';
import {
  collection,
  doc,
  getDoc,
  getDocs,
  serverTimestamp,
  setDoc,
  Timestamp,
  updateDoc,
} from 'firebase/firestore';
import { db, getSecondaryAuth } from '../config/firebase';
import type { ApprovalStatus, Role, User } from '../types';

export interface CreateStaffInput {
  name: string;
  email: string;
  phone: string;
  departments: string[];
  password: string;
}

export interface UpdateStaffInput {
  userId: string;
  name: string;
  email?: string;
  phone: string;
  departments: string[];
}

function toIsoString(value: unknown): string {
  if (value instanceof Timestamp) return value.toDate().toISOString();
  if (value && typeof value === 'object' && 'toDate' in value && typeof (value as any).toDate === 'function') {
    return (value as any).toDate().toISOString();
  }
  if (typeof value === 'string' && value.length > 0) return value;
  return new Date().toISOString();
}

export async function getAllUsers(): Promise<User[]> {
  const snapshot = await getDocs(collection(db, 'users'));
  return snapshot.docs
    .map((d) => {
      const data = d.data();
      const role: Role =
        data.role === 'ADMIN' || data.role === 'STAFF' || data.role === 'STUDENT'
          ? data.role
          : 'STUDENT';
      const approvalStatus: ApprovalStatus =
        data.approvalStatus === 'APPROVED' ||
        data.approvalStatus === 'REJECTED' ||
        data.approvalStatus === 'PENDING'
          ? data.approvalStatus
          : role === 'ADMIN'
            ? 'APPROVED'
            : 'PENDING';

      return {
        userId: (data.userId as string) || d.id,
        name: (data.name as string) || '',
        email: (data.email as string) || '',
        phone: (data.phone as string | undefined) || undefined,
        studentId: (data.studentId as string | undefined) || undefined,
        department: (data.department as string | undefined) || undefined,
        role,
        approvalStatus,
        createdAt: toIsoString(data.createdAt),
      };
    })
    .sort((a, b) => (b.createdAt ?? '').localeCompare(a.createdAt ?? ''));
}

export async function updateUserApproval(
  userId: string,
  approvalStatus: ApprovalStatus,
): Promise<void> {
  const userRef = doc(db, 'users', userId);
  await updateDoc(userRef, { approvalStatus });

  if (approvalStatus === 'APPROVED') {
    const snap = await getDoc(userRef);
    const data = snap.data();
    if (data && data.role === 'STAFF') {
      const deptStr = (data.department as string) || 'General';
      const deptArr = Array.isArray(data.departments)
        ? (data.departments as string[])
        : deptStr.split(',').map((s) => s.trim()).filter(Boolean);
      await setDoc(doc(db, 'staff', userId), {
        userId,
        name: (data.name as string) || '',
        email: (data.email as string) || '',
        department: deptStr,
        departments: deptArr,
        phone: (data.phone as string) || '',
      });
    }
  }
}

export async function createStaffByAdmin(input: CreateStaffInput): Promise<void> {
  const secondaryAuth = getSecondaryAuth();
  try {
    const credential = await createUserWithEmailAndPassword(
      secondaryAuth,
      input.email.trim(),
      input.password,
    );
    const uid = credential.user.uid;
    await updateProfile(credential.user, { displayName: input.name.trim() }).catch(() => {});

    const depts = input.departments.map((d) => d.trim()).filter(Boolean);
    const deptJoined = depts.length > 0 ? depts.join(', ') : 'General';

    // Write using primary admin's Firestore session (db) so admin rules apply
    await setDoc(doc(db, 'users', uid), {
      userId: uid,
      name: input.name.trim(),
      email: input.email.trim(),
      phone: input.phone.trim(),
      studentId: null,
      department: deptJoined,
      departments: depts.length > 0 ? depts : ['General'],
      role: 'STAFF',
      approvalStatus: 'APPROVED',
      createdByAdmin: true,
      fcmToken: null,
      createdAt: serverTimestamp(),
    });

    await setDoc(doc(db, 'staff', uid), {
      userId: uid,
      name: input.name.trim(),
      email: input.email.trim(),
      department: deptJoined,
      departments: depts.length > 0 ? depts : ['General'],
      phone: input.phone.trim(),
    });
  } finally {
    await signOut(secondaryAuth).catch(() => {});
  }
}

export async function updateStaffByAdmin(input: UpdateStaffInput): Promise<void> {
  const depts = input.departments.map((d) => d.trim()).filter(Boolean);
  const deptJoined = depts.length > 0 ? depts.join(', ') : 'General';
  const finalDepts = depts.length > 0 ? depts : ['General'];

  await setDoc(
    doc(db, 'staff', input.userId),
    {
      userId: input.userId,
      name: input.name.trim(),
      email: input.email?.trim() || '',
      phone: input.phone.trim(),
      department: deptJoined,
      departments: finalDepts,
    },
    { merge: true },
  );

  const userRef = doc(db, 'users', input.userId);
  const userSnap = await getDoc(userRef);
  if (userSnap.exists()) {
    await updateDoc(userRef, {
      name: input.name.trim(),
      phone: input.phone.trim(),
      department: deptJoined,
      departments: finalDepts,
    });
  }
}
