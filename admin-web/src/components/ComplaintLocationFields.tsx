import React, { useMemo, useState } from 'react';
import { Pressable, StyleSheet, Text, TextInput, View } from 'react-native';
import { useCategories, useRooms } from '../hooks/useComplaints';
import type { CategoryLocationType, WashroomGender } from '../types';
import { COLORS } from '../utils/constants';
import { SearchableDropdown, type DropdownOption } from './SearchableDropdown';

interface ComplaintLocationFieldsProps {
  category: string;
  location: string;
  onCategoryChange: (category: string) => void;
  onLocationChange: (location: string) => void;
}

function inferLocationType(categoryName: string, explicit?: CategoryLocationType): CategoryLocationType {
  if (explicit) return explicit;
  const lower = categoryName.toLowerCase();
  if (lower.includes('washroom')) return 'WASHROOM';
  if (lower.includes('lab')) return 'LAB';
  if (lower.includes('electrical')) return 'ELECTRICAL';
  if (lower.includes('internet')) return 'INTERNET';
  if (lower.includes('classroom')) return 'CLASSROOM';
  return 'TEXT';
}

export function ComplaintLocationFields({
  category,
  location,
  onCategoryChange,
  onLocationChange,
}: ComplaintLocationFieldsProps) {
  const categoriesQuery = useCategories();
  const roomsQuery = useRooms();

  const [washroomGender, setWashroomGender] = useState<WashroomGender>('Male');

  const categories = categoriesQuery.data ?? [];
  const rooms = roomsQuery.data ?? [];

  const categoryOptions: DropdownOption[] = useMemo(
    () =>
      categories.map((c) => ({
        value: c.name,
        label: c.name,
        subtitle: c.locationType,
      })),
    [categories],
  );

  const selectedCatObj = useMemo(
    () => categories.find((c) => c.name.toLowerCase() === category.toLowerCase()),
    [categories, category],
  );

  const locationType = inferLocationType(category, selectedCatObj?.locationType);

  const roomOptions: DropdownOption[] = useMemo(() => {
    if (locationType === 'WASHROOM') {
      return rooms
        .filter((r) => r.type === 'WASHROOM' && (r.gender ?? 'Male') === washroomGender)
        .map((r) => ({
          value: `Washroom (${washroomGender}) ${r.name}${r.building ? ` - ${r.building}` : ''}`,
          label: r.name,
          subtitle: `${washroomGender}${r.building ? ` • ${r.building}` : ''}`,
        }));
    }

    const matchingByType = rooms.filter((r) => r.type === locationType);
    const pool =
      matchingByType.length > 0
        ? matchingByType
        : rooms.filter((r) => r.type !== 'WASHROOM');

    return pool.map((r) => ({
      value: r.building ? `${r.name} (${r.building})` : r.name,
      label: r.name,
      subtitle: [r.type, r.building].filter(Boolean).join(' • '),
    }));
  }, [rooms, locationType, washroomGender]);

  return (
    <View style={styles.container}>
      <SearchableDropdown
        label="Category"
        placeholder="Select Category..."
        searchPlaceholder="Search category..."
        value={category}
        options={categoryOptions}
        onSelect={(opt) => {
          onCategoryChange(opt.value);
          onLocationChange('');
        }}
        emptyText="No categories in Firebase yet. Admin must add categories first."
      />

      {locationType === 'WASHROOM' ? (
        <View style={styles.washroomBox}>
          <Text style={styles.label}>Washroom Gender</Text>
          <View style={styles.chipRow}>
            {(['Male', 'Female'] as const).map((g) => (
              <Pressable
                key={g}
                onPress={() => {
                  setWashroomGender(g);
                  onLocationChange('');
                }}
                style={[styles.chip, washroomGender === g ? styles.chipActive : null]}
              >
                <Text style={[styles.chipText, washroomGender === g ? styles.chipTextActive : null]}>
                  {g}
                </Text>
              </Pressable>
            ))}
          </View>

          {roomOptions.length > 0 ? (
            <SearchableDropdown
              label={`${washroomGender} Washroom Number`}
              placeholder="Select Washroom Number..."
              searchPlaceholder="Search washroom number..."
              value={location}
              options={roomOptions}
              onSelect={(opt) => onLocationChange(opt.value)}
              emptyText={`No ${washroomGender} washrooms added yet.`}
            />
          ) : (
            <TextInput
              value={location}
              onChangeText={onLocationChange}
              placeholder={`Enter ${washroomGender} Washroom Number (e.g., Washroom (${washroomGender}) #1)`}
              style={styles.input}
            />
          )}
        </View>
      ) : locationType !== 'TEXT' && roomOptions.length > 0 ? (
        <SearchableDropdown
          label={
            locationType === 'CLASSROOM'
              ? 'Classroom / Room'
              : locationType === 'LAB'
                ? 'Laboratory'
                : `${category || 'Room'} Location`
          }
          placeholder="Select Room / Location..."
          searchPlaceholder="Search room or building..."
          value={location}
          options={roomOptions}
          onSelect={(opt) => onLocationChange(opt.value)}
          emptyText="No rooms found."
        />
      ) : (
        <View style={styles.field}>
          <Text style={styles.label}>Room / Location</Text>
          <TextInput
            value={location}
            onChangeText={onLocationChange}
            placeholder="Enter room or location (e.g., Room 301)"
            style={styles.input}
          />
        </View>
      )}
    </View>
  );
}

const styles = StyleSheet.create({
  container: { gap: 12 },
  washroomBox: { gap: 10 },
  field: { gap: 6 },
  label: { fontSize: 13, fontWeight: '600', color: COLORS.text },
  chipRow: { flexDirection: 'row', gap: 10 },
  chip: {
    flex: 1,
    paddingVertical: 9,
    borderRadius: 8,
    borderWidth: 1,
    borderColor: COLORS.border,
    alignItems: 'center',
    backgroundColor: COLORS.background,
  },
  chipActive: { backgroundColor: COLORS.primary, borderColor: COLORS.primary },
  chipText: { fontSize: 14, fontWeight: '600', color: COLORS.text },
  chipTextActive: { color: '#FFFFFF' },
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
});
