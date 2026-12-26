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
import { loginApi } from '../src/api/auth.api';
import { useResponsive } from '../src/hooks/useResponsive';
import { useAuthStore } from '../src/store/authStore';
import { COLORS } from '../src/utils/constants';

export default function LoginScreen() {
  const router = useRouter();
  const { isMobile } = useResponsive();
  const { token, user, login } = useAuthStore();

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  if (token && user?.role === 'ADMIN') return <Redirect href="/dashboard" />;
  if (token && user?.role === 'STAFF') return <Redirect href="/staff" />;
  if (token && user?.role === 'STUDENT') return <Redirect href="/student" />;

  const handleSubmit = async () => {
    setError(null);
    if (!email.trim() || !password) {
      setError('Please enter your email and password.');
      return;
    }

    setLoading(true);
    try {
      const data = await loginApi(email.trim(), password);
      login(data.token, {
        userId: data.userId,
        name: data.name || 'User',
        email: data.email || email.trim(),
        phone: data.phone,
        studentId: data.studentId,
        department: data.department,
        role: data.role,
        approvalStatus: data.approvalStatus,
      });

      if (data.role === 'ADMIN') router.replace('/dashboard');
      else if (data.role === 'STAFF') router.replace('/staff');
      else router.replace('/student');
    } catch (err: any) {
      setError(err?.message || 'Login failed. Please check your credentials.');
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
        <Text style={styles.subtitle}>Admin, Staff & Student Portal Login</Text>

        {error ? (
          <View style={styles.errorBox}>
            <Text style={styles.errorText}>{error}</Text>
          </View>
        ) : null}

        <View style={styles.field}>
          <Text style={styles.label}>Email</Text>
          <TextInput
            value={email}
            onChangeText={setEmail}
            placeholder="admin@campus.edu"
            autoCapitalize="none"
            keyboardType="email-address"
            style={styles.input}
            accessibilityLabel="Email"
          />
        </View>

        <View style={styles.field}>
          <Text style={styles.label}>Password</Text>
          <TextInput
            value={password}
            onChangeText={setPassword}
            placeholder="••••••••"
            secureTextEntry
            onSubmitEditing={handleSubmit}
            style={styles.input}
            accessibilityLabel="Password"
          />
        </View>

        <Pressable
          onPress={handleSubmit}
          disabled={loading}
          accessibilityRole="button"
          accessibilityLabel="Login"
          style={({ pressed }) => [
            styles.button,
            loading ? styles.buttonDisabled : null,
            pressed ? styles.buttonPressed : null,
          ]}
        >
          {loading ? (
            <ActivityIndicator color="#FFFFFF" />
          ) : (
            <Text style={styles.buttonText}>Login</Text>
          )}
        </Pressable>

        <Pressable
          onPress={() => router.push('/register')}
          accessibilityRole="link"
          style={styles.linkBtn}
        >
          <Text style={styles.linkText}>Need a Student or Staff account? Create Account</Text>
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
    maxWidth: 420,
    backgroundColor: COLORS.surface,
    borderRadius: 14,
    borderWidth: 1,
    borderColor: COLORS.border,
    padding: 28,
    gap: 14,
  },
  cardMobile: {
    padding: 20,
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
  errorBox: {
    backgroundColor: '#FEE2E2',
    borderRadius: 8,
    padding: 12,
  },
  errorText: {
    color: COLORS.danger,
    fontSize: 13,
    fontWeight: '600',
  },
  field: {
    gap: 6,
  },
  label: {
    fontSize: 13,
    fontWeight: '600',
    color: COLORS.text,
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
  button: {
    marginTop: 4,
    backgroundColor: COLORS.primary,
    borderRadius: 8,
    paddingVertical: 12,
    alignItems: 'center',
  },
  buttonDisabled: {
    opacity: 0.7,
  },
  buttonPressed: {
    opacity: 0.9,
  },
  buttonText: {
    color: '#FFFFFF',
    fontSize: 15,
    fontWeight: '700',
  },
  linkBtn: {
    marginTop: 6,
    alignItems: 'center',
  },
  linkText: {
    color: COLORS.primary,
    fontSize: 13,
    fontWeight: '600',
  },
});
