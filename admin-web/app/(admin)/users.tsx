import React, { useState } from 'react';
import { ActivityIndicator, Pressable, StyleSheet, Text, View } from 'react-native';
import { useUpdateUserApproval, useUsers } from '../../src/hooks/useComplaints';
import type { ApprovalStatus } from '../../src/types';
import { COLORS, formatDate } from '../../src/utils/constants';

const FILTERS: Array<{ label: string; value: '' | ApprovalStatus }> = [
  { label: 'All', value: '' },
  { label: 'Pending', value: 'PENDING' },
  { label: 'Approved', value: 'APPROVED' },
  { label: 'Rejected', value: 'REJECTED' },
];

export default function UsersApprovalScreen() {
  const [filter, setFilter] = useState<'' | ApprovalStatus>('');
  const [feedback, setFeedback] = useState<string | null>(null);

  const usersQuery = useUsers();
  const approvalMutation = useUpdateUserApproval();

  const users = (usersQuery.data ?? [])
    .filter((u) => u.role !== 'ADMIN')
    .filter((u) => !filter || u.approvalStatus === filter);

  const handleDecision = async (userId: string, name: string, status: ApprovalStatus) => {
    setFeedback(null);
    try {
      await approvalMutation.mutateAsync({ userId, approvalStatus: status });
      setFeedback(`${name} marked as ${status}.`);
    } catch (err: any) {
      setFeedback(err?.message || 'Failed to update approval status.');
    }
  };

  return (
    <View style={styles.container}>
      <Text style={styles.heading}>Account Approvals</Text>

      {feedback ? (
        <View style={styles.feedbackBox}>
          <Text style={styles.feedbackText}>{feedback}</Text>
        </View>
      ) : null}

      <View style={styles.filterRow}>
        {FILTERS.map((f) => (
          <Pressable
            key={f.label}
            onPress={() => setFilter(f.value)}
            style={[styles.chip, filter === f.value ? styles.chipActive : null]}
          >
            <Text style={[styles.chipText, filter === f.value ? styles.chipTextActive : null]}>
              {f.label}
            </Text>
          </Pressable>
        ))}
      </View>

      <View style={styles.card}>
        {usersQuery.isLoading ? (
          <ActivityIndicator size="large" color={COLORS.primary} />
        ) : usersQuery.isError ? (
          <Text style={styles.errorText}>
            Failed to load user accounts:{' '}
            {(usersQuery.error as Error)?.message || 'Firestore error'}
          </Text>
        ) : users.length === 0 ? (
          <Text style={styles.empty}>No accounts in this category.</Text>
        ) : (
          <View style={styles.list}>
            {users.map((u) => (
              <View key={u.userId} style={styles.row}>
                <View style={styles.info}>
                  <View style={styles.nameRow}>
                    <Text style={styles.name}>{u.name || u.email}</Text>
                    <Text style={styles.roleBadge}>{u.role}</Text>
                    <Text
                      style={[
                        styles.statusBadge,
                        u.approvalStatus === 'APPROVED'
                          ? styles.statusApproved
                          : u.approvalStatus === 'REJECTED'
                            ? styles.statusRejected
                            : styles.statusPending,
                      ]}
                    >
                      {u.approvalStatus ?? 'PENDING'}
                    </Text>
                  </View>
                  <Text style={styles.meta}>
                    {u.email}
                    {u.studentId ? ` • ID: ${u.studentId}` : ''}
                    {u.phone ? ` • ${u.phone}` : ''}
                    {u.department ? ` • Dept: ${u.department}` : ''}
                    {u.createdAt ? ` • ${formatDate(u.createdAt)}` : ''}
                  </Text>
                </View>

                <View style={styles.actions}>
                  {u.approvalStatus !== 'APPROVED' ? (
                    <Pressable
                      onPress={() => handleDecision(u.userId, u.name || u.email, 'APPROVED')}
                      disabled={approvalMutation.isPending}
                      style={styles.approveBtn}
                    >
                      <Text style={styles.btnText}>Approve</Text>
                    </Pressable>
                  ) : null}
                  {u.approvalStatus !== 'REJECTED' ? (
                    <Pressable
                      onPress={() => handleDecision(u.userId, u.name || u.email, 'REJECTED')}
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
  feedbackBox: {
    backgroundColor: '#DBEAFE',
    borderRadius: 8,
    padding: 12,
  },
  feedbackText: { color: '#1E40AF', fontSize: 13, fontWeight: '600' },
  filterRow: { flexDirection: 'row', flexWrap: 'wrap', gap: 8 },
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
  roleBadge: {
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
