import React, { useState } from 'react';
import {
  ActivityIndicator,
  Pressable,
  StyleSheet,
  Text,
  TextInput,
  useWindowDimensions,
  View,
} from 'react-native';
import { useLocalSearchParams, useRouter } from 'expo-router';
import { StatusBadge } from '../../../src/components/StatusBadge';
import { useComplaints } from '../../../src/hooks/useComplaints';
import { CATEGORIES, COLORS, formatDate, STATUS_META, STATUSES } from '../../../src/utils/constants';

export default function ComplaintsListScreen() {
  const router = useRouter();
  const { width } = useWindowDimensions();
  const isCompact = width < 768;

  const params = useLocalSearchParams<{ status?: string; category?: string; q?: string }>();
  const [status, setStatus] = useState<string>(params.status ?? '');
  const [category, setCategory] = useState<string>(params.category ?? '');
  const [q, setQ] = useState<string>(params.q ?? '');

  const complaintsQuery = useComplaints({ status, category, q });
  const complaints = complaintsQuery.data ?? [];

  return (
    <View style={styles.container}>
      <Text style={styles.heading}>All Complaints</Text>

      <View style={styles.filterPanel}>
        <TextInput
          value={q}
          onChangeText={setQ}
          placeholder="Search by room, title, category, or student..."
          style={styles.searchInput}
          accessibilityLabel="Search complaints"
        />

        <View style={styles.chipGroup}>
          <Text style={styles.filterLabel}>Status:</Text>
          <Pressable
            onPress={() => setStatus('')}
            style={[styles.chip, !status ? styles.chipActive : null]}
          >
            <Text style={[styles.chipText, !status ? styles.chipTextActive : null]}>All</Text>
          </Pressable>
          {STATUSES.map((s) => (
            <Pressable
              key={s}
              onPress={() => setStatus(s)}
              style={[styles.chip, status === s ? styles.chipActive : null]}
            >
              <Text style={[styles.chipText, status === s ? styles.chipTextActive : null]}>
                {STATUS_META[s].label}
              </Text>
            </Pressable>
          ))}
        </View>

        <View style={styles.chipGroup}>
          <Text style={styles.filterLabel}>Category:</Text>
          <Pressable
            onPress={() => setCategory('')}
            style={[styles.chip, !category ? styles.chipActive : null]}
          >
            <Text style={[styles.chipText, !category ? styles.chipTextActive : null]}>All</Text>
          </Pressable>
          {CATEGORIES.map((c) => (
            <Pressable
              key={c}
              onPress={() => setCategory(c)}
              style={[styles.chip, category === c ? styles.chipActive : null]}
            >
              <Text style={[styles.chipText, category === c ? styles.chipTextActive : null]}>
                {c}
              </Text>
            </Pressable>
          ))}
        </View>
      </View>

      <View style={styles.tableCard}>
        {complaintsQuery.isLoading ? (
          <ActivityIndicator size="large" color={COLORS.primary} />
        ) : complaintsQuery.isError ? (
          <Text style={styles.errorText}>Failed to load complaints.</Text>
        ) : complaints.length === 0 ? (
          <Text style={styles.empty}>No complaints match the current filters.</Text>
        ) : isCompact ? (
          <View style={styles.cardList}>
            {complaints.map((c) => (
              <Pressable
                key={c.complaintId}
                onPress={() => router.push(`/complaints/${c.complaintId}`)}
                style={styles.mobileCard}
              >
                <View style={styles.mobileCardHeader}>
                  <Text style={styles.titleText}>{c.title}</Text>
                  <StatusBadge status={c.status} />
                </View>
                <Text style={styles.metaText}>
                  {c.category} • Room {c.location} • {c.studentName ?? c.userId}
                </Text>
                <Text style={styles.metaText}>{formatDate(c.createdAt)}</Text>
              </Pressable>
            ))}
          </View>
        ) : (
          <View>
            <View style={[styles.tableRow, styles.tableHeader]}>
              <Text style={[styles.cell, styles.colId, styles.headerText]}>ID</Text>
              <Text style={[styles.cell, styles.colStudent, styles.headerText]}>Student</Text>
              <Text style={[styles.cell, styles.colCategory, styles.headerText]}>Category</Text>
              <Text style={[styles.cell, styles.colRoom, styles.headerText]}>Room</Text>
              <Text style={[styles.cell, styles.colTitle, styles.headerText]}>Title</Text>
              <Text style={[styles.cell, styles.colStatus, styles.headerText]}>Status</Text>
              <Text style={[styles.cell, styles.colDate, styles.headerText]}>Date</Text>
            </View>
            {complaints.map((c) => (
              <Pressable
                key={c.complaintId}
                onPress={() => router.push(`/complaints/${c.complaintId}`)}
                accessibilityRole="button"
                accessibilityLabel={`Open complaint ${c.title}`}
                style={({ pressed }) => [styles.tableRow, pressed ? styles.rowPressed : null]}
              >
                <Text style={[styles.cell, styles.colId]} numberOfLines={1}>
                  {c.complaintId}
                </Text>
                <Text style={[styles.cell, styles.colStudent]} numberOfLines={1}>
                  {c.studentName ?? c.userId}
                </Text>
                <Text style={[styles.cell, styles.colCategory]}>{c.category}</Text>
                <Text style={[styles.cell, styles.colRoom]}>{c.location}</Text>
                <Text style={[styles.cell, styles.colTitle, styles.titleText]} numberOfLines={1}>
                  {c.title}
                </Text>
                <View style={styles.colStatus}>
                  <StatusBadge status={c.status} />
                </View>
                <Text style={[styles.cell, styles.colDate]}>{formatDate(c.createdAt)}</Text>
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
    gap: 18,
  },
  heading: {
    fontSize: 24,
    fontWeight: '700',
    color: COLORS.text,
  },
  filterPanel: {
    backgroundColor: COLORS.surface,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: COLORS.border,
    padding: 16,
    gap: 12,
  },
  searchInput: {
    borderWidth: 1,
    borderColor: COLORS.border,
    borderRadius: 8,
    paddingHorizontal: 12,
    paddingVertical: 10,
    fontSize: 14,
    color: COLORS.text,
    backgroundColor: '#FFFFFF',
  },
  chipGroup: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    alignItems: 'center',
    gap: 8,
  },
  filterLabel: {
    fontSize: 13,
    fontWeight: '600',
    color: COLORS.textMuted,
    marginRight: 4,
  },
  chip: {
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 999,
    borderWidth: 1,
    borderColor: COLORS.border,
    backgroundColor: COLORS.background,
  },
  chipActive: {
    backgroundColor: COLORS.primary,
    borderColor: COLORS.primary,
  },
  chipText: {
    fontSize: 13,
    color: COLORS.text,
    fontWeight: '500',
  },
  chipTextActive: {
    color: '#FFFFFF',
    fontWeight: '600',
  },
  tableCard: {
    backgroundColor: COLORS.surface,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: COLORS.border,
    padding: 16,
  },
  tableRow: {
    flexDirection: 'row',
    alignItems: 'center',
    paddingVertical: 12,
    borderBottomWidth: 1,
    borderBottomColor: COLORS.border,
    gap: 8,
  },
  tableHeader: {
    backgroundColor: COLORS.background,
    borderRadius: 8,
    paddingHorizontal: 8,
  },
  rowPressed: {
    backgroundColor: '#F0F7FF',
  },
  headerText: {
    fontWeight: '700',
    color: COLORS.textMuted,
    fontSize: 12,
    textTransform: 'uppercase',
  },
  cell: {
    fontSize: 14,
    color: COLORS.text,
  },
  colId: { width: 90 },
  colStudent: { width: 130 },
  colCategory: { width: 105 },
  colRoom: { width: 80 },
  colTitle: { flex: 1 },
  colStatus: { width: 120 },
  colDate: { width: 105, textAlign: 'right' },
  titleText: {
    fontWeight: '600',
    color: COLORS.text,
  },
  cardList: {
    gap: 10,
  },
  mobileCard: {
    padding: 14,
    borderRadius: 10,
    borderWidth: 1,
    borderColor: COLORS.border,
    gap: 6,
  },
  mobileCardHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    gap: 8,
  },
  metaText: {
    fontSize: 13,
    color: COLORS.textMuted,
  },
  empty: {
    color: COLORS.textMuted,
    fontSize: 14,
  },
  errorText: {
    color: COLORS.danger,
    fontSize: 14,
  },
});
