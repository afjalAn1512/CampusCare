import React, { useEffect, useState } from 'react';
import {
  ActivityIndicator,
  Pressable,
  StyleSheet,
  Switch,
  Text,
  TextInput,
  View,
} from 'react-native';
import { DEFAULT_MAINTENANCE_CONFIG } from '../../src/api/maintenance.api';
import { useMaintenance, useUpdateMaintenance } from '../../src/hooks/useComplaints';
import { useResponsive } from '../../src/hooks/useResponsive';
import { COLORS } from '../../src/utils/constants';

export default function AdminMaintenancePage() {
  const { isMobile } = useResponsive();
  const maintenanceQuery = useMaintenance();
  const updateMutation = useUpdateMaintenance();

  const [enabled, setEnabled] = useState(DEFAULT_MAINTENANCE_CONFIG.enabled);
  const [title, setTitle] = useState(DEFAULT_MAINTENANCE_CONFIG.title);
  const [message, setMessage] = useState(DEFAULT_MAINTENANCE_CONFIG.message);
  const [estimatedTime, setEstimatedTime] = useState('');
  const [feedback, setFeedback] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (maintenanceQuery.data) {
      setEnabled(maintenanceQuery.data.enabled);
      setTitle(maintenanceQuery.data.title);
      setMessage(maintenanceQuery.data.message);
      setEstimatedTime(maintenanceQuery.data.estimatedTime);
    }
  }, [maintenanceQuery.data]);

  const handleSave = async () => {
    setFeedback(null);
    setError(null);
    try {
      await updateMutation.mutateAsync({
        enabled,
        title,
        message,
        estimatedTime,
      });
      setFeedback(
        enabled
          ? 'Maintenance Mode is now ACTIVE in Firebase (appConfig/maintenance).'
          : 'Maintenance Mode is now OFF — app is live.',
      );
    } catch (err: any) {
      setError(err?.message || 'Failed to save maintenance settings.');
    }
  };

  return (
    <View style={styles.container}>
      <Text style={[styles.heading, isMobile ? styles.headingMobile : null]}>Maintenance Mode</Text>

      {feedback ? (
        <View style={styles.successBox}>
          <Text style={styles.successText}>{feedback}</Text>
        </View>
      ) : null}
      {error ? (
        <View style={styles.errorBox}>
          <Text style={styles.errorText}>{error}</Text>
        </View>
      ) : null}

      <View style={[styles.card, isMobile ? styles.cardMobile : null]}>
        {maintenanceQuery.isLoading ? (
          <ActivityIndicator color={COLORS.primary} />
        ) : (
          <>
            <View style={styles.toggleRow}>
              <View style={{ flex: 1, gap: 4 }}>
                <Text style={styles.sectionTitle}>Enable Maintenance Mode</Text>
                <Text style={[styles.statusText, enabled ? styles.statusActive : styles.statusOff]}>
                  {enabled
                    ? 'ACTIVE — Android app & Student/Staff portals show the maintenance screen.'
                    : 'OFF — All users can access the app normally.'}
                </Text>
              </View>
              <Switch value={enabled} onValueChange={setEnabled} />
            </View>

            <View style={styles.field}>
              <Text style={styles.label}>Title</Text>
              <TextInput
                value={title}
                onChangeText={setTitle}
                placeholder="Under Maintenance"
                style={styles.input}
              />
            </View>

            <View style={styles.field}>
              <Text style={styles.label}>Message</Text>
              <TextInput
                value={message}
                onChangeText={setMessage}
                placeholder="Explain what is happening..."
                multiline
                numberOfLines={3}
                style={[styles.input, styles.textarea]}
              />
            </View>

            <View style={styles.field}>
              <Text style={styles.label}>Estimated Return Time (optional)</Text>
              <TextInput
                value={estimatedTime}
                onChangeText={setEstimatedTime}
                placeholder="e.g., Today at 10:00 PM"
                style={styles.input}
              />
            </View>

            <Pressable
              onPress={handleSave}
              disabled={updateMutation.isPending}
              style={[styles.primaryBtn, isMobile ? styles.primaryBtnMobile : null]}
            >
              <Text style={styles.primaryBtnText}>
                {updateMutation.isPending ? 'Saving...' : 'Save to Firebase (appConfig/maintenance)'}
              </Text>
            </Pressable>
          </>
        )}
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: { gap: 16 },
  heading: { fontSize: 24, fontWeight: '700', color: COLORS.text },
  headingMobile: { fontSize: 20 },
  sectionTitle: { fontSize: 16, fontWeight: '700', color: COLORS.text },
  successBox: { backgroundColor: '#DCFCE7', borderRadius: 8, padding: 12 },
  successText: { color: '#166534', fontSize: 13, fontWeight: '600' },
  errorBox: { backgroundColor: '#FEE2E2', borderRadius: 8, padding: 12 },
  errorText: { color: COLORS.danger, fontSize: 13, fontWeight: '600' },
  card: {
    width: '100%',
    maxWidth: 640,
    backgroundColor: COLORS.surface,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: COLORS.border,
    padding: 20,
    gap: 14,
  },
  cardMobile: {
    padding: 14,
  },
  toggleRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    gap: 16,
    paddingBottom: 12,
    borderBottomWidth: 1,
    borderBottomColor: COLORS.border,
  },
  statusText: { fontSize: 13, fontWeight: '600' },
  statusActive: { color: COLORS.danger },
  statusOff: { color: '#16A34A' },
  field: { gap: 6 },
  label: { fontSize: 13, fontWeight: '600', color: COLORS.text },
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
  textarea: { minHeight: 80, textAlignVertical: 'top' },
  primaryBtn: {
    backgroundColor: COLORS.primary,
    paddingHorizontal: 18,
    paddingVertical: 11,
    borderRadius: 8,
    alignSelf: 'flex-start',
    alignItems: 'center',
  },
  primaryBtnMobile: {
    alignSelf: 'stretch',
  },
  primaryBtnText: { color: '#FFFFFF', fontWeight: '700', fontSize: 14 },
});
