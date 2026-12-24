import React from 'react';
import { ActivityIndicator, StyleSheet, Text, View } from 'react-native';
import { useReportSummary } from '../../src/hooks/useComplaints';
import { CATEGORIES, COLORS } from '../../src/utils/constants';

export default function ReportsScreen() {
  const summaryQuery = useReportSummary();

  if (summaryQuery.isLoading) {
    return <ActivityIndicator size="large" color={COLORS.primary} />;
  }

  if (summaryQuery.isError || !summaryQuery.data) {
    return <Text style={styles.errorText}>Failed to load report summary.</Text>;
  }

  const data = summaryQuery.data;
  const maxCategory = Math.max(1, ...CATEGORIES.map((c) => data.byCategory[c] ?? 0));
  const totalSafe = Math.max(1, data.total);

  const statusRows = [
    { label: 'Pending', count: data.pending, color: COLORS.pending },
    { label: 'In Progress', count: data.inProgress, color: COLORS.inProgress },
    { label: 'Resolved', count: data.resolved, color: COLORS.resolved },
  ];

  return (
    <View style={styles.container}>
      <Text style={styles.heading}>Reports & Analytics</Text>

      <View style={styles.card}>
        <Text style={styles.cardTitle}>Complaints by Category</Text>
        <View style={styles.chartList}>
          {CATEGORIES.map((cat) => {
            const count = data.byCategory[cat] ?? 0;
            const widthPct = `${Math.round((count / maxCategory) * 100)}%` as const;
            return (
              <View key={cat} style={styles.barRow}>
                <Text style={styles.barLabel}>{cat}</Text>
                <View style={styles.barTrack}>
                  <View style={[styles.barFill, { width: widthPct, backgroundColor: COLORS.primary }]} />
                </View>
                <Text style={styles.barCount}>{count}</Text>
              </View>
            );
          })}
        </View>
      </View>

      <View style={styles.card}>
        <Text style={styles.cardTitle}>Status Breakdown (Total: {data.total})</Text>
        <View style={styles.chartList}>
          {statusRows.map((row) => {
            const pct = Math.round((row.count / totalSafe) * 100);
            const widthPct = `${pct}%` as const;
            return (
              <View key={row.label} style={styles.barRow}>
                <Text style={styles.barLabel}>{row.label}</Text>
                <View style={styles.barTrack}>
                  <View style={[styles.barFill, { width: widthPct, backgroundColor: row.color }]} />
                </View>
                <Text style={styles.barCount}>
                  {row.count} ({pct}%)
                </Text>
              </View>
            );
          })}
        </View>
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
  card: {
    backgroundColor: COLORS.surface,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: COLORS.border,
    padding: 20,
    gap: 16,
  },
  cardTitle: {
    fontSize: 17,
    fontWeight: '700',
    color: COLORS.text,
  },
  chartList: {
    gap: 12,
  },
  barRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  barLabel: {
    width: 110,
    fontSize: 14,
    fontWeight: '600',
    color: COLORS.text,
  },
  barTrack: {
    flex: 1,
    height: 18,
    backgroundColor: COLORS.background,
    borderRadius: 999,
    overflow: 'hidden',
  },
  barFill: {
    height: '100%',
    borderRadius: 999,
  },
  barCount: {
    width: 85,
    textAlign: 'right',
    fontSize: 13,
    fontWeight: '600',
    color: COLORS.textMuted,
  },
  errorText: {
    color: COLORS.danger,
    fontSize: 14,
  },
});
