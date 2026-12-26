import {
  collection,
  doc,
  getDoc,
  getDocs,
  orderBy,
  query,
  serverTimestamp,
  setDoc,
  Timestamp,
  updateDoc,
  where,
  writeBatch,
} from 'firebase/firestore';
import { auth, db } from '../config/firebase';
import type {
  Complaint,
  ComplaintDetail,
  ComplaintUpdate,
  CreateComplaintInput,
  StaffMember,
  Status,
} from '../types';

export interface ComplaintQueryParams {
  status?: string;
  category?: string;
  q?: string;
}

function toIsoString(value: unknown): string {
  if (value instanceof Timestamp) {
    return value.toDate().toISOString();
  }
  if (value && typeof value === 'object' && 'toDate' in value && typeof (value as any).toDate === 'function') {
    return (value as any).toDate().toISOString();
  }
  if (typeof value === 'string' && value.length > 0) {
    return value;
  }
  return new Date().toISOString();
}

function parseStatus(raw: unknown): Status {
  if (raw === 'IN_PROGRESS' || raw === 'RESOLVED' || raw === 'PENDING') {
    return raw;
  }
  return 'PENDING';
}

async function resolveUserName(userId: string, cache: Map<string, string | null>): Promise<string | null> {
  if (!userId) return null;
  if (cache.has(userId)) {
    return cache.get(userId) ?? null;
  }
  try {
    const snap = await getDoc(doc(db, 'users', userId));
    const name = snap.exists() ? ((snap.data().name as string) || null) : null;
    cache.set(userId, name);
    return name;
  } catch {
    cache.set(userId, null);
    return null;
  }
}

export async function getComplaints(params: ComplaintQueryParams): Promise<Complaint[]> {
  const snapshot = await getDocs(collection(db, 'complaints'));
  const nameCache = new Map<string, string | null>();

  const items: Complaint[] = await Promise.all(
    snapshot.docs.map(async (d) => {
      const data = d.data();
      const userId = (data.userId as string) || '';
      const studentName = await resolveUserName(userId, nameCache);
      return {
        complaintId: (data.complaintId as string) || d.id,
        userId,
        studentName,
        category: (data.category as string) || 'Other',
        title: (data.title as string) || '',
        description: (data.description as string) || '',
        imageUrl: (data.imageUrl as string | null) ?? null,
        location: (data.location as string) || '',
        status: parseStatus(data.status),
        assignedStaff: (data.assignedStaff as string | null) ?? null,
        createdAt: toIsoString(data.createdAt),
      };
    }),
  );

  items.sort((a, b) => b.createdAt.localeCompare(a.createdAt));

  const statusFilter = params.status?.trim();
  const categoryFilter = params.category?.trim().toLowerCase();
  const needle = params.q?.trim().toLowerCase();

  return items.filter((item) => {
    if (statusFilter && item.status !== statusFilter) return false;
    if (categoryFilter && item.category.toLowerCase() !== categoryFilter) return false;
    if (needle) {
      const hay = [item.title, item.location, item.category, item.studentName ?? '', item.complaintId]
        .join(' ')
        .toLowerCase();
      if (!hay.includes(needle)) return false;
    }
    return true;
  });
}

export async function getComplaint(id: string): Promise<ComplaintDetail> {
  const snap = await getDoc(doc(db, 'complaints', id));
  if (!snap.exists()) {
    throw new Error(`Complaint '${id}' not found.`);
  }
  const data = snap.data();
  const userId = (data.userId as string) || '';
  const studentName = await resolveUserName(userId, new Map());

  const updatesQuery = query(
    collection(db, 'complaintUpdates'),
    where('complaintId', '==', id),
  );
  const updatesSnap = await getDocs(updatesQuery);
  const updates: ComplaintUpdate[] = updatesSnap.docs
    .map((u) => {
      const uData = u.data();
      return {
        updateId: (uData.updateId as string) || u.id,
        status: parseStatus(uData.status),
        remarks: (uData.remarks as string) || '',
        updatedAt: toIsoString(uData.updatedAt),
      };
    })
    .sort((a, b) => b.updatedAt.localeCompare(a.updatedAt));

  return {
    complaintId: (data.complaintId as string) || snap.id,
    userId,
    studentName,
    category: (data.category as string) || 'Other',
    title: (data.title as string) || '',
    description: (data.description as string) || '',
    imageUrl: (data.imageUrl as string | null) ?? null,
    location: (data.location as string) || '',
    status: parseStatus(data.status),
    assignedStaff: (data.assignedStaff as string | null) ?? null,
    createdAt: toIsoString(data.createdAt),
    updates,
  };
}

export async function createComplaint(input: CreateComplaintInput): Promise<string> {
  const currentUser = auth.currentUser;
  if (!currentUser) {
    throw new Error('You must be signed in to add a complaint.');
  }

  const ref = doc(collection(db, 'complaints'));
  await setDoc(ref, {
    complaintId: ref.id,
    userId: currentUser.uid,
    category: input.category,
    title: input.title.trim(),
    description: input.description.trim(),
    location: input.location.trim(),
    imageUrl: input.imageUrl ?? null,
    status: 'PENDING',
    assignedStaff: null,
    assignedStaffPhone: null,
    createdAt: serverTimestamp(),
  });
  return ref.id;
}

export async function updateComplaintStatus(
  id: string,
  status: Status,
  remarks: string,
): Promise<void> {
  const currentUser = auth.currentUser;
  if (!currentUser) {
    throw new Error('You must be signed in as admin.');
  }

  const complaintRef = doc(db, 'complaints', id);
  const complaintSnap = await getDoc(complaintRef);
  if (!complaintSnap.exists()) {
    throw new Error(`Complaint '${id}' not found.`);
  }
  const ownerId = (complaintSnap.data().userId as string) || '';
  const complaintTitle = (complaintSnap.data().title as string)?.trim() || 'Your complaint';
  const complaintLocation = (complaintSnap.data().location as string)?.trim() || '';

  const batch = writeBatch(db);
  batch.update(complaintRef, { status });

  const updateRef = doc(collection(db, 'complaintUpdates'));
  batch.set(updateRef, {
    updateId: updateRef.id,
    complaintId: id,
    adminId: currentUser.uid,
    status,
    remarks: remarks.trim(),
    updatedAt: serverTimestamp(),
  });

  if (ownerId) {
    const statusLabel =
      status === 'IN_PROGRESS'
        ? 'In Progress'
        : status === 'RESOLVED'
          ? 'Resolved'
          : 'Pending';
    const notifRef = doc(collection(db, 'notifications'));
    batch.set(notifRef, {
      notificationId: notifRef.id,
      userId: ownerId,
      complaintId: id,
      title: complaintTitle,
      status,
      location: complaintLocation || null,
      message: `"${complaintTitle}" — Status: ${statusLabel}`,
      isRead: false,
      createdAt: serverTimestamp(),
    });
  }

  await batch.commit();
}

export async function assignComplaintStaff(
  id: string,
  staffName: string,
  staffPhone?: string,
): Promise<void> {
  const complaintRef = doc(db, 'complaints', id);
  const complaintSnap = await getDoc(complaintRef);
  const complaintTitle = (complaintSnap.data()?.title as string)?.trim() || 'New Complaint';
  const complaintLocation = (complaintSnap.data()?.location as string)?.trim() || '';

  await updateDoc(complaintRef, {
    assignedStaff: staffName.trim(),
    assignedStaffPhone: staffPhone?.trim() ?? null,
  });

  // Notify the assigned staff member via Firestore notifications collection
  try {
    const staffSnap = await getDocs(collection(db, 'staff'));
    const match = staffSnap.docs.find(
      (d) => ((d.data().name as string) || '').trim().toLowerCase() === staffName.trim().toLowerCase(),
    );
    const staffUid = (match?.data().userId as string) || match?.id;
    if (staffUid) {
      const notifRef = doc(collection(db, 'notifications'));
      await setDoc(notifRef, {
        notificationId: notifRef.id,
        userId: staffUid,
        complaintId: id,
        title: complaintTitle,
        location: complaintLocation || null,
        message: complaintLocation
          ? `Assigned to you: "${complaintTitle}" • Location: ${complaintLocation}`
          : `Assigned to you: "${complaintTitle}"`,
        isRead: false,
        createdAt: serverTimestamp(),
      });
    }
  } catch {
    // Non-blocking notification failure
  }
}

export async function getStaffList(): Promise<StaffMember[]> {
  const byKey = new Map<string, StaffMember>();

  const staffSnap = await getDocs(collection(db, 'staff'));
  staffSnap.docs.forEach((d) => {
    const data = d.data();
    const name = (data.name as string) || '';
    if (name) {
      const deptStr = (data.department as string) || 'General';
      const deptArr = Array.isArray(data.departments)
        ? (data.departments as string[])
        : deptStr.split(',').map((s) => s.trim()).filter(Boolean);
      byKey.set(d.id, {
        userId: (data.userId as string) || d.id,
        name,
        email: (data.email as string) || undefined,
        department: deptStr,
        departments: deptArr,
        phone: (data.phone as string) || '',
      });
    }
  });

  try {
    const usersSnap = await getDocs(collection(db, 'users'));
    usersSnap.docs.forEach((d) => {
      const data = d.data();
      if (data.role === 'STAFF' && data.approvalStatus === 'APPROVED') {
        const name = (data.name as string) || '';
        const uid = (data.userId as string) || d.id;
        if (name && !byKey.has(uid)) {
          const deptStr = (data.department as string) || 'General';
          const deptArr = Array.isArray(data.departments)
            ? (data.departments as string[])
            : deptStr.split(',').map((s) => s.trim()).filter(Boolean);
          byKey.set(uid, {
            userId: uid,
            name,
            email: (data.email as string) || undefined,
            department: deptStr,
            departments: deptArr,
            phone: (data.phone as string) || '',
          });
        }
      }
    });
  } catch {
    // Non-admin callers may not have permission to read all users
  }

  return Array.from(byKey.values());
}

export async function getMyComplaints(userId: string): Promise<Complaint[]> {
  if (!userId) return [];
  const qRef = query(
    collection(db, 'complaints'),
    where('userId', '==', userId),
  );
  const snapshot = await getDocs(qRef);
  return snapshot.docs
    .map((d) => {
      const data = d.data();
      return {
        complaintId: (data.complaintId as string) || d.id,
        userId: (data.userId as string) || userId,
        studentName: null,
        category: (data.category as string) || 'Other',
        title: (data.title as string) || '',
        description: (data.description as string) || '',
        imageUrl: (data.imageUrl as string | null) ?? null,
        location: (data.location as string) || '',
        status: parseStatus(data.status),
        assignedStaff: (data.assignedStaff as string | null) ?? null,
        createdAt: toIsoString(data.createdAt),
      };
    })
    .sort((a, b) => b.createdAt.localeCompare(a.createdAt));
}

export async function getAssignedComplaints(staffName: string): Promise<Complaint[]> {
  if (!staffName.trim()) return [];
  const all = await getComplaints({});
  const target = staffName.trim().toLowerCase();
  return all.filter((c) => (c.assignedStaff ?? '').trim().toLowerCase() === target);
}
