import React, { useMemo, useState } from 'react';
import {
  ActivityIndicator,
  Pressable,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';
import { useRouter } from 'expo-router';
import { registerApi } from '../src/api/auth.api';
import {
  MultiSearchableDropdown,
  SearchableDropdown,
  type DropdownOption,
} from '../src/components/SearchableDropdown';
import { useDepartments } from '../src/hooks/useComplaints';
import { useResponsive } from '../src/hooks/useResponsive';
import { COLORS } from '../src/utils/constants';

export default function RegisterScreen() {
  const router = useRouter();
  const { isMobile } = useResponsive();
  const [role, setRole] = useState<'STUDENT' | 'STAFF'>('STUDENT');
  const [studentId, setStudentId] = useState('');
  const [department, setDepartment] = useState('');
  const [staffDepartments, setStaffDepartments] = useState<string[]>([]);
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const departmentsQuery = useDepartments(role);

  const departmentOptions: DropdownOption[] = useMemo(
    () =>
      (departmentsQuery.data ?? []).map((d) => ({
        value: d.name,
        label: d.name,
        subtitle: d.type === 'STUDENT' ? 'Student Department' : 'Staff Department',
      })),
    [departmentsQuery.data],
  );

  const handleRoleChange = (nextRole: 'STUDENT' | 'STAFF') => {
    setRole(nextRole);
    setDepartment('');
    setStaffDepartments([]);
  };

  const handleRegister = async () => {
    setError(null);
    setSuccess(null);

    if (role === 'STUDENT' && !studentId.trim()) {
      setError('Please enter your Student ID.');
      return;
    }
    if (role === 'STUDENT' && !department.trim()) {
      setError('Please select your department.');
      return;
    }
    if (role === 'STAFF' && staffDepartments.length === 0) {
      setError('Please select at least one department.');
      return;
    }
    if (!name.trim() || !email.trim() || !phone.trim() || password.length < 8) {
      setError('Fill in all fields (password must be at least 8 characters).');
      return;
    }

    setLoading(true);
    try {
      await registerApi({
        name: name.trim(),
        email: email.trim(),
        phone: phone.trim(),
        password,
        role,
        studentId: role === 'STUDENT' ? studentId.trim() : undefined,
        department: role === 'STUDENT' ? department.trim() : staffDepartments.join(', '),
        departments: role === 'STAFF' ? staffDepartments : [department.trim()],
      });
      setSuccess(
        `${role === 'STAFF' ? 'Staff' : 'Student'} account created! Please wait for Admin approval before logging in.`,
      );
      setStudentId('');
      setDepartment('');
      setStaffDepartments([]);
      setName('');
      setEmail('');
      setPhone('');
      setPassword('');
    } catch (err: any) {
      setError(err?.message || 'Registration failed.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <ScrollView
      contentContainerStyle={[styles.page, isMobile ? styles.pageMobile : null]}
      keyboardShouldPersistTaps="handled"
    >
      <View style={[styles.card, isMobile ? styles.cardMobile : null]}>
        <Text style={styles.brand}>CampusCare</Text>
        <Text style={styles.subtitle}>Create Student or Staff Account</Text>

        {error ? (
          <View style={styles.errorBox}>
            <Text style={styles.errorText}>{error}</Text>
          </View>
        ) : null}

        {success ? (
          <View style={styles.successBox}>
            <Text style={styles.successText}>{success}</Text>
          </View>
        ) : null}

        <View style={styles.field}>
          <Text style={styles.label}>Account Type</Text>
          <View style={styles.roleRow}>
            {(['STUDENT', 'STAFF'] as const).map((r) => (
              <Pressable
                key={r}
                onPress={() => handleRoleChange(r)}
                style={[styles.roleChip, role === r ? styles.roleChipActive : null]}
              >
                <Text style={[styles.roleChipText, role === r ? styles.roleChipTextActive : null]}>
                  {r === 'STUDENT' ? 'Student' : 'Staff'}
                </Text>
              </Pressable>
            ))}
          </View>
        </View>

        {role === 'STUDENT' ? (
          <View style={styles.field}>
            <Text style={styles.label}>Student ID</Text>
            <TextInput
              value={studentId}
              onChangeText={setStudentId}
              placeholder="e.g., 211-0012-011"
              style={styles.input}
              accessibilityLabel="Student ID"
            />
          </View>
        ) : null}

        {role === 'STAFF' ? (
          <MultiSearchableDropdown
            label="Departments (Select one or more)"
            placeholder="Select Staff Departments..."
            searchPlaceholder="Search department..."
            values={staffDepartments}
            options={departmentOptions}
            onChange={setStaffDepartments}
            emptyText="No staff departments in Firebase yet. Ask Admin to add them."
          />
        ) : (
          <SearchableDropdown
            label="Department"
            placeholder="Select Department..."
            searchPlaceholder="Search department..."
            value={department}
            options={departmentOptions}
            onSelect={(opt) => setDepartment(opt.value)}
            emptyText="No student departments in Firebase yet. Ask Admin to add them."
          />
        )}

        <View style={styles.field}>
          <Text style={styles.label}>Full Name</Text>
          <TextInput
            value={name}
            onChangeText={setName}
            placeholder="Your full name"
            style={styles.input}
          />
        </View>

        <View style={styles.field}>
          <Text style={styles.label}>Email</Text>
          <TextInput
            value={email}
            onChangeText={setEmail}
            placeholder="name@campus.edu"
            autoCapitalize="none"
            keyboardType="email-address"
            style={styles.input}
          />
        </View>

        <View style={styles.field}>
          <Text style={styles.label}>Phone</Text>
          <TextInput
            value={phone}
            onChangeText={setPhone}
            placeholder="017XXXXXXXX"
            keyboardType="phone-pad"
            style={styles.input}
          />
        </View>

        <View style={styles.field}>
          <Text style={styles.label}>Password (min 8 characters)</Text>
          <TextInput
            value={password}
            onChangeText={setPassword}
            placeholder="••••••••"
            secureTextEntry
            onSubmitEditing={handleRegister}
            style={styles.input}
          />
        </View>

        <Pressable
          onPress={handleRegister}
          disabled={loading}
          style={[styles.button, loading ? styles.buttonDisabled : null]}
        >
          {loading ? (
            <ActivityIndicator color="#FFFFFF" />
          ) : (
            <Text style={styles.buttonText}>Submit for Admin Approval</Text>
          )}
        </Pressable>

        <Pressable onPress={() => router.replace('/login')} style={styles.linkBtn}>
          <Text style={styles.linkText}>Already approved? Back to Login</Text>
        </Pressable>
      </View>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  page: {
    flexGrow: 1,
    backgroundColor: COLORS.background,
    alignItems: 'center',
    justifyContent: 'center',
    padding: 20,
  },
  pageMobile: {
    padding: 14,
  },
  card: {
    width: '100%',
    maxWidth: 460,
    backgroundColor: COLORS.surface,
    borderRadius: 14,
    borderWidth: 1,
    borderColor: COLORS.border,
    padding: 28,
    gap: 14,
  },
  cardMobile: {
    padding: 18,
  },
  brand: {
    fontSize: 28,
    fontWeight: '800',
    color: COLORS.primary,
    textAlign: 'center',
  },
  subtitle: {
    fontSize: 14,
    color: COLORS.textMuted,
    textAlign: 'center',
    marginBottom: 4,
  },
  errorBox: { backgroundColor: '#FEE2E2', borderRadius: 8, padding: 12 },
  errorText: { color: COLORS.danger, fontSize: 13, fontWeight: '600' },
  successBox: { backgroundColor: '#DCFCE7', borderRadius: 8, padding: 12 },
  successText: { color: '#166534', fontSize: 13, fontWeight: '600' },
  field: { gap: 6 },
  label: { fontSize: 13, fontWeight: '600', color: COLORS.text },
  roleRow: { flexDirection: 'row', gap: 10 },
  roleChip: {
    flex: 1,
    paddingVertical: 10,
    borderRadius: 8,
    borderWidth: 1,
    borderColor: COLORS.border,
    alignItems: 'center',
    backgroundColor: COLORS.background,
  },
  roleChipActive: { backgroundColor: COLORS.primary, borderColor: COLORS.primary },
  roleChipText: { fontSize: 14, fontWeight: '600', color: COLORS.text },
  roleChipTextActive: { color: '#FFFFFF' },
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
  button: {
    marginTop: 4,
    backgroundColor: COLORS.primary,
    borderRadius: 8,
    paddingVertical: 12,
    alignItems: 'center',
  },
  buttonDisabled: { opacity: 0.7 },
  buttonText: { color: '#FFFFFF', fontSize: 15, fontWeight: '700' },
  linkBtn: { marginTop: 6, alignItems: 'center' },
  linkText: { color: COLORS.primary, fontSize: 13, fontWeight: '600' },
});
