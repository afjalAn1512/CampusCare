import React from 'react';
import { Redirect } from 'expo-router';
import { ActivityIndicator, View } from 'react-native';
import { useAuthStore } from '../src/store/authStore';
import { COLORS } from '../src/utils/constants';

export default function IndexRedirect() {
  const { token, user, hydrated } = useAuthStore();

  if (!hydrated) {
    return (
      <View style={{ flex: 1, alignItems: 'center', justifyContent: 'center' }}>
        <ActivityIndicator size="large" color={COLORS.primary} />
      </View>
    );
  }

  if (token && user?.role === 'ADMIN') return <Redirect href="/dashboard" />;
  if (token && user?.role === 'STAFF') return <Redirect href="/staff" />;
  if (token && user?.role === 'STUDENT') return <Redirect href="/student" />;
  return <Redirect href="/login" />;
}
