import {
  createUserWithEmailAndPassword,
  onAuthStateChanged,
  signInWithEmailAndPassword,
  signOut,
  updateProfile,
  type Unsubscribe,
} from 'firebase/auth';
import { doc, getDoc, serverTimestamp, setDoc } from 'firebase/firestore';
import { auth, db } from '../config/firebase';
import type { ApprovalStatus, LoginResponse, RegisterInput, Role, User } from '../types';

export const BOOTSTRAP_ADMIN_UID = 'QXGYPZiA2TSQMlC48TqeFInrNsH2';

function formatAuthError(err: any): string {
  const code = err?.code as string | undefined;
  switch (code) {
    case 'auth/invalid-credential':
    case 'auth/wrong-password':
    case 'auth/user-not-found':
    case 'auth/invalid-email':
      return 'Invalid email or password.';
    case 'auth/email-already-in-use':
      return 'An account with this email already exists.';
    case 'auth/weak-password':
      return 'Password must be at least 6 characters.';
    case 'auth/too-many-requests':
      return 'Too many failed attempts. Please try again later.';
    case 'auth/network-request-failed':
      return 'Network error. Please check your internet connection.';
    default:
      return err?.message || 'Authentication failed. Please try again.';
  }
}

function parseRole(raw: unknown): Role {
  if (raw === 'ADMIN' || raw === 'STAFF' || raw === 'STUDENT') return raw;
  return 'STUDENT';
}

function parseApprovalStatus(raw: unknown, role: Role): ApprovalStatus {
  if (raw === 'APPROVED' || raw === 'REJECTED' || raw === 'PENDING') return raw;
  return role === 'ADMIN' ? 'APPROVED' : 'PENDING';
}

async function fetchOrBootstrapUserProfile(uid: string, fallbackEmail: string): Promise<User> {
  const userRef = doc(db, 'users', uid);
  const snap = await getDoc(userRef);

  if (!snap.exists()) {
    if (uid === BOOTSTRAP_ADMIN_UID) {
      const adminProfile: User = {
        userId: uid,
        name: 'CampusCare Admin',
        email: fallbackEmail || 'admin@campus.edu',
        phone: '',
        role: 'ADMIN',
        approvalStatus: 'APPROVED',
      };
      await setDoc(userRef, {
        ...adminProfile,
        createdAt: serverTimestamp(),
      });
      return adminProfile;
    }
    throw new Error(`User profile not found in Firestore (users/${uid}).`);
  }

  const data = snap.data();
  const role: Role = uid === BOOTSTRAP_ADMIN_UID ? 'ADMIN' : parseRole(data.role);
  const approvalStatus: ApprovalStatus =
    uid === BOOTSTRAP_ADMIN_UID ? 'APPROVED' : parseApprovalStatus(data.approvalStatus, role);

  return {
    userId: (data.userId as string) || uid,
    name: (data.name as string) || fallbackEmail.split('@')[0] || 'User',
    email: (data.email as string) || fallbackEmail,
    phone: (data.phone as string | undefined) || undefined,
    studentId: (data.studentId as string | undefined) || undefined,
    department: (data.department as string | undefined) || undefined,
    role,
    approvalStatus,
  };
}

export async function registerApi(input: RegisterInput): Promise<void> {
  try {
    const credential = await createUserWithEmailAndPassword(
      auth,
      input.email.trim(),
      input.password,
    );
    const fbUser = credential.user;
    await updateProfile(fbUser, { displayName: input.name.trim() }).catch(() => {});

    const depts =
      input.departments && input.departments.length > 0
        ? input.departments.map((d) => d.trim()).filter(Boolean)
        : input.department?.trim()
          ? [input.department.trim()]
          : ['General'];

    await setDoc(doc(db, 'users', fbUser.uid), {
      userId: fbUser.uid,
      name: input.name.trim(),
      email: input.email.trim(),
      phone: input.phone.trim(),
      studentId: input.role === 'STUDENT' ? (input.studentId?.trim() || null) : null,
      department: depts.join(', '),
      departments: depts,
      role: input.role,
      approvalStatus: 'PENDING',
      fcmToken: null,
      createdAt: serverTimestamp(),
    });

    await signOut(auth);
  } catch (err: any) {
    throw new Error(formatAuthError(err));
  }
}

export async function loginApi(email: string, password: string): Promise<LoginResponse> {
  try {
    const credential = await signInWithEmailAndPassword(auth, email.trim(), password);
    const fbUser = credential.user;
    const profile = await fetchOrBootstrapUserProfile(fbUser.uid, fbUser.email ?? email.trim());

    if (profile.role !== 'ADMIN') {
      if (profile.approvalStatus === 'PENDING') {
        await signOut(auth);
        throw new Error('Your account is pending admin approval. Please wait for an admin to approve your account.');
      }
      if (profile.approvalStatus === 'REJECTED') {
        await signOut(auth);
        throw new Error('Your account request was rejected by admin.');
      }
    }

    const token = await fbUser.getIdToken();
    return {
      token,
      role: profile.role,
      userId: profile.userId,
      name: profile.name,
      email: profile.email,
      phone: profile.phone,
      studentId: profile.studentId,
      department: profile.department,
      approvalStatus: profile.approvalStatus ?? 'APPROVED',
    };
  } catch (err: any) {
    throw new Error(formatAuthError(err));
  }
}

export async function logoutApi(): Promise<void> {
  await signOut(auth);
}

export function subscribeAuthState(
  onAuthenticated: (token: string, user: User) => void,
  onSignedOut: () => void,
): Unsubscribe {
  return onAuthStateChanged(auth, async (fbUser) => {
    if (!fbUser) {
      onSignedOut();
      return;
    }
    try {
      const profile = await fetchOrBootstrapUserProfile(fbUser.uid, fbUser.email ?? '');
      if (profile.role !== 'ADMIN' && profile.approvalStatus !== 'APPROVED') {
        await signOut(auth);
        onSignedOut();
        return;
      }
      const token = await fbUser.getIdToken();
      onAuthenticated(token, profile);
    } catch {
      onSignedOut();
    }
  });
}
