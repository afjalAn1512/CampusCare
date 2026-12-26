import React from 'react';
import { ActivityIndicator, Pressable, StyleSheet, Text, View } from 'react-native';
import { useRouter } from 'expo-router';
import { StatCard } from '../../src/components/StatCard';
import { StatusBadge } from '../../src/components/StatusBadge';
import { useComplaints, useReportSummary } from '../../src/hooks/useComplaints';
import { useResponsive } from '../../src/hooks/useResponsive';
import { COLORS, formatDate } from '../../src/utils/constants';

export default function DashboardScreen() {
  const router = useRouter();
  const { isMobile } = useResponsive();
  const summaryQuery = useReportSummary();
  const complaintsQuery = useComplaints({});

  const recent = (complaintsQuery.data ?? []).slice(0, 5);

  return (
    <View style={styles.container}>
      <Text style={[styles.heading, isMobile ? styles.headingMobile : null]}>Admin Dashboard</Text>

      {summaryQuery.isLoading ? (
        <ActivityIndicator size="large" color={COLORS.primary} />
      ) : summaryQuery.isError ? (
        <View style={styles.errorCard}>
          <Text style={styles.errorText}>
            Failed to load summary: {(summaryQuery.error as Error)?.message || 'Firestore error'}
          </Text>
        </View>
      ) : (
        <View style={[styles.statsRow, isMobile ? styles.statsRowMobile : null]}>
          <StatCard
            label="Total"
            value={summaryQuery.data?.total ?? 0}
            accentColor={COLORS.text}
            onPress={() => router.push('/complaints')}
          />
          <StatCard
            label="Pending"
            value={summaryQuery.data?.pending ?? 0}
            accentColor={COLORS.pending}
            onPress={() => router.push('/complaints?status=PENDING')}
          />
          <StatCard
            label="In Progress"
            value={summaryQuery.data?.inProgress ?? 0}
            accentColor={COLORS.inProgress}
            onPress={() => router.push('/complaints?status=IN_PROGRESS')}
          />
          <StatCard
            label="Resolved"
            value={summaryQuery.data?.resolved ?? 0}
            accentColor={COLORS.resolved}
            onPress={() => router.push('/complaints?status=RESOLVED')}
          />
        </View>
      )}

      <View style={[styles.panel, isMobile ? styles.panelMobile : null]}>
        <View style={styles.panelHeader}>
          <Text style={styles.panelTitle}>Recent Complaints</Text>
          <Pressable
            onPress={() => router.push('/complaints')}
            accessibilityRole="link"
            accessibilityLabel="View all complaints"
          >
            <Text style={styles.link}>View all →</Text>
          </Pressable>
        </View>

        {complaintsQuery.isLoading ? (
          <ActivityIndicator color={COLORS.primary} />
        ) : complaintsQuery.isError ? (
          <Text style={styles.errorText}>
            Failed to load complaints: {(complaintsQuery.error as Error)?.message || 'Firestore error'}
          </Text>
        ) : recent.length === 0 ? (
          <Text style={styles.empty}>No complaints submitted yet.</Text>
        ) : (
          <View style={styles.list}>
            {recent.map((c) => (
              <Pressable
                key={c.complaintId}
                onPress={() => router.push(`/complaints/${c.complaintId}`)}
                accessibilityRole="button"
                accessibilityLabel={`View complaint ${c.title}`}
                style={({ pressed }) => [styles.row, pressed ? styles.rowPressed : null]}
              >
                <View style={styles.rowMain}>
                  <Text style={styles.rowTitle}>{c.title}</Text>
                  <Text style={styles.rowMeta}>
                    {c.category} • Room {c.location}
                    {c.studentName ? ` • ${c.studentName}` : ''} • {formatDate(c.createdAt)}
                  </Text>
                </View>
                <StatusBadge status={c.status} />
              </Pressable>
            ))}
          </View>
        )}
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    gap: 20,
  },
  heading: {
    fontSize: 24,
    fontWeight: '700',
    color: COLORS.text,
  },
  headingMobile: {
    fontSize: 20,
  },
  statsRow: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 16,
  },
  statsRowMobile: {
    gap: 10,
  },
  panel: {
    backgroundColor: COLORS.surface,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: COLORS.border,
    padding: 20,
    gap: 14,
  },
  panelMobile: {
    padding: 14,
    gap: 12,
  },
  panelHeader: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
    alignItems: 'center',
    gap: 8,
  },
  panelTitle: {
    fontSize: 17,
    fontWeight: '700',
    color: COLORS.text,
  },
  link: {
    color: COLORS.primary,
    fontSize: 14,
    fontWeight: '600',
  },
  list: {
    gap: 10,
  },
  row: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
    alignItems: 'center',
    padding: 14,
    borderRadius: 10,
    borderWidth: 1,
    borderColor: COLORS.border,
    backgroundColor: '#FAFBFD',
    gap: 10,
  },
  rowPressed: {
    opacity: 0.85,
  },
  rowMain: {
    flex: 1,
    minWidth: 180,
    gap: 4,
  },
  rowTitle: {
    fontSize: 15,
    fontWeight: '600',
    color: COLORS.text,
  },
  rowMeta: {
    fontSize: 13,
    color: COLORS.textMuted,
  },
  empty: {
    color: COLORS.textMuted,
    fontSize: 14,
  },
  errorCard: {
    backgroundColor: COLORS.dangerBg,
    padding: 14,
    borderRadius: 10,
  },
  errorText: {
    color: COLORS.danger,
    fontSize: 14,
  },
});
