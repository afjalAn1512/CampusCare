import React from 'react';
import { Redirect, Slot } from 'expo-router';
import { ActivityIndicator, StyleSheet, View } from 'react-native';
import { AdminLayout } from '../../src/components/AdminLayout';
import { useAuthStore } from '../../src/store/authStore';
import { COLORS } from '../../src/utils/constants';

export default function AdminGroupLayout() {
  const { token, user, hydrated } = useAuthStore();

  if (!hydrated) {
    return (
      <View style={styles.center}>
        <ActivityIndicator size="large" color={COLORS.primary} />
      </View>
    );
  }

  if (!token || user?.role !== 'ADMIN') {
    return <Redirect href="/login" />;
  }

  return (
    <AdminLayout>
      <Slot />
    </AdminLayout>
  );
}

const styles = StyleSheet.create({
  center: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: COLORS.background,
  },
});
