import React, { useMemo, useState } from 'react';
import {
  ActivityIndicator,
  Pressable,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';
import {
  MultiSearchableDropdown,
  type DropdownOption,
} from '../../src/components/SearchableDropdown';
import {
  useCategories,
  useCreateStaff,
  useDepartments,
  useStaff,
  useUpdateStaff,
} from '../../src/hooks/useComplaints';
import type { StaffMember } from '../../src/types';
import { COLORS } from '../../src/utils/constants';

export default function AdminStaffPage() {
  const staffQuery = useStaff();
  const staffDeptsQuery = useDepartments('STAFF');
  const categoriesQuery = useCategories();
  const createStaffMutation = useCreateStaff();
  const updateStaffMutation = useUpdateStaff();

  const [showForm, setShowForm] = useState(false);
  const [editingUserId, setEditingUserId] = useState<string | null>(null);
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('');
  const [departments, setDepartments] = useState<string[]>([]);
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const deptOptions: DropdownOption[] = useMemo(() => {
    const depts = staffDeptsQuery.data ?? [];
    if (depts.length > 0) {
      return depts.map((d) => ({ value: d.name, label: d.name, subtitle: 'Staff Department' }));
    }
    return (categoriesQuery.data ?? []).map((c) => ({
      value: c.name,
      label: c.name,
      subtitle: 'Category',
    }));
  }, [staffDeptsQuery.data, categoriesQuery.data]);

  const resetForm = () => {
    setEditingUserId(null);
    setName('');
    setEmail('');
    setPhone('');
    setDepartments([]);
    setPassword('');
    setError(null);
    setShowForm(false);
  };

  const handleStartEdit = (s: StaffMember) => {
    setError(null);
    setSuccess(null);
    setEditingUserId(s.userId ?? null);
    setName(s.name);
    setEmail(s.email ?? '');
    setPhone(s.phone ?? '');
    const parsedDepts =
      s.departments && s.departments.length > 0
        ? s.departments
        : s.department
            .split(',')
            .map((d) => d.trim())
            .filter(Boolean);
    setDepartments(parsedDepts);
    setPassword('');
    setShowForm(true);
  };

  const handleSave = async () => {
    setError(null);
    setSuccess(null);

    if (editingUserId) {
      if (!name.trim() || !phone.trim() || departments.length === 0) {
        setError('Please fill in name, phone, and at least one department.');
        return;
      }
      try {
        await updateStaffMutation.mutateAsync({
          userId: editingUserId,
          name: name.trim(),
          email: email.trim() || undefined,
          phone: phone.trim(),
          departments,
        });
        setSuccess(`Staff "${name.trim()}" updated.`);
        resetForm();
      } catch (err: any) {
        setError(err?.message || 'Failed to update staff.');
      }
      return;
    }

    if (
      !name.trim() ||
      !email.trim() ||
      !phone.trim() ||
      departments.length === 0 ||
      password.length < 8
    ) {
      setError(
        'Please fill in name, email, phone, at least one department, and password (min 8 characters).',
      );
      return;
    }

    try {
      await createStaffMutation.mutateAsync({
        name: name.trim(),
        email: email.trim(),
        phone: phone.trim(),
        departments,
        password,
      });
      setSuccess(`Staff "${name.trim()}" created in Firebase and ready to log in.`);
      resetForm();
    } catch (err: any) {
      setError(err?.message || 'Failed to create staff.');
    }
  };

  const staffList = staffQuery.data ?? [];
  const isSaving = createStaffMutation.isPending || updateStaffMutation.isPending;

  return (
    <View style={styles.container}>
      <View style={styles.headerRow}>
        <Text style={styles.heading}>Staff ({staffList.length})</Text>
        <Pressable
          onPress={() => {
            if (showForm) {
              resetForm();
            } else {
              setEditingUserId(null);
              setError(null);
              setShowForm(true);
            }
          }}
          accessibilityRole="button"
          style={styles.primaryBtn}
        >
          <Text style={styles.primaryBtnText}>
            {showForm ? 'Cancel' : '+ Create Staff'}
          </Text>
        </Pressable>
      </View>

      {success ? (
        <View style={styles.successBox}>
          <Text style={styles.successText}>{success}</Text>
        </View>
      ) : null}

      {showForm ? (
        <View style={styles.card}>
          <Text style={styles.sectionTitle}>
            {editingUserId
              ? 'Edit Staff Details'
              : 'Create New Staff (Direct Active — No Approval Needed)'}
          </Text>
          {error ? <Text style={styles.errorText}>{error}</Text> : null}

          <TextInput
            value={name}
            onChangeText={setName}
            placeholder="Full Name"
            style={styles.input}
          />
          <TextInput
            value={email}
            onChangeText={setEmail}
            placeholder="Email (e.g., staff@campus.edu)"
            autoCapitalize="none"
            keyboardType="email-address"
            editable={!editingUserId}
            style={[styles.input, editingUserId ? styles.inputDisabled : null]}
          />
          <TextInput
            value={phone}
            onChangeText={setPhone}
            placeholder="Phone Number (e.g., 018XXXXXXXX)"
            keyboardType="phone-pad"
            style={styles.input}
          />

          <MultiSearchableDropdown
            label="Departments (Select one or more)"
            placeholder="Select Staff Departments..."
            searchPlaceholder="Search department..."
            values={departments}
            options={deptOptions}
            onChange={setDepartments}
            emptyText="No staff departments in Firebase yet. Add them in Departments or Categories."
          />

          {!editingUserId ? (
            <TextInput
              value={password}
              onChangeText={setPassword}
              placeholder="Password (min 8 characters)"
              secureTextEntry
              style={styles.input}
            />
          ) : null}

          <View style={styles.btnRow}>
            <Pressable onPress={handleSave} disabled={isSaving} style={styles.primaryBtn}>
              <Text style={styles.primaryBtnText}>
                {isSaving
                  ? 'Saving...'
                  : editingUserId
                    ? 'Update Staff'
                    : 'Create Staff'}
              </Text>
            </Pressable>
            <Pressable onPress={resetForm} style={styles.secondaryBtn}>
              <Text style={styles.secondaryBtnText}>Cancel</Text>
            </Pressable>
          </View>
        </View>
      ) : null}

      <View style={styles.card}>
        <Text style={styles.sectionTitle}>Staff List (Firebase)</Text>
        {staffQuery.isLoading ? (
          <ActivityIndicator size="large" color={COLORS.primary} />
        ) : staffQuery.isError ? (
          <Text style={styles.errorText}>
            Failed to load staff: {(staffQuery.error as Error)?.message || 'Firestore error'}
          </Text>
        ) : staffList.length === 0 ? (
          <Text style={styles.empty}>
            No staff added in Firebase yet. Click "+ Create Staff" to add one.
          </Text>
        ) : (
          <View style={styles.list}>
            {staffList.map((s, idx) => (
              <View key={s.userId ?? `${s.name}-${idx}`} style={styles.row}>
                <View style={styles.info}>
                  <View style={styles.nameRow}>
                    <Text style={styles.name}>{s.name}</Text>
                    <Text style={styles.deptBadge}>{s.department}</Text>
                  </View>
                  <Text style={styles.meta}>
                    {s.email ? `${s.email} • ` : ''}
                    {s.phone || 'No phone'}
                  </Text>
                </View>

                {s.userId ? (
                  <Pressable onPress={() => handleStartEdit(s)} style={styles.editBtn}>
                    <Text style={styles.editBtnText}>Edit</Text>
                  </Pressable>
                ) : null}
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
  headerRow: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
    alignItems: 'center',
    gap: 12,
  },
  heading: { fontSize: 24, fontWeight: '700', color: COLORS.text },
  sectionTitle: { fontSize: 16, fontWeight: '700', color: COLORS.text },
  btnRow: { flexDirection: 'row', flexWrap: 'wrap', gap: 10 },
  primaryBtn: {
    backgroundColor: COLORS.primary,
    paddingHorizontal: 14,
    paddingVertical: 10,
    borderRadius: 8,
    alignSelf: 'flex-start',
  },
  primaryBtnText: { color: '#FFFFFF', fontWeight: '700', fontSize: 14 },
  secondaryBtn: {
    borderWidth: 1,
    borderColor: COLORS.border,
    paddingHorizontal: 14,
    paddingVertical: 10,
    borderRadius: 8,
  },
  secondaryBtnText: { color: COLORS.text, fontWeight: '600', fontSize: 14 },
  successBox: { backgroundColor: '#DCFCE7', borderRadius: 8, padding: 12 },
  successText: { color: '#166534', fontSize: 13, fontWeight: '600' },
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
  inputDisabled: {
    backgroundColor: COLORS.background,
    color: COLORS.textMuted,
  },
  list: { gap: 12 },
  row: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
    alignItems: 'center',
    gap: 10,
    paddingBottom: 12,
    borderBottomWidth: 1,
    borderBottomColor: COLORS.border,
  },
  info: { flex: 1, minWidth: 180, gap: 4 },
  nameRow: { flexDirection: 'row', flexWrap: 'wrap', alignItems: 'center', gap: 8 },
  name: { fontSize: 15, fontWeight: '700', color: COLORS.text },
  deptBadge: {
    fontSize: 11,
    fontWeight: '700',
    color: COLORS.primary,
    backgroundColor: COLORS.primaryLight,
    paddingHorizontal: 8,
    paddingVertical: 2,
    borderRadius: 999,
  },
  meta: { fontSize: 13, color: COLORS.textMuted },
  editBtn: {
    backgroundColor: COLORS.primaryLight,
    paddingHorizontal: 12,
    paddingVertical: 7,
    borderRadius: 8,
  },
  editBtnText: { color: COLORS.primary, fontWeight: '700', fontSize: 13 },
  empty: { color: COLORS.textMuted, fontSize: 14 },
  errorText: { color: COLORS.danger, fontSize: 14 },
});
