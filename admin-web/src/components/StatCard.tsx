import React from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';
import { useResponsive } from '../hooks/useResponsive';
import { COLORS } from '../utils/constants';

interface StatCardProps {
  label: string;
  value: number | string;
  accentColor: string;
  onPress?: () => void;
}

export function StatCard({ label, value, accentColor, onPress }: StatCardProps) {
  const { isMobile } = useResponsive();

  return (
    <Pressable
      onPress={onPress}
      accessibilityRole={onPress ? 'button' : 'summary'}
      accessibilityLabel={`${label}: ${value}`}
      style={({ pressed }) => [
        styles.card,
        isMobile ? styles.cardMobile : null,
        { borderTopColor: accentColor },
        pressed && onPress ? styles.pressed : null,
      ]}
    >
      <Text style={[styles.label, isMobile ? styles.labelMobile : null]}>{label}</Text>
      <Text style={[styles.value, isMobile ? styles.valueMobile : null, { color: accentColor }]}>
        {value}
      </Text>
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
  cardMobile: {
    minWidth: '45%' as unknown as number,
    padding: 14,
    gap: 6,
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
  labelMobile: {
    fontSize: 11,
  },
  value: {
    fontSize: 30,
    fontWeight: '700',
  },
  valueMobile: {
    fontSize: 24,
  },
  bar: {
    height: 3,
    width: 32,
    borderRadius: 2,
    opacity: 0.35,
  },
});
