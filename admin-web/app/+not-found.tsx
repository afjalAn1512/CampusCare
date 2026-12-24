import React from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';
import { useRouter } from 'expo-router';
import { COLORS } from '../src/utils/constants';

export default function NotFoundScreen() {
  const router = useRouter();
  return (
    <View style={styles.page}>
      <Text style={styles.code}>404</Text>
      <Text style={styles.message}>Page not found</Text>
      <Pressable
        onPress={() => router.replace('/dashboard')}
        accessibilityRole="button"
        accessibilityLabel="Go to Dashboard"
        style={styles.button}
      >
        <Text style={styles.buttonText}>Go to Dashboard</Text>
      </Pressable>
    </View>
  );
}

const styles = StyleSheet.create({
  page: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: COLORS.background,
    gap: 12,
    padding: 24,
    minHeight: '100%' as unknown as number,
  },
  code: {
    fontSize: 48,
    fontWeight: '800',
    color: COLORS.primary,
  },
  message: {
    fontSize: 18,
    color: COLORS.textMuted,
  },
  button: {
    marginTop: 8,
    backgroundColor: COLORS.primary,
    paddingHorizontal: 20,
    paddingVertical: 11,
    borderRadius: 8,
  },
  buttonText: {
    color: '#FFFFFF',
    fontWeight: '700',
    fontSize: 14,
  },
});
