import React, { useMemo, useState } from 'react';
import {
  ActivityIndicator,
  Pressable,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';
import { useUpdateUserApproval, useUsers } from '../../src/hooks/useComplaints';
import type { ApprovalStatus } from '../../src/types';
import { COLORS, formatDate } from '../../src/utils/constants';

const STATUS_FILTERS: Array<{ label: string; value: '' | ApprovalStatus }> = [
  { label: 'All', value: '' },
  { label: 'Approved', value: 'APPROVED' },
  { label: 'Pending', value: 'PENDING' },
  { label: 'Rejected', value: 'REJECTED' },
];

export default function AdminStudentsPage() {
  const usersQuery = useUsers();
  const approvalMutation = useUpdateUserApproval();

  const [statusFilter, setStatusFilter] = useState<'' | ApprovalStatus>('');
  const [search, setSearch] = useState('');
  const [feedback, setFeedback] = useState<string | null>(null);

  const allStudents = useMemo(
    () => (usersQuery.data ?? []).filter((u) => u.role === 'STUDENT'),
    [usersQuery.data],
  );

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    return allStudents.filter((s) => {
      if (statusFilter && s.approvalStatus !== statusFilter) return false;
      if (!q) return true;
      const hay = [s.name, s.studentId ?? '', s.email, s.phone ?? '', s.department ?? '']
        .join(' ')
        .toLowerCase();
      return hay.includes(q);
    });
  }, [allStudents, statusFilter, search]);

  const handleDecision = async (userId: string, name: string, status: ApprovalStatus) => {
    setFeedback(null);
    try {
      await approvalMutation.mutateAsync({ userId, approvalStatus: status });
      setFeedback(`${name} marked as ${status}.`);
    } catch (err: any) {
      setFeedback(err?.message || 'Failed to update student status.');
    }
  };

  return (
    <View style={styles.container}>
      <Text style={styles.heading}>Students ({allStudents.length})</Text>

      {feedback ? (
        <View style={styles.feedbackBox}>
          <Text style={styles.feedbackText}>{feedback}</Text>
        </View>
      ) : null}

      <View style={styles.filterCard}>
        <TextInput
          value={search}
          onChangeText={setSearch}
          placeholder="Search by name, student ID, department, email, or phone..."
          style={styles.input}
        />

        <View style={styles.chipRow}>
          {STATUS_FILTERS.map((f) => (
            <Pressable
              key={f.label}
              onPress={() => setStatusFilter(f.value)}
              style={[styles.chip, statusFilter === f.value ? styles.chipActive : null]}
            >
              <Text style={[styles.chipText, statusFilter === f.value ? styles.chipTextActive : null]}>
                {f.label}
              </Text>
            </Pressable>
          ))}
        </View>
      </View>

      <View style={styles.card}>
        <Text style={styles.sectionTitle}>Student List ({filtered.length})</Text>

        {usersQuery.isLoading ? (
          <ActivityIndicator size="large" color={COLORS.primary} />
        ) : usersQuery.isError ? (
          <Text style={styles.errorText}>
            Failed to load students: {(usersQuery.error as Error)?.message || 'Firestore error'}
          </Text>
        ) : filtered.length === 0 ? (
          <Text style={styles.empty}>No students found.</Text>
        ) : (
          <View style={styles.list}>
            {filtered.map((s) => (
              <View key={s.userId} style={styles.row}>
                <View style={styles.info}>
                  <View style={styles.nameRow}>
                    <Text style={styles.name}>{s.name || s.email}</Text>
                    {s.studentId ? <Text style={styles.idBadge}>ID: {s.studentId}</Text> : null}
                    {s.department ? <Text style={styles.deptBadge}>{s.department}</Text> : null}
                    <Text
                      style={[
                        styles.statusBadge,
                        s.approvalStatus === 'APPROVED'
                          ? styles.statusApproved
                          : s.approvalStatus === 'REJECTED'
                            ? styles.statusRejected
                            : styles.statusPending,
                      ]}
                    >
                      {s.approvalStatus ?? 'PENDING'}
                    </Text>
                  </View>
                  <Text style={styles.meta}>
                    {s.email}
                    {s.phone ? ` • ${s.phone}` : ''}
                    {s.createdAt ? ` • Joined ${formatDate(s.createdAt)}` : ''}
                  </Text>
                </View>

                <View style={styles.actions}>
                  {s.approvalStatus !== 'APPROVED' ? (
                    <Pressable
                      onPress={() => handleDecision(s.userId, s.name || s.email, 'APPROVED')}
                      disabled={approvalMutation.isPending}
                      style={styles.approveBtn}
                    >
                      <Text style={styles.btnText}>Approve</Text>
                    </Pressable>
                  ) : null}
                  {s.approvalStatus !== 'REJECTED' ? (
                    <Pressable
                      onPress={() => handleDecision(s.userId, s.name || s.email, 'REJECTED')}
                      disabled={approvalMutation.isPending}
                      style={styles.rejectBtn}
                    >
                      <Text style={styles.btnText}>Reject</Text>
                    </Pressable>
                  ) : null}
                </View>
              </View>
            ))}
          </View>
        )}
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: { gap: 16 },
  heading: { fontSize: 24, fontWeight: '700', color: COLORS.text },
  sectionTitle: { fontSize: 16, fontWeight: '700', color: COLORS.text },
  feedbackBox: { backgroundColor: '#DBEAFE', borderRadius: 8, padding: 12 },
  feedbackText: { color: '#1E40AF', fontSize: 13, fontWeight: '600' },
  filterCard: {
    backgroundColor: COLORS.surface,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: COLORS.border,
    padding: 16,
    gap: 12,
  },
  input: {
    borderWidth: 1,
    borderColor: COLORS.border,
    borderRadius: 8,
    paddingHorizontal: 12,
    paddingVertical: 10,
    fontSize: 14,
    color: COLORS.text,
    backgroundColor: '#FFFFFF',
  },
  chipRow: { flexDirection: 'row', flexWrap: 'wrap', gap: 8 },
  chip: {
    paddingHorizontal: 14,
    paddingVertical: 7,
    borderRadius: 999,
    borderWidth: 1,
    borderColor: COLORS.border,
    backgroundColor: COLORS.surface,
  },
  chipActive: { backgroundColor: COLORS.primary, borderColor: COLORS.primary },
  chipText: { fontSize: 13, fontWeight: '600', color: COLORS.text },
  chipTextActive: { color: '#FFFFFF' },
  card: {
    backgroundColor: COLORS.surface,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: COLORS.border,
    padding: 16,
    gap: 12,
  },
  list: { gap: 12 },
  row: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
    alignItems: 'center',
    gap: 12,
    paddingBottom: 12,
    borderBottomWidth: 1,
    borderBottomColor: COLORS.border,
  },
  info: { flex: 1, minWidth: 180, gap: 4 },
  nameRow: { flexDirection: 'row', flexWrap: 'wrap', alignItems: 'center', gap: 8 },
  name: { fontSize: 15, fontWeight: '700', color: COLORS.text },
  idBadge: {
    fontSize: 11,
    fontWeight: '700',
    color: '#0F766E',
    backgroundColor: '#CCFBF1',
    paddingHorizontal: 8,
    paddingVertical: 2,
    borderRadius: 999,
  },
  deptBadge: {
    fontSize: 11,
    fontWeight: '700',
    color: COLORS.primary,
    backgroundColor: COLORS.primaryLight,
    paddingHorizontal: 8,
    paddingVertical: 2,
    borderRadius: 999,
  },
  statusBadge: {
    fontSize: 11,
    fontWeight: '700',
    paddingHorizontal: 8,
    paddingVertical: 2,
    borderRadius: 999,
  },
  statusPending: { backgroundColor: '#FEF3C7', color: '#92400E' },
  statusApproved: { backgroundColor: '#DCFCE7', color: '#166534' },
  statusRejected: { backgroundColor: '#FEE2E2', color: '#991B1B' },
  meta: { fontSize: 13, color: COLORS.textMuted },
  actions: { flexDirection: 'row', flexWrap: 'wrap', gap: 8 },
  approveBtn: {
    backgroundColor: '#16A34A',
    paddingHorizontal: 14,
    paddingVertical: 8,
    borderRadius: 8,
  },
  rejectBtn: {
    backgroundColor: COLORS.danger,
    paddingHorizontal: 14,
    paddingVertical: 8,
    borderRadius: 8,
  },
  btnText: { color: '#FFFFFF', fontSize: 13, fontWeight: '700' },
  empty: { color: COLORS.textMuted, fontSize: 14 },
  errorText: { color: COLORS.danger, fontSize: 14 },
});
