import React from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';
import { COLORS } from '../utils/constants';

interface StatCardProps {
  label: string;
  value: number | string;
  accentColor: string;
  onPress?: () => void;
}

export function StatCard({ label, value, accentColor, onPress }: StatCardProps) {
  return (
    <Pressable
      onPress={onPress}
      accessibilityRole={onPress ? 'button' : 'summary'}
      accessibilityLabel={`${label}: ${value}`}
      style={({ pressed }) => [
        styles.card,
        { borderTopColor: accentColor },
        pressed && onPress ? styles.pressed : null,
      ]}
    >
      <Text style={styles.label}>{label}</Text>
      <Text style={[styles.value, { color: accentColor }]}>{value}</Text>
      <View style={[styles.bar, { backgroundColor: accentColor }]} />
    </Pressable>
  );
}

const styles = StyleSheet.create({
  card: {
    flex: 1,
    minWidth: 160,
    backgroundColor: COLORS.surface,
    borderRadius: 12,
    padding: 18,
    borderWidth: 1,
    borderColor: COLORS.border,
    borderTopWidth: 4,
    gap: 8,
  },
  pressed: {
    opacity: 0.85,
  },
  label: {
    fontSize: 13,
    fontWeight: '600',
    color: COLORS.textMuted,
    textTransform: 'uppercase',
    letterSpacing: 0.5,
  },
  value: {
    fontSize: 30,
    fontWeight: '700',
  },
  bar: {
    height: 3,
    width: 32,
    borderRadius: 2,
    opacity: 0.35,
  },
});
