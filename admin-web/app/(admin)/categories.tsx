import React, { useState } from 'react';
import {
  ActivityIndicator,
  Pressable,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';
import { SearchableDropdown, type DropdownOption } from '../../src/components/SearchableDropdown';
import {
  useCategories,
  useCreateCategory,
  useDeleteCategory,
  useUpdateCategory,
} from '../../src/hooks/useComplaints';
import type { CategoryItem, CategoryLocationType } from '../../src/types';
import { COLORS } from '../../src/utils/constants';

const LOCATION_TYPE_OPTIONS: DropdownOption[] = [
  { value: 'CLASSROOM', label: 'Classroom Dropdown', subtitle: 'Select from dynamic Classrooms' },
  { value: 'WASHROOM', label: 'Washroom (Male/Female + Number)', subtitle: 'Select Gender & Washroom #' },
  { value: 'LAB', label: 'Lab Dropdown', subtitle: 'Select from dynamic Labs' },
  { value: 'ELECTRICAL', label: 'Electrical Location Dropdown', subtitle: 'Select from Electrical / Rooms' },
  { value: 'INTERNET', label: 'Internet Location Dropdown', subtitle: 'Select from Internet / Rooms' },
  { value: 'TEXT', label: 'Custom Text Input', subtitle: 'User types location manually' },
];

export default function AdminCategoriesPage() {
  const categoriesQuery = useCategories();
  const createMutation = useCreateCategory();
  const updateMutation = useUpdateCategory();
  const deleteMutation = useDeleteCategory();

  const [editingId, setEditingId] = useState<string | null>(null);
  const [name, setName] = useState('');
  const [locationType, setLocationType] = useState<CategoryLocationType>('CLASSROOM');
  const [feedback, setFeedback] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const resetForm = () => {
    setEditingId(null);
    setName('');
    setLocationType('CLASSROOM');
  };

  const handleSave = async () => {
    setError(null);
    setFeedback(null);
    if (!name.trim()) {
      setError('Category name is required.');
      return;
    }
    try {
      if (editingId) {
        await updateMutation.mutateAsync({
          categoryId: editingId,
          name: name.trim(),
          locationType,
        });
        setFeedback(`Category "${name.trim()}" updated.`);
      } else {
        await createMutation.mutateAsync({ name: name.trim(), locationType });
        setFeedback(`Category "${name.trim()}" created.`);
      }
      resetForm();
    } catch (err: any) {
      setError(err?.message || 'Failed to save category.');
    }
  };

  const handleEdit = (item: CategoryItem) => {
    setEditingId(item.categoryId);
    setName(item.name);
    setLocationType(item.locationType);
    setError(null);
    setFeedback(null);
  };

  const handleDelete = async (item: CategoryItem) => {
    setError(null);
    setFeedback(null);
    try {
      await deleteMutation.mutateAsync(item.categoryId);
      setFeedback(`Deleted category "${item.name}".`);
      if (editingId === item.categoryId) resetForm();
    } catch (err: any) {
      setError(err?.message || 'Failed to delete category.');
    }
  };

  const items = categoriesQuery.data ?? [];

  return (
    <View style={styles.container}>
      <Text style={styles.heading}>Categories ({items.length})</Text>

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
          {editingId ? 'Update Category' : 'Add New Category'}
        </Text>

        <TextInput
          value={name}
          onChangeText={setName}
          placeholder="Category Name (e.g., Classroom, Washroom, Electrical, Internet, Lab)"
          style={styles.input}
        />

        <SearchableDropdown
          label="Location Picker Type"
          value={locationType}
          options={LOCATION_TYPE_OPTIONS}
          onSelect={(opt) => setLocationType(opt.value as CategoryLocationType)}
          searchPlaceholder="Search location type..."
        />

        <View style={styles.btnRow}>
          <Pressable
            onPress={handleSave}
            disabled={createMutation.isPending || updateMutation.isPending}
            style={styles.primaryBtn}
          >
            <Text style={styles.primaryBtnText}>
              {editingId ? 'Update Category' : '+ Add Category'}
            </Text>
          </Pressable>
          {editingId ? (
            <Pressable onPress={resetForm} style={styles.secondaryBtn}>
              <Text style={styles.secondaryBtnText}>Cancel</Text>
            </Pressable>
          ) : null}
        </View>
      </View>

      <View style={styles.card}>
        <Text style={styles.sectionTitle}>Category List (Firebase)</Text>
        {categoriesQuery.isLoading ? (
          <ActivityIndicator color={COLORS.primary} />
        ) : categoriesQuery.isError ? (
          <Text style={styles.errorText}>
            Failed to load categories:{' '}
            {(categoriesQuery.error as Error)?.message || 'Firestore error'}
          </Text>
        ) : items.length === 0 ? (
          <Text style={styles.empty}>
            No categories in Firebase yet. Add categories like Classroom, Washroom, Electrical,
            Internet, Lab above.
          </Text>
        ) : (
          <View style={styles.list}>
            {items.map((item) => (
              <View key={item.categoryId} style={styles.row}>
                <View style={styles.info}>
                  <Text style={styles.name}>{item.name}</Text>
                  <Text style={styles.meta}>Location Type: {item.locationType}</Text>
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
  info: { flex: 1, minWidth: 160, gap: 2 },
  name: { fontSize: 15, fontWeight: '700', color: COLORS.text },
  meta: { fontSize: 13, color: COLORS.textMuted },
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
