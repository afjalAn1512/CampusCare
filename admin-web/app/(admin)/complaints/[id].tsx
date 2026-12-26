import React, { useEffect, useState } from 'react';
import {
  ActivityIndicator,
  Image,
  Pressable,
  StyleSheet,
  Text,
  TextInput,
  useWindowDimensions,
  View,
} from 'react-native';
import { useLocalSearchParams, useRouter } from 'expo-router';
import { StatusBadge } from '../../../src/components/StatusBadge';
import {
  useAssignStaff,
  useComplaint,
  useStaff,
  useUpdateStatus,
} from '../../../src/hooks/useComplaints';
import type { Status } from '../../../src/types';
import { COLORS, formatDateTime, STATUS_META, STATUSES } from '../../../src/utils/constants';

export default function ComplaintDetailScreen() {
  const router = useRouter();
  const { width } = useWindowDimensions();
  const isTwoColumn = width >= 900;
  const isMobile = width < 640;

  const { id } = useLocalSearchParams<{ id: string }>();
  const complaintId = Array.isArray(id) ? id[0] : (id ?? '');

  const complaintQuery = useComplaint(complaintId);
  const staffQuery = useStaff();
  const updateStatusMutation = useUpdateStatus();
  const assignStaffMutation = useAssignStaff();

  const [selectedStatus, setSelectedStatus] = useState<Status>('PENDING');
  const [remarks, setRemarks] = useState('');
  const [selectedStaff, setSelectedStaff] = useState('');
  const [showAllStaff, setShowAllStaff] = useState(false);
  const [feedback, setFeedback] = useState<string | null>(null);

  useEffect(() => {
    if (complaintQuery.data) {
      setSelectedStatus(complaintQuery.data.status);
      setSelectedStaff(complaintQuery.data.assignedStaff ?? '');
    }
  }, [complaintQuery.data]);

  const handleUpdateStatus = async () => {
    setFeedback(null);
    try {
      await updateStatusMutation.mutateAsync({
        id: complaintId,
        status: selectedStatus,
        remarks,
      });
      setRemarks('');
      setFeedback('Status updated successfully.');
    } catch (err: any) {
      setFeedback(err?.message || 'Failed to update status.');
    }
  };

  const handleAssignStaff = async (staffName: string, staffPhone?: string) => {
    setFeedback(null);
    setSelectedStaff(staffName);
    try {
      await assignStaffMutation.mutateAsync({
        id: complaintId,
        staffName,
        staffPhone,
      });
      setFeedback(`Assigned ${staffName} to this complaint.`);
    } catch (err: any) {
      setFeedback(err?.message || 'Failed to assign staff.');
    }
  };

  if (complaintQuery.isLoading) {
    return <ActivityIndicator size="large" color={COLORS.primary} />;
  }

  if (complaintQuery.isError || !complaintQuery.data) {
    return (
      <View style={styles.container}>
        <Pressable onPress={() => router.back()}>
          <Text style={styles.backLink}>← Back to Complaints</Text>
        </Pressable>
        <Text style={styles.errorText}>Complaint not found or failed to load.</Text>
      </View>
    );
  }

  const c = complaintQuery.data;

  return (
    <View style={styles.container}>
      <Pressable onPress={() => router.back()} accessibilityRole="button" accessibilityLabel="Back">
        <Text style={styles.backLink}>← Back to Complaints</Text>
      </Pressable>

      <View style={styles.titleRow}>
        <Text style={[styles.heading, isMobile ? styles.headingMobile : null]}>{c.title}</Text>
        <StatusBadge status={c.status} />
      </View>

      {feedback ? (
        <View style={styles.feedbackBox}>
          <Text style={styles.feedbackText}>{feedback}</Text>
        </View>
      ) : null}

      <View style={[styles.grid, isTwoColumn ? styles.gridRow : null]}>
        <View style={[styles.card, isMobile ? styles.cardMobile : null, styles.leftCol]}>
          {c.imageUrl ? (
            <Image
              source={{ uri: c.imageUrl }}
              style={[styles.previewImage, isMobile ? styles.previewImageMobile : null]}
              resizeMode="cover"
              accessibilityLabel="Complaint attachment"
            />
          ) : (
            <View style={styles.noImage}>
              <Text style={styles.muted}>No image attached</Text>
            </View>
          )}

          <View style={styles.metaGrid}>
            <Text style={styles.metaItem}>
              <Text style={styles.metaKey}>Student: </Text>
              {c.studentName ?? c.userId}
            </Text>
            <Text style={styles.metaItem}>
              <Text style={styles.metaKey}>Category: </Text>
              {c.category}
            </Text>
            <Text style={styles.metaItem}>
              <Text style={styles.metaKey}>Room / Location: </Text>
              {c.location}
            </Text>
            <Text style={styles.metaItem}>
              <Text style={styles.metaKey}>Assigned Staff: </Text>
              {c.assignedStaff ?? 'Unassigned'}
            </Text>
            <Text style={styles.metaItem}>
              <Text style={styles.metaKey}>Submitted: </Text>
              {formatDateTime(c.createdAt)}
            </Text>
          </View>

          <View style={styles.section}>
            <Text style={styles.sectionTitle}>Description</Text>
            <Text style={styles.description}>{c.description}</Text>
          </View>
        </View>

        <View style={[styles.rightCol]}>
          <View style={[styles.card, isMobile ? styles.cardMobile : null]}>
            <Text style={styles.sectionTitle}>Manage Complaint</Text>

            <Text style={styles.label}>Status</Text>
            <View style={styles.chipRow}>
              {STATUSES.map((s) => (
                <Pressable
                  key={s}
                  onPress={() => setSelectedStatus(s)}
                  style={[styles.chip, selectedStatus === s ? styles.chipActive : null]}
                >
                  <Text
                    style={[styles.chipText, selectedStatus === s ? styles.chipTextActive : null]}
                  >
                    {STATUS_META[s].label}
                  </Text>
                </Pressable>
              ))}
            </View>

            <Text style={styles.label}>Remarks</Text>
            <TextInput
              value={remarks}
              onChangeText={setRemarks}
              placeholder="Add resolution notes or remarks..."
              multiline
              numberOfLines={3}
              style={styles.textarea}
              accessibilityLabel="Admin remarks"
            />

            <Pressable
              onPress={handleUpdateStatus}
              disabled={updateStatusMutation.isPending}
              accessibilityRole="button"
              accessibilityLabel="Update status"
              style={styles.primaryBtn}
            >
              <Text style={styles.primaryBtnText}>
                {updateStatusMutation.isPending ? 'Updating...' : 'Update Status'}
              </Text>
            </Pressable>

            {c.status !== 'RESOLVED' ? (
              <>
                <View style={styles.divider} />

                <View style={styles.titleRow}>
                  <Text style={styles.label}>
                    Assign Staff ({showAllStaff ? 'All Departments' : c.category})
                  </Text>
                  <Pressable onPress={() => setShowAllStaff((v) => !v)}>
                    <Text style={styles.backLink}>
                      {showAllStaff ? `Filter by ${c.category}` : 'Show all staff'}
                    </Text>
                  </Pressable>
                </View>
                {(() => {
                  const allStaff = staffQuery.data ?? [];
                  const catNeedle = c.category.trim().toLowerCase();
                  const matchingStaff = showAllStaff
                    ? allStaff
                    : allStaff.filter((staff) => {
                        const depts =
                          staff.departments && staff.departments.length > 0
                            ? staff.departments
                            : staff.department.split(',').map((s) => s.trim());
                        return depts.some((d) => d.toLowerCase() === catNeedle);
                      });

                  if (matchingStaff.length === 0) {
                    return (
                      <Text style={styles.muted}>
                        No staff found for "{c.category}". Click "Show all staff" or add staff for{' '}
                        {c.category} in the Staff menu.
                      </Text>
                    );
                  }

                  return (
                    <View style={styles.chipRow}>
                      {matchingStaff.map((staff) => {
                        const active = selectedStaff === staff.name;
                        return (
                          <Pressable
                            key={staff.userId ?? staff.name}
                            onPress={() => handleAssignStaff(staff.name, staff.phone)}
                            style={[styles.chip, active ? styles.chipActive : null]}
                          >
                            <Text style={[styles.chipText, active ? styles.chipTextActive : null]}>
                              {staff.name} ({staff.department})
                            </Text>
                          </Pressable>
                        );
                      })}
                    </View>
                  );
                })()}
              </>
            ) : null}
          </View>

          <View style={[styles.card, isMobile ? styles.cardMobile : null]}>
            <Text style={styles.sectionTitle}>Status Timeline</Text>
            {c.updates.length === 0 ? (
              <Text style={styles.muted}>No status updates yet.</Text>
            ) : (
              <View style={styles.timeline}>
                {c.updates.map((u) => (
                  <View key={u.updateId} style={styles.timelineItem}>
                    <StatusBadge status={u.status} />
                    {u.remarks ? <Text style={styles.timelineRemarks}>{u.remarks}</Text> : null}
                    <Text style={styles.timelineDate}>{formatDateTime(u.updatedAt)}</Text>
                  </View>
                ))}
              </View>
            )}
          </View>
        </View>
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    gap: 16,
  },
  backLink: {
    color: COLORS.primary,
    fontSize: 14,
    fontWeight: '600',
  },
  titleRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    flexWrap: 'wrap',
    gap: 12,
  },
  heading: {
    fontSize: 22,
    fontWeight: '700',
    color: COLORS.text,
    flexShrink: 1,
  },
  headingMobile: {
    fontSize: 19,
  },
  feedbackBox: {
    backgroundColor: COLORS.primaryLight,
    padding: 12,
    borderRadius: 8,
  },
  feedbackText: {
    color: COLORS.primary,
    fontWeight: '600',
    fontSize: 14,
  },
  grid: {
    gap: 18,
  },
  gridRow: {
    flexDirection: 'row',
    alignItems: 'flex-start',
  },
  leftCol: {
    flex: 1.2,
  },
  rightCol: {
    flex: 1,
    gap: 18,
  },
  card: {
    backgroundColor: COLORS.surface,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: COLORS.border,
    padding: 20,
    gap: 14,
  },
  cardMobile: {
    padding: 14,
    gap: 12,
  },
  previewImage: {
    width: '100%',
    height: 260,
    borderRadius: 10,
    backgroundColor: COLORS.background,
  },
  previewImageMobile: {
    height: 200,
  },
  noImage: {
    height: 120,
    borderRadius: 10,
    backgroundColor: COLORS.background,
    alignItems: 'center',
    justifyContent: 'center',
  },
  metaGrid: {
    gap: 6,
  },
  metaItem: {
    fontSize: 14,
    color: COLORS.text,
  },
  metaKey: {
    fontWeight: '700',
  },
  section: {
    gap: 6,
  },
  sectionTitle: {
    fontSize: 16,
    fontWeight: '700',
    color: COLORS.text,
  },
  description: {
    fontSize: 14,
    lineHeight: 21,
    color: COLORS.text,
  },
  label: {
    fontSize: 13,
    fontWeight: '600',
    color: COLORS.textMuted,
  },
  chipRow: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 8,
  },
  chip: {
    paddingHorizontal: 12,
    paddingVertical: 7,
    borderRadius: 8,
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
  },
  chipTextActive: {
    color: '#FFFFFF',
    fontWeight: '600',
  },
  textarea: {
    borderWidth: 1,
    borderColor: COLORS.border,
    borderRadius: 8,
    padding: 10,
    minHeight: 84,
    fontSize: 14,
    color: COLORS.text,
    textAlignVertical: 'top',
  },
  primaryBtn: {
    backgroundColor: COLORS.primary,
    paddingVertical: 11,
    borderRadius: 8,
    alignItems: 'center',
  },
  primaryBtnText: {
    color: '#FFFFFF',
    fontWeight: '700',
    fontSize: 14,
  },
  divider: {
    height: 1,
    backgroundColor: COLORS.border,
    marginVertical: 4,
  },
  timeline: {
    gap: 12,
  },
  timelineItem: {
    paddingLeft: 12,
    borderLeftWidth: 3,
    borderLeftColor: COLORS.primary,
    gap: 4,
  },
  timelineRemarks: {
    fontSize: 14,
    color: COLORS.text,
  },
  timelineDate: {
    fontSize: 12,
    color: COLORS.textMuted,
  },
  muted: {
    color: COLORS.textMuted,
    fontSize: 14,
  },
  errorText: {
    color: COLORS.danger,
    fontSize: 14,
  },
});
