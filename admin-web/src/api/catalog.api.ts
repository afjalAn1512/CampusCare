import {
  collection,
  deleteDoc,
  doc,
  getDocs,
  serverTimestamp,
  setDoc,
  Timestamp,
  updateDoc,
} from 'firebase/firestore';
import { db } from '../config/firebase';
import type {
  CategoryItem,
  CategoryLocationType,
  DepartmentItem,
  DepartmentType,
  RoomItem,
  RoomType,
  WashroomGender,
} from '../types';

function toIsoString(value: unknown): string {
  if (value instanceof Timestamp) return value.toDate().toISOString();
  if (value && typeof value === 'object' && 'toDate' in value && typeof (value as any).toDate === 'function') {
    return (value as any).toDate().toISOString();
  }
  if (typeof value === 'string' && value.length > 0) return value;
  return new Date().toISOString();
}

// ─── Categories ───────────────────────────────────────────────────────────────

export async function getCategories(): Promise<CategoryItem[]> {
  const snapshot = await getDocs(collection(db, 'categories'));
  return snapshot.docs
    .map((d) => {
      const data = d.data();
      return {
        categoryId: (data.categoryId as string) || d.id,
        name: (data.name as string) || '',
        locationType: ((data.locationType as CategoryLocationType) || 'TEXT'),
        createdAt: toIsoString(data.createdAt),
      };
    })
    .filter((c) => c.name.length > 0)
    .sort((a, b) => a.name.localeCompare(b.name));
}

export async function createCategory(
  name: string,
  locationType: CategoryLocationType,
): Promise<string> {
  const ref = doc(collection(db, 'categories'));
  await setDoc(ref, {
    categoryId: ref.id,
    name: name.trim(),
    locationType,
    createdAt: serverTimestamp(),
  });
  return ref.id;
}

export async function updateCategory(
  categoryId: string,
  name: string,
  locationType: CategoryLocationType,
): Promise<void> {
  await updateDoc(doc(db, 'categories', categoryId), {
    name: name.trim(),
    locationType,
  });
}

export async function deleteCategory(categoryId: string): Promise<void> {
  await deleteDoc(doc(db, 'categories', categoryId));
}

// ─── Rooms & Washrooms ────────────────────────────────────────────────────────

export interface RoomInput {
  type: RoomType;
  name: string;
  building?: string;
  gender?: WashroomGender;
}

export async function getRooms(): Promise<RoomItem[]> {
  const snapshot = await getDocs(collection(db, 'rooms'));
  return snapshot.docs
    .map((d) => {
      const data = d.data();
      return {
        roomId: (data.roomId as string) || d.id,
        type: ((data.type as RoomType) || 'CLASSROOM'),
        name: (data.name as string) || '',
        building: (data.building as string | undefined) || undefined,
        gender: (data.gender as WashroomGender | undefined) || undefined,
        createdAt: toIsoString(data.createdAt),
      };
    })
    .filter((r) => r.name.length > 0)
    .sort((a, b) => a.name.localeCompare(b.name));
}

export async function createRoom(input: RoomInput): Promise<string> {
  const ref = doc(collection(db, 'rooms'));
  await setDoc(ref, {
    roomId: ref.id,
    type: input.type,
    name: input.name.trim(),
    building: input.building?.trim() || null,
    gender: input.type === 'WASHROOM' ? (input.gender ?? 'Male') : null,
    createdAt: serverTimestamp(),
  });
  return ref.id;
}

export async function updateRoom(roomId: string, input: RoomInput): Promise<void> {
  await updateDoc(doc(db, 'rooms', roomId), {
    type: input.type,
    name: input.name.trim(),
    building: input.building?.trim() || null,
    gender: input.type === 'WASHROOM' ? (input.gender ?? 'Male') : null,
  });
}

export async function deleteRoom(roomId: string): Promise<void> {
  await deleteDoc(doc(db, 'rooms', roomId));
}

// ─── Departments (Student & Staff) ────────────────────────────────────────────

export async function getDepartments(type?: DepartmentType): Promise<DepartmentItem[]> {
  const snapshot = await getDocs(collection(db, 'departments'));
  return snapshot.docs
    .map((d) => {
      const data = d.data();
      return {
        departmentId: (data.departmentId as string) || d.id,
        name: (data.name as string) || '',
        type: ((data.type as DepartmentType) || 'STUDENT'),
        createdAt: toIsoString(data.createdAt),
      };
    })
    .filter((dept) => dept.name.length > 0 && (!type || dept.type === type))
    .sort((a, b) => a.name.localeCompare(b.name));
}

export async function createDepartment(name: string, type: DepartmentType): Promise<string> {
  const ref = doc(collection(db, 'departments'));
  await setDoc(ref, {
    departmentId: ref.id,
    name: name.trim(),
    type,
    createdAt: serverTimestamp(),
  });
  return ref.id;
}

export async function updateDepartment(
  departmentId: string,
  name: string,
  type: DepartmentType,
): Promise<void> {
  await updateDoc(doc(db, 'departments', departmentId), {
    name: name.trim(),
    type,
  });
}

export async function deleteDepartment(departmentId: string): Promise<void> {
  await deleteDoc(doc(db, 'departments', departmentId));
}
