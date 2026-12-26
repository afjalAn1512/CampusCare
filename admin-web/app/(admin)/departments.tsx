import React, { useState } from 'react';
import {
  ActivityIndicator,
  Pressable,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';
import {
  useCreateDepartment,
  useDeleteDepartment,
  useDepartments,
  useUpdateDepartment,
} from '../../src/hooks/useComplaints';
import type { DepartmentItem, DepartmentType } from '../../src/types';
import { COLORS } from '../../src/utils/constants';

export default function AdminDepartmentsPage() {
  const departmentsQuery = useDepartments();
  const createMutation = useCreateDepartment();
  const updateMutation = useUpdateDepartment();
  const deleteMutation = useDeleteDepartment();

  const [filter, setFilter] = useState<'' | DepartmentType>('');
  const [editingId, setEditingId] = useState<string | null>(null);
  const [name, setName] = useState('');
  const [type, setType] = useState<DepartmentType>('STUDENT');
  const [feedback, setFeedback] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const resetForm = () => {
    setEditingId(null);
    setName('');
  };

  const handleSave = async () => {
    setError(null);
    setFeedback(null);
    if (!name.trim()) {
      setError('Department name is required.');
      return;
    }
    try {
      if (editingId) {
        await updateMutation.mutateAsync({ departmentId: editingId, name: name.trim(), type });
        setFeedback(`Updated department "${name.trim()}".`);
      } else {
        await createMutation.mutateAsync({ name: name.trim(), type });
        setFeedback(`Added ${type.toLowerCase()} department "${name.trim()}".`);
      }
      resetForm();
    } catch (err: any) {
      setError(err?.message || 'Failed to save department.');
    }
  };

  const handleEdit = (item: DepartmentItem) => {
    setEditingId(item.departmentId);
    setName(item.name);
    setType(item.type);
    setError(null);
    setFeedback(null);
  };

  const handleDelete = async (item: DepartmentItem) => {
    setError(null);
    setFeedback(null);
    try {
      await deleteMutation.mutateAsync(item.departmentId);
      setFeedback(`Deleted department "${item.name}".`);
      if (editingId === item.departmentId) resetForm();
    } catch (err: any) {
      setError(err?.message || 'Failed to delete department.');
    }
  };

  const all = departmentsQuery.data ?? [];
  const filtered = all.filter((d) => !filter || d.type === filter);

  return (
    <View style={styles.container}>
      <Text style={styles.heading}>Departments ({all.length})</Text>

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

      <View style={styles.card}>
        <Text style={styles.sectionTitle}>
          {editingId ? 'Update Department' : 'Add Student / Staff Department'}
        </Text>

        <View style={styles.chipRow}>
          {(['STUDENT', 'STAFF'] as const).map((t) => (
            <Pressable
              key={t}
              onPress={() => setType(t)}
              style={[styles.chip, type === t ? styles.chipActive : null]}
            >
              <Text style={[styles.chipText, type === t ? styles.chipTextActive : null]}>
                {t === 'STUDENT' ? 'Student Department' : 'Staff Department'}
              </Text>
            </Pressable>
          ))}
        </View>

        <TextInput
          value={name}
          onChangeText={setName}
          placeholder={
            type === 'STUDENT'
              ? 'Department Name (e.g., CSE, EEE, BBA, English)'
              : 'Staff Department (e.g., Electrical, Internet, Lab)'
          }
          style={styles.input}
        />

        <View style={styles.btnRow}>
          <Pressable
            onPress={handleSave}
            disabled={createMutation.isPending || updateMutation.isPending}
            style={styles.primaryBtn}
          >
            <Text style={styles.primaryBtnText}>
              {editingId ? 'Update Department' : '+ Add Department'}
            </Text>
          </Pressable>
          {editingId ? (
            <Pressable onPress={resetForm} style={styles.secondaryBtn}>
              <Text style={styles.secondaryBtnText}>Cancel</Text>
            </Pressable>
          ) : null}
        </View>
      </View>

      <View style={styles.chipRow}>
        {[
          { label: 'All', value: '' as const },
          { label: 'Student', value: 'STUDENT' as const },
          { label: 'Staff', value: 'STAFF' as const },
        ].map((tab) => (
          <Pressable
            key={tab.label}
            onPress={() => setFilter(tab.value)}
            style={[styles.chip, filter === tab.value ? styles.chipActive : null]}
          >
            <Text style={[styles.chipText, filter === tab.value ? styles.chipTextActive : null]}>
              {tab.label}
            </Text>
          </Pressable>
        ))}
      </View>

      <View style={styles.card}>
        <Text style={styles.sectionTitle}>Department List (Firebase)</Text>
        {departmentsQuery.isLoading ? (
          <ActivityIndicator color={COLORS.primary} />
        ) : departmentsQuery.isError ? (
          <Text style={styles.errorText}>
            Failed to load departments:{' '}
            {(departmentsQuery.error as Error)?.message || 'Firestore error'}
          </Text>
        ) : filtered.length === 0 ? (
          <Text style={styles.empty}>No departments added in Firebase yet.</Text>
        ) : (
          <View style={styles.list}>
            {filtered.map((item) => (
              <View key={item.departmentId} style={styles.row}>
                <View style={styles.info}>
                  <Text style={styles.name}>{item.name}</Text>
                  <Text style={styles.badge}>{item.type}</Text>
                </View>
                <View style={styles.actions}>
                  <Pressable onPress={() => handleEdit(item)} style={styles.editBtn}>
                    <Text style={styles.editBtnText}>Edit</Text>
                  </Pressable>
                  <Pressable onPress={() => handleDelete(item)} style={styles.deleteBtn}>
                    <Text style={styles.deleteBtnText}>Delete</Text>
                  </Pressable>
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
  successBox: { backgroundColor: '#DCFCE7', borderRadius: 8, padding: 12 },
  successText: { color: '#166534', fontSize: 13, fontWeight: '600' },
  errorBox: { backgroundColor: '#FEE2E2', borderRadius: 8, padding: 12 },
  errorText: { color: COLORS.danger, fontSize: 13, fontWeight: '600' },
  card: {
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
  btnRow: { flexDirection: 'row', flexWrap: 'wrap', gap: 10 },
  primaryBtn: {
    backgroundColor: COLORS.primary,
    paddingHorizontal: 16,
    paddingVertical: 10,
    borderRadius: 8,
  },
  primaryBtnText: { color: '#FFFFFF', fontWeight: '700', fontSize: 14 },
  secondaryBtn: {
    borderWidth: 1,
    borderColor: COLORS.border,
    paddingHorizontal: 16,
    paddingVertical: 10,
    borderRadius: 8,
  },
  secondaryBtnText: { color: COLORS.text, fontWeight: '600', fontSize: 14 },
  list: { gap: 10 },
  row: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
    alignItems: 'center',
    gap: 10,
    paddingBottom: 10,
    borderBottomWidth: 1,
    borderBottomColor: COLORS.border,
  },
  info: { flex: 1, minWidth: 160, flexDirection: 'row', flexWrap: 'wrap', alignItems: 'center', gap: 8 },
  name: { fontSize: 15, fontWeight: '700', color: COLORS.text },
  badge: {
    fontSize: 11,
    fontWeight: '700',
    color: COLORS.primary,
    backgroundColor: COLORS.primaryLight,
    paddingHorizontal: 8,
    paddingVertical: 2,
    borderRadius: 999,
  },
  actions: { flexDirection: 'row', flexWrap: 'wrap', gap: 8 },
  editBtn: {
    backgroundColor: COLORS.primaryLight,
    paddingHorizontal: 12,
    paddingVertical: 7,
    borderRadius: 8,
  },
  editBtnText: { color: COLORS.primary, fontWeight: '700', fontSize: 13 },
  deleteBtn: {
    backgroundColor: '#FEE2E2',
    paddingHorizontal: 12,
    paddingVertical: 7,
    borderRadius: 8,
  },
  deleteBtnText: { color: COLORS.danger, fontWeight: '700', fontSize: 13 },
  empty: { color: COLORS.textMuted, fontSize: 14 },
});
