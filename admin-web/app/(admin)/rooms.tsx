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
  useCreateRoom,
  useDeleteRoom,
  useRooms,
  useUpdateRoom,
} from '../../src/hooks/useComplaints';
import type { RoomItem, RoomType, WashroomGender } from '../../src/types';
import { COLORS } from '../../src/utils/constants';

const ROOM_TYPE_OPTIONS: DropdownOption[] = [
  { value: 'CLASSROOM', label: 'Classroom', subtitle: 'Lecture rooms & halls' },
  { value: 'WASHROOM', label: 'Washroom', subtitle: 'Male / Female washroom with number' },
  { value: 'LAB', label: 'Lab', subtitle: 'Computer & science laboratories' },
  { value: 'ELECTRICAL', label: 'Electrical', subtitle: 'Electrical panel / room / corridor' },
  { value: 'INTERNET', label: 'Internet', subtitle: 'Wi-Fi zone / router / floor' },
  { value: 'OTHER', label: 'Other', subtitle: 'General campus location' },
];

const FILTER_TABS: Array<{ label: string; value: '' | RoomType }> = [
  { label: 'All', value: '' },
  { label: 'Classroom', value: 'CLASSROOM' },
  { label: 'Washroom', value: 'WASHROOM' },
  { label: 'Lab', value: 'LAB' },
  { label: 'Electrical', value: 'ELECTRICAL' },
  { label: 'Internet', value: 'INTERNET' },
];

export default function AdminRoomsPage() {
  const roomsQuery = useRooms();
  const createMutation = useCreateRoom();
  const updateMutation = useUpdateRoom();
  const deleteMutation = useDeleteRoom();

  const [filterType, setFilterType] = useState<'' | RoomType>('');
  const [editingId, setEditingId] = useState<string | null>(null);
  const [type, setType] = useState<RoomType>('CLASSROOM');
  const [name, setName] = useState('');
  const [building, setBuilding] = useState('');
  const [gender, setGender] = useState<WashroomGender>('Male');
  const [feedback, setFeedback] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const resetForm = () => {
    setEditingId(null);
    setName('');
    setBuilding('');
    setGender('Male');
  };

  const handleSave = async () => {
    setError(null);
    setFeedback(null);
    if (!name.trim()) {
      setError(type === 'WASHROOM' ? 'Washroom number is required.' : 'Room / location name is required.');
      return;
    }
    try {
      const payload = {
        type,
        name: name.trim(),
        building: building.trim() || undefined,
        gender: type === 'WASHROOM' ? gender : undefined,
      };
      if (editingId) {
        await updateMutation.mutateAsync({ roomId: editingId, input: payload });
        setFeedback('Room / location updated.');
      } else {
        await createMutation.mutateAsync(payload);
        setFeedback('Room / location added to Firebase.');
      }
      resetForm();
    } catch (err: any) {
      setError(err?.message || 'Failed to save room.');
    }
  };

  const handleEdit = (item: RoomItem) => {
    setEditingId(item.roomId);
    setType(item.type);
    setName(item.name);
    setBuilding(item.building ?? '');
    setGender(item.gender ?? 'Male');
    setError(null);
    setFeedback(null);
  };

  const handleDelete = async (item: RoomItem) => {
    setError(null);
    setFeedback(null);
    try {
      await deleteMutation.mutateAsync(item.roomId);
      setFeedback(`Deleted "${item.name}".`);
      if (editingId === item.roomId) resetForm();
    } catch (err: any) {
      setError(err?.message || 'Failed to delete room.');
    }
  };

  const allRooms = roomsQuery.data ?? [];
  const filtered = allRooms.filter((r) => !filterType || r.type === filterType);

  return (
    <View style={styles.container}>
      <Text style={styles.heading}>Rooms, Labs & Washrooms ({allRooms.length})</Text>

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
          {editingId ? 'Update Location' : 'Add Room / Lab / Washroom'}
        </Text>

        <SearchableDropdown
          label="Location Type"
          value={type}
          options={ROOM_TYPE_OPTIONS}
          onSelect={(opt) => setType(opt.value as RoomType)}
          searchPlaceholder="Search location type..."
        />

        {type === 'WASHROOM' ? (
          <View style={styles.field}>
            <Text style={styles.label}>Washroom Gender</Text>
            <View style={styles.chipRow}>
              {(['Male', 'Female'] as const).map((g) => (
                <Pressable
                  key={g}
                  onPress={() => setGender(g)}
                  style={[styles.chip, gender === g ? styles.chipActive : null]}
                >
                  <Text style={[styles.chipText, gender === g ? styles.chipTextActive : null]}>
                    {g}
                  </Text>
                </Pressable>
              ))}
            </View>
          </View>
        ) : null}

        <TextInput
          value={name}
          onChangeText={setName}
          placeholder={
            type === 'WASHROOM'
              ? 'Washroom Number (e.g., #1, #2, Floor 2 - #1)'
              : type === 'LAB'
                ? 'Lab Name / Number (e.g., Computer Lab 1)'
                : 'Room Number / Name (e.g., Room 301)'
          }
          style={styles.input}
        />

        <TextInput
          value={building}
          onChangeText={setBuilding}
          placeholder="Building / Floor (optional, e.g., Academic Building 2nd Floor)"
          style={styles.input}
        />

        <View style={styles.btnRow}>
          <Pressable
            onPress={handleSave}
            disabled={createMutation.isPending || updateMutation.isPending}
            style={styles.primaryBtn}
          >
            <Text style={styles.primaryBtnText}>
              {editingId ? 'Update' : '+ Add Location'}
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
        {FILTER_TABS.map((t) => (
          <Pressable
            key={t.label}
            onPress={() => setFilterType(t.value)}
            style={[styles.chip, filterType === t.value ? styles.chipActive : null]}
          >
            <Text style={[styles.chipText, filterType === t.value ? styles.chipTextActive : null]}>
              {t.label}
            </Text>
          </Pressable>
        ))}
      </View>

      <View style={styles.card}>
        <Text style={styles.sectionTitle}>Saved Locations ({filtered.length})</Text>
        {roomsQuery.isLoading ? (
          <ActivityIndicator color={COLORS.primary} />
        ) : roomsQuery.isError ? (
          <Text style={styles.errorText}>
            Failed to load rooms: {(roomsQuery.error as Error)?.message || 'Firestore error'}
          </Text>
        ) : filtered.length === 0 ? (
          <Text style={styles.empty}>No locations added yet in this category.</Text>
        ) : (
          <View style={styles.list}>
            {filtered.map((item) => (
              <View key={item.roomId} style={styles.row}>
                <View style={styles.info}>
                  <View style={styles.nameRow}>
                    <Text style={styles.name}>{item.name}</Text>
                    <Text style={styles.badge}>{item.type}</Text>
                    {item.gender ? <Text style={styles.genderBadge}>{item.gender}</Text> : null}
                  </View>
                  {item.building ? <Text style={styles.meta}>{item.building}</Text> : null}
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
  field: { gap: 6 },
  label: { fontSize: 13, fontWeight: '600', color: COLORS.text },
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
  info: { flex: 1, minWidth: 160, gap: 3 },
  nameRow: { flexDirection: 'row', flexWrap: 'wrap', alignItems: 'center', gap: 8 },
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
  genderBadge: {
    fontSize: 11,
    fontWeight: '700',
    color: '#7C3AED',
    backgroundColor: '#EDE9FE',
    paddingHorizontal: 8,
    paddingVertical: 2,
    borderRadius: 999,
  },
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
