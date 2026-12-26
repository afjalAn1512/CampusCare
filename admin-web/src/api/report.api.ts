import { collection, getDocs } from 'firebase/firestore';
import { db } from '../config/firebase';
import type { ReportSummary } from '../types';

export async function getReportSummary(): Promise<ReportSummary> {
  const [complaintsSnap, categoriesSnap] = await Promise.all([
    getDocs(collection(db, 'complaints')),
    getDocs(collection(db, 'categories')).catch(() => null),
  ]);

  const byCategory: Record<string, number> = {};
  categoriesSnap?.forEach((cDoc) => {
    const name = (cDoc.data().name as string)?.trim();
    if (name) byCategory[name] = 0;
  });

  let pending = 0;
  let inProgress = 0;
  let resolved = 0;

  complaintsSnap.forEach((docSnap) => {
    const data = docSnap.data();
    const status = data.status as string | undefined;
    if (status === 'IN_PROGRESS') inProgress += 1;
    else if (status === 'RESOLVED') resolved += 1;
    else pending += 1;

    const category = ((data.category as string) || 'Other').trim();
    byCategory[category] = (byCategory[category] ?? 0) + 1;
  });

  return {
    total: complaintsSnap.size,
    pending,
    inProgress,
    resolved,
    byCategory,
  };
}
