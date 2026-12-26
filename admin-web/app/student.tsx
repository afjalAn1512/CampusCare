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
import { useCreateComplaint, useMaintenance, useMyComplaints } from '../src/hooks/useComplaints';
import { useResponsive } from '../src/hooks/useResponsive';
import { useAuthStore } from '../src/store/authStore';
import { COLORS, formatDate } from '../src/utils/constants';

export default function StudentPortalScreen() {
  const router = useRouter();
  const { isMobile } = useResponsive();
  const { token, user, hydrated, logout } = useAuthStore();

  const [category, setCategory] = useState('');
  const [title, setTitle] = useState('');
  const [location, setLocation] = useState('');
  const [description, setDescription] = useState('');
  const [feedback, setFeedback] = useState<string | null>(null);

  const maintenanceQuery = useMaintenance();
  const myComplaintsQuery = useMyComplaints(user?.userId ?? '');
  const createMutation = useCreateComplaint();

  if (!hydrated) {
    return (
      <View style={styles.center}>
        <ActivityIndicator size="large" color={COLORS.primary} />
      </View>
    );
  }

  if (!token || user?.role !== 'STUDENT') {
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

  const handleSubmit = async () => {
    setFeedback(null);
    if (!category.trim() || !title.trim() || !location.trim() || !description.trim()) {
      setFeedback('Please select category, room/location, title, and description.');
      return;
    }
    try {
      await createMutation.mutateAsync({
        category,
        title: title.trim(),
        location: location.trim(),
        description: description.trim(),
      });
      setTitle('');
      setLocation('');
      setDescription('');
      setFeedback('Complaint submitted successfully!');
    } catch (err: any) {
      setFeedback(err?.message || 'Failed to submit complaint.');
    }
  };

  const complaints = myComplaintsQuery.data ?? [];

  return (
    <ScrollView contentContainerStyle={[styles.page, isMobile ? styles.pageMobile : null]}>
      <View style={styles.header}>
        <View style={styles.headerInfo}>
          <Text style={[styles.brand, isMobile ? styles.brandMobile : null]}>
            CampusCare — Student Panel
          </Text>
          <Text style={styles.sub}>
            Welcome, {user.name} ({user.email})
          </Text>
        </View>
        <Pressable onPress={handleLogout} style={styles.logoutBtn}>
          <Text style={styles.logoutText}>Logout</Text>
        </Pressable>
      </View>

      <View style={[styles.card, isMobile ? styles.cardMobile : null]}>
        <Text style={styles.sectionTitle}>Submit New Complaint</Text>
        {feedback ? <Text style={styles.feedback}>{feedback}</Text> : null}

        <ComplaintLocationFields
          category={category}
          location={location}
          onCategoryChange={setCategory}
          onLocationChange={setLocation}
        />

        <TextInput
          value={title}
          onChangeText={setTitle}
          placeholder="Complaint title"
          style={styles.input}
        />
        <TextInput
          value={description}
          onChangeText={setDescription}
          placeholder="Describe the issue..."
          multiline
          numberOfLines={3}
          style={[styles.input, styles.textarea]}
        />

        <Pressable
          onPress={handleSubmit}
          disabled={createMutation.isPending}
          style={[styles.primaryBtn, isMobile ? styles.primaryBtnMobile : null]}
        >
          <Text style={styles.primaryBtnText}>
            {createMutation.isPending ? 'Submitting...' : 'Submit Complaint'}
          </Text>
        </Pressable>
      </View>

      <View style={[styles.card, isMobile ? styles.cardMobile : null]}>
        <Text style={styles.sectionTitle}>My Complaints ({complaints.length})</Text>
        {myComplaintsQuery.isLoading ? (
          <ActivityIndicator color={COLORS.primary} />
        ) : myComplaintsQuery.isError ? (
          <Text style={{ color: COLORS.danger, fontSize: 13 }}>
            Failed to load complaints: {(myComplaintsQuery.error as Error)?.message || 'Firestore error'}
          </Text>
        ) : complaints.length === 0 ? (
          <Text style={styles.muted}>You haven't submitted any complaints yet.</Text>
        ) : (
          <View style={styles.list}>
            {complaints.map((c) => (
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
  brand: { fontSize: 22, fontWeight: '800', color: COLORS.primary },
  brandMobile: { fontSize: 19 },
  sub: { fontSize: 13, color: COLORS.textMuted },
  logoutBtn: {
    backgroundColor: COLORS.danger,
    paddingHorizontal: 14,
    paddingVertical: 8,
    borderRadius: 8,
  },
  logoutText: { color: '#FFFFFF', fontWeight: '700', fontSize: 13 },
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
  feedback: { fontSize: 13, fontWeight: '600', color: COLORS.primary },
  chipRow: { flexDirection: 'row', flexWrap: 'wrap', gap: 8 },
  chip: {
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 999,
    borderWidth: 1,
    borderColor: COLORS.border,
    backgroundColor: COLORS.background,
  },
  chipActive: { backgroundColor: COLORS.primary, borderColor: COLORS.primary },
  chipText: { fontSize: 13, color: COLORS.text, fontWeight: '500' },
  chipTextActive: { color: '#FFFFFF', fontWeight: '600' },
  input: {
    borderWidth: 1,
    borderColor: COLORS.border,
    borderRadius: 8,
    paddingHorizontal: 12,
    paddingVertical: 10,
    fontSize: 14,
    backgroundColor: '#FFFFFF',
    color: COLORS.text,
  },
  textarea: { minHeight: 76, textAlignVertical: 'top' },
  primaryBtn: {
    backgroundColor: COLORS.primary,
    paddingHorizontal: 16,
    paddingVertical: 11,
    borderRadius: 8,
    alignSelf: 'flex-start',
    alignItems: 'center',
  },
  primaryBtnMobile: {
    alignSelf: 'stretch',
  },
  primaryBtnText: { color: '#FFFFFF', fontWeight: '700', fontSize: 14 },
  list: { gap: 10 },
  item: {
    borderWidth: 1,
    borderColor: COLORS.border,
    borderRadius: 10,
    padding: 14,
    gap: 6,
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
});
