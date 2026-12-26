import { doc, getDoc, serverTimestamp, setDoc } from 'firebase/firestore';
import { db } from '../config/firebase';

export interface MaintenanceConfig {
  enabled: boolean;
  title: string;
  message: string;
  estimatedTime: string;
}

export const DEFAULT_MAINTENANCE_CONFIG: MaintenanceConfig = {
  enabled: false,
  title: 'Under Maintenance',
  message:
    'CampusCare is currently undergoing scheduled maintenance. Please check back shortly.',
  estimatedTime: '',
};

export async function getMaintenanceConfig(): Promise<MaintenanceConfig> {
  const snap = await getDoc(doc(db, 'appConfig', 'maintenance'));
  if (!snap.exists()) {
    return DEFAULT_MAINTENANCE_CONFIG;
  }
  const data = snap.data();
  return {
    enabled: Boolean(data.enabled),
    title: (data.title as string)?.trim() || DEFAULT_MAINTENANCE_CONFIG.title,
    message: (data.message as string)?.trim() || DEFAULT_MAINTENANCE_CONFIG.message,
    estimatedTime: (data.estimatedTime as string) || '',
  };
}

export async function updateMaintenanceConfig(config: MaintenanceConfig): Promise<void> {
  await setDoc(doc(db, 'appConfig', 'maintenance'), {
    enabled: config.enabled,
    title: config.title.trim() || DEFAULT_MAINTENANCE_CONFIG.title,
    message: config.message.trim() || DEFAULT_MAINTENANCE_CONFIG.message,
    estimatedTime: config.estimatedTime.trim(),
    updatedAt: serverTimestamp(),
  });
}
