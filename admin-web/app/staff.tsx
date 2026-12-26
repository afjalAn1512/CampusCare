import React, { useState } from 'react';
import {
  ActivityIndicator,
  Pressable,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';
import { Redirect, useRouter } from 'expo-router';
import { logoutApi } from '../src/api/auth.api';
import { ComplaintLocationFields } from '../src/components/ComplaintLocationFields';
import { StatusBadge } from '../src/components/StatusBadge';
import {
  useAssignedComplaints,
  useCreateComplaint,
  useMaintenance,
  useMyComplaints,
  useUpdateStatus,
} from '../src/hooks/useComplaints';
import { useResponsive } from '../src/hooks/useResponsive';
import { useAuthStore } from '../src/store/authStore';
import type { Status } from '../src/types';
import { COLORS, formatDate, STATUS_META, STATUSES } from '../src/utils/constants';

export default function StaffPortalScreen() {
  const router = useRouter();
  const { isMobile } = useResponsive();
  const { token, user, hydrated, logout } = useAuthStore();

  const [remarksById, setRemarksById] = useState<Record<string, string>>({});
  const [feedback, setFeedback] = useState<string | null>(null);

  const [showRegisterForm, setShowRegisterForm] = useState(false);
  const [newCategory, setNewCategory] = useState('');
  const [newTitle, setNewTitle] = useState('');
  const [newLocation, setNewLocation] = useState('');
  const [newDescription, setNewDescription] = useState('');

  const maintenanceQuery = useMaintenance();
  const assignedQuery = useAssignedComplaints(user?.name ?? '');
  const myComplaintsQuery = useMyComplaints(user?.userId ?? '');
  const updateStatusMutation = useUpdateStatus();
  const createComplaintMutation = useCreateComplaint();

  if (!hydrated) {
    return (
      <View style={styles.center}>
        <ActivityIndicator size="large" color={COLORS.primary} />
      </View>
    );
  }

  if (!token || user?.role !== 'STAFF') {
    return <Redirect href="/login" />;
  }

  if (maintenanceQuery.data?.enabled) {
    return (
      <View style={[styles.center, { padding: 24, backgroundColor: '#1E3A5F' }]}>
        <View style={[styles.card, { maxWidth: 440, alignItems: 'center' }]}>
          <Text style={{ fontSize: 42 }}>🛠️</Text>
          <Text style={styles.brand}>{maintenanceQuery.data.title}</Text>
          <Text style={[styles.muted, { textAlign: 'center' }]}>
            {maintenanceQuery.data.message}
          </Text>
          {maintenanceQuery.data.estimatedTime ? (
            <Text style={{ fontSize: 13, fontWeight: '700', color: '#92400E' }}>
              Estimated Return: {maintenanceQuery.data.estimatedTime}
            </Text>
          ) : null}
        </View>
      </View>
    );
  }

  const handleLogout = async () => {
    try {
      await logoutApi();
    } finally {
      logout();
      router.replace('/login');
    }
  };

  const handleStatusUpdate = async (id: string, status: Status) => {
    setFeedback(null);
    try {
      await updateStatusMutation.mutateAsync({
        id,
        status,
        remarks: remarksById[id] ?? `Updated to ${STATUS_META[status].label} by ${user.name}`,
      });
      setRemarksById((prev) => ({ ...prev, [id]: '' }));
      setFeedback(`Complaint #${id} updated to ${STATUS_META[status].label}.`);
    } catch (err: any) {
      setFeedback(err?.message || 'Failed to update complaint.');
    }
  };

  const handleSubmitComplaint = async () => {
    setFeedback(null);
    if (!newCategory.trim() || !newTitle.trim() || !newLocation.trim() || !newDescription.trim()) {
      setFeedback('Please select category, room/location, title, and description.');
      return;
    }
    try {
      await createComplaintMutation.mutateAsync({
        category: newCategory,
        title: newTitle.trim(),
        location: newLocation.trim(),
        description: newDescription.trim(),
      });
      setNewTitle('');
      setNewLocation('');
      setNewDescription('');
      setShowRegisterForm(false);
      setFeedback('Complaint submitted successfully!');
    } catch (err: any) {
      setFeedback(err?.message || 'Failed to submit complaint.');
    }
  };

  const assignedComplaints = assignedQuery.data ?? [];
  const myComplaints = myComplaintsQuery.data ?? [];

  return (
    <ScrollView contentContainerStyle={[styles.page, isMobile ? styles.pageMobile : null]}>
      <View style={styles.header}>
        <View style={styles.headerInfo}>
          <Text style={[styles.brand, isMobile ? styles.brandMobile : null]}>
            CampusCare — Staff Panel
          </Text>
          <Text style={styles.sub}>
            {user.name} • Dept: {user.department ?? 'General'} • {user.email}
            {user.phone ? ` • ${user.phone}` : ''}
          </Text>
        </View>
        <View style={styles.headerActions}>
          <Pressable
            onPress={() => setShowRegisterForm((v) => !v)}
            style={styles.primaryBtn}
          >
            <Text style={styles.primaryBtnText}>
              {showRegisterForm ? 'Cancel' : '+ Register Complaint'}
            </Text>
          </Pressable>
          <Pressable onPress={handleLogout} style={styles.logoutBtn}>
            <Text style={styles.logoutText}>Logout</Text>
          </Pressable>
        </View>
      </View>

      {feedback ? (
        <View style={styles.feedbackBox}>
          <Text style={styles.feedbackText}>{feedback}</Text>
        </View>
      ) : null}

      {showRegisterForm ? (
        <View style={[styles.card, isMobile ? styles.cardMobile : null]}>
          <Text style={styles.sectionTitle}>Register New Complaint</Text>

          <ComplaintLocationFields
            category={newCategory}
            location={newLocation}
            onCategoryChange={setNewCategory}
            onLocationChange={setNewLocation}
          />

          <TextInput
            value={newTitle}
            onChangeText={setNewTitle}
            placeholder="Complaint title"
            style={styles.input}
          />
          <TextInput
            value={newDescription}
            onChangeText={setNewDescription}
            placeholder="Describe the issue..."
            multiline
            numberOfLines={3}
            style={[styles.input, styles.textarea]}
          />

          <Pressable
            onPress={handleSubmitComplaint}
            disabled={createComplaintMutation.isPending}
            style={[styles.primaryBtn, isMobile ? styles.primaryBtnMobile : null]}
          >
            <Text style={styles.primaryBtnText}>
              {createComplaintMutation.isPending ? 'Submitting...' : 'Submit Complaint'}
            </Text>
          </Pressable>
        </View>
      ) : null}

      <View style={[styles.card, isMobile ? styles.cardMobile : null]}>
        <Text style={styles.sectionTitle}>Assigned Complaints ({assignedComplaints.length})</Text>
        {assignedQuery.isLoading ? (
          <ActivityIndicator color={COLORS.primary} />
        ) : assignedQuery.isError ? (
          <Text style={{ color: COLORS.danger, fontSize: 13 }}>
            Failed to load assigned complaints:{' '}
            {(assignedQuery.error as Error)?.message || 'Firestore error'}
          </Text>
        ) : assignedComplaints.length === 0 ? (
          <Text style={styles.muted}>No complaints assigned to you yet.</Text>
        ) : (
          <View style={styles.list}>
            {assignedComplaints.map((c) => (
              <View key={c.complaintId} style={styles.item}>
                <View style={styles.itemHeader}>
                  <Text style={styles.itemTitle}>{c.title}</Text>
                  <StatusBadge status={c.status} />
                </View>
                <Text style={styles.muted}>
                  {c.category} • Room {c.location} • Student: {c.studentName ?? c.userId} •{' '}
                  {formatDate(c.createdAt)}
                </Text>
                {c.description ? <Text style={styles.desc}>{c.description}</Text> : null}

                <TextInput
                  value={remarksById[c.complaintId] ?? ''}
                  onChangeText={(val) =>
                    setRemarksById((prev) => ({ ...prev, [c.complaintId]: val }))
                  }
                  placeholder="Add work remarks..."
                  style={styles.input}
                />

                <View style={styles.actionRow}>
                  {STATUSES.map((s) => (
                    <Pressable
                      key={s}
                      onPress={() => handleStatusUpdate(c.complaintId, s)}
                      disabled={updateStatusMutation.isPending}
                      style={[styles.statusBtn, c.status === s ? styles.statusBtnActive : null]}
                    >
                      <Text
                        style={[
                          styles.statusBtnText,
                          c.status === s ? styles.statusBtnTextActive : null,
                        ]}
                      >
                        {STATUS_META[s].label}
                      </Text>
                    </Pressable>
                  ))}
                </View>
              </View>
            ))}
          </View>
        )}
      </View>

      <View style={[styles.card, isMobile ? styles.cardMobile : null]}>
        <Text style={styles.sectionTitle}>My Submitted Complaints ({myComplaints.length})</Text>
        {myComplaintsQuery.isLoading ? (
          <ActivityIndicator color={COLORS.primary} />
        ) : myComplaintsQuery.isError ? (
          <Text style={{ color: COLORS.danger, fontSize: 13 }}>
            Failed to load submitted complaints:{' '}
            {(myComplaintsQuery.error as Error)?.message || 'Firestore error'}
          </Text>
        ) : myComplaints.length === 0 ? (
          <Text style={styles.muted}>You haven't registered any complaints yet.</Text>
        ) : (
          <View style={styles.list}>
            {myComplaints.map((c) => (
              <View key={c.complaintId} style={styles.item}>
                <View style={styles.itemHeader}>
                  <Text style={styles.itemTitle}>{c.title}</Text>
                  <StatusBadge status={c.status} />
                </View>
                <Text style={styles.muted}>
                  {c.category} • Room {c.location} • {formatDate(c.createdAt)}
                  {c.assignedStaff ? ` • Staff: ${c.assignedStaff}` : ''}
                </Text>
                {c.description ? <Text style={styles.desc}>{c.description}</Text> : null}
              </View>
            ))}
          </View>
        )}
      </View>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  center: { flex: 1, alignItems: 'center', justifyContent: 'center' },
  page: {
    flexGrow: 1,
    backgroundColor: COLORS.background,
    padding: 20,
    gap: 18,
    maxWidth: 960,
    width: '100%',
    alignSelf: 'center',
  },
  pageMobile: {
    padding: 14,
    gap: 14,
  },
  header: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
    alignItems: 'center',
    gap: 12,
  },
  headerInfo: {
    flex: 1,
    minWidth: 200,
  },
  headerActions: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 8,
    alignItems: 'center',
  },
  brand: { fontSize: 22, fontWeight: '800', color: COLORS.primary },
  brandMobile: { fontSize: 19 },
  sub: { fontSize: 13, color: COLORS.textMuted },
  primaryBtn: {
    backgroundColor: COLORS.primary,
    paddingHorizontal: 14,
    paddingVertical: 8,
    borderRadius: 8,
    alignSelf: 'flex-start',
    alignItems: 'center',
  },
  primaryBtnMobile: {
    alignSelf: 'stretch',
    paddingVertical: 11,
  },
  primaryBtnText: { color: '#FFFFFF', fontWeight: '700', fontSize: 13 },
  logoutBtn: {
    backgroundColor: COLORS.danger,
    paddingHorizontal: 14,
    paddingVertical: 8,
    borderRadius: 8,
  },
  logoutText: { color: '#FFFFFF', fontWeight: '700', fontSize: 13 },
  feedbackBox: { backgroundColor: '#DBEAFE', borderRadius: 8, padding: 12 },
  feedbackText: { color: '#1E40AF', fontSize: 13, fontWeight: '600' },
  card: {
    backgroundColor: COLORS.surface,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: COLORS.border,
    padding: 18,
    gap: 12,
  },
  cardMobile: {
    padding: 14,
  },
  sectionTitle: { fontSize: 17, fontWeight: '700', color: COLORS.text },
  list: { gap: 12 },
  item: {
    borderWidth: 1,
    borderColor: COLORS.border,
    borderRadius: 10,
    padding: 14,
    gap: 8,
  },
  itemHeader: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
    alignItems: 'center',
    gap: 8,
  },
  itemTitle: { fontSize: 15, fontWeight: '700', color: COLORS.text, flex: 1, minWidth: 150 },
  muted: { fontSize: 13, color: COLORS.textMuted },
  desc: { fontSize: 14, color: COLORS.text },
  input: {
    borderWidth: 1,
    borderColor: COLORS.border,
    borderRadius: 8,
    paddingHorizontal: 12,
    paddingVertical: 8,
    fontSize: 13,
    backgroundColor: '#FFFFFF',
    color: COLORS.text,
  },
  textarea: { minHeight: 72, textAlignVertical: 'top' },
  actionRow: { flexDirection: 'row', flexWrap: 'wrap', gap: 8 },
  statusBtn: {
    paddingHorizontal: 12,
    paddingVertical: 7,
    borderRadius: 8,
    borderWidth: 1,
    borderColor: COLORS.border,
    backgroundColor: COLORS.background,
  },
  statusBtnActive: { backgroundColor: COLORS.primary, borderColor: COLORS.primary },
  statusBtnText: { fontSize: 12, fontWeight: '600', color: COLORS.text },
  statusBtnTextActive: { color: '#FFFFFF' },
});
