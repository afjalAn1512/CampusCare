import React, { useMemo, useState } from 'react';
import {
  Modal,
  Platform,
  Pressable,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  useWindowDimensions,
  View,
} from 'react-native';
import { COLORS } from '../utils/constants';

export interface DropdownOption {
  value: string;
  label: string;
  subtitle?: string;
}

interface SearchableDropdownProps {
  label?: string;
  placeholder?: string;
  searchPlaceholder?: string;
  value: string;
  options: DropdownOption[];
  onSelect: (option: DropdownOption) => void;
  emptyText?: string;
}

export function SearchableDropdown({
  label,
  placeholder = 'Select an option...',
  searchPlaceholder = 'Search...',
  value,
  options,
  onSelect,
  emptyText = 'No options found.',
}: SearchableDropdownProps) {
  const [open, setOpen] = useState(false);
  const [query, setQuery] = useState('');
  const { width, height } = useWindowDimensions();
  const isMobile = width < 640;
  const maxCardHeight = Math.min(440, Math.max(240, Math.floor(height * 0.8)));

  const selected = useMemo(
    () => options.find((o) => o.value === value || o.label === value),
    [options, value],
  );

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return options;
    return options.filter(
      (o) =>
        o.label.toLowerCase().includes(q) ||
        (o.subtitle?.toLowerCase().includes(q) ?? false),
    );
  }, [options, query]);

  const handleClose = () => {
    setOpen(false);
    setQuery('');
  };

  return (
    <View style={styles.wrapper}>
      {label ? <Text style={styles.label}>{label}</Text> : null}

      <Pressable
        onPress={() => setOpen(true)}
        accessibilityRole="button"
        accessibilityLabel={label || placeholder}
        style={styles.trigger}
      >
        <View style={styles.triggerTextWrap}>
          <Text
            style={[styles.triggerText, !selected && !value ? styles.placeholder : null]}
            numberOfLines={1}
          >
            {selected?.label || value || placeholder}
          </Text>
          {selected?.subtitle ? (
            <Text style={styles.triggerSub} numberOfLines={1}>
              {selected.subtitle}
            </Text>
          ) : null}
        </View>
        <Text style={styles.chevron}>▼</Text>
      </Pressable>

      <Modal visible={open} transparent animationType="fade" onRequestClose={handleClose}>
        <Pressable
          style={[styles.backdrop, isMobile ? styles.backdropMobile : null]}
          onPress={handleClose}
        >
          <Pressable
            style={[styles.overlayCard, { maxHeight: maxCardHeight }]}
            onPress={() => {}}
          >
            <View style={styles.searchWrap}>
              <Text style={styles.searchIcon}>🔍</Text>
              <TextInput
                value={query}
                onChangeText={setQuery}
                placeholder={searchPlaceholder}
                placeholderTextColor="#9CA3AF"
                autoFocus
                style={styles.searchInput}
              />
              {query ? (
                <Pressable onPress={() => setQuery('')} style={styles.clearBtn}>
                  <Text style={styles.clearText}>✕</Text>
                </Pressable>
              ) : null}
            </View>

            <ScrollView style={styles.list} keyboardShouldPersistTaps="handled">
              {filtered.length === 0 ? (
                <View style={styles.emptyBox}>
                  <Text style={styles.emptyText}>{emptyText}</Text>
                </View>
              ) : (
                filtered.map((item) => {
                  const isActive = item.value === value || item.label === value;
                  return (
                    <Pressable
                      key={`${item.value}-${item.label}`}
                      onPress={() => {
                        onSelect(item);
                        handleClose();
                      }}
                      style={({ pressed }) => [
                        styles.optionRow,
                        isActive ? styles.optionRowActive : null,
                        pressed ? styles.optionRowPressed : null,
                      ]}
                    >
                      <Text style={[styles.optionTitle, isActive ? styles.optionTitleActive : null]}>
                        {item.label}
                      </Text>
                      {item.subtitle ? (
                        <Text style={styles.optionSubtitle}>{item.subtitle}</Text>
                      ) : null}
                    </Pressable>
                  );
                })
              )}
            </ScrollView>
          </Pressable>
        </Pressable>
      </Modal>
    </View>
  );
}

interface MultiSearchableDropdownProps {
  label?: string;
  placeholder?: string;
  searchPlaceholder?: string;
  values: string[];
  options: DropdownOption[];
  onChange: (values: string[]) => void;
  emptyText?: string;
}

export function MultiSearchableDropdown({
  label,
  placeholder = 'Select one or more...',
  searchPlaceholder = 'Search...',
  values,
  options,
  onChange,
  emptyText = 'No options found.',
}: MultiSearchableDropdownProps) {
  const [open, setOpen] = useState(false);
  const [query, setQuery] = useState('');
  const { width, height } = useWindowDimensions();
  const isMobile = width < 640;
  const maxCardHeight = Math.min(440, Math.max(240, Math.floor(height * 0.8)));

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return options;
    return options.filter(
      (o) =>
        o.label.toLowerCase().includes(q) ||
        (o.subtitle?.toLowerCase().includes(q) ?? false),
    );
  }, [options, query]);

  const toggleValue = (val: string) => {
    if (values.includes(val)) {
      onChange(values.filter((v) => v !== val));
    } else {
      onChange([...values, val]);
    }
  };

  const handleClose = () => {
    setOpen(false);
    setQuery('');
  };

  return (
    <View style={styles.wrapper}>
      {label ? <Text style={styles.label}>{label}</Text> : null}

      <Pressable
        onPress={() => setOpen(true)}
        accessibilityRole="button"
        accessibilityLabel={label || placeholder}
        style={styles.trigger}
      >
        <View style={styles.triggerTextWrap}>
          <Text
            style={[styles.triggerText, values.length === 0 ? styles.placeholder : null]}
            numberOfLines={1}
          >
            {values.length > 0 ? values.join(', ') : placeholder}
          </Text>
        </View>
        <Text style={styles.chevron}>▼</Text>
      </Pressable>

      {values.length > 0 ? (
        <View style={styles.selectedChipsWrap}>
          {values.map((val) => (
            <Pressable
              key={val}
              onPress={() => toggleValue(val)}
              style={styles.selectedChip}
            >
              <Text style={styles.selectedChipText}>{val} ✕</Text>
            </Pressable>
          ))}
        </View>
      ) : null}

      <Modal visible={open} transparent animationType="fade" onRequestClose={handleClose}>
        <Pressable
          style={[styles.backdrop, isMobile ? styles.backdropMobile : null]}
          onPress={handleClose}
        >
          <Pressable
            style={[styles.overlayCard, { maxHeight: maxCardHeight }]}
            onPress={() => {}}
          >
            <View style={styles.searchWrap}>
              <Text style={styles.searchIcon}>🔍</Text>
              <TextInput
                value={query}
                onChangeText={setQuery}
                placeholder={searchPlaceholder}
                placeholderTextColor="#9CA3AF"
                autoFocus
                style={styles.searchInput}
              />
              {query ? (
                <Pressable onPress={() => setQuery('')} style={styles.clearBtn}>
                  <Text style={styles.clearText}>✕</Text>
                </Pressable>
              ) : null}
            </View>

            <ScrollView style={styles.list} keyboardShouldPersistTaps="handled">
              {filtered.length === 0 ? (
                <View style={styles.emptyBox}>
                  <Text style={styles.emptyText}>{emptyText}</Text>
                </View>
              ) : (
                filtered.map((item) => {
                  const isActive = values.includes(item.value);
                  return (
                    <Pressable
                      key={`${item.value}-${item.label}`}
                      onPress={() => toggleValue(item.value)}
                      style={({ pressed }) => [
                        styles.optionRow,
                        styles.multiOptionRow,
                        isActive ? styles.optionRowActive : null,
                        pressed ? styles.optionRowPressed : null,
                      ]}
                    >
                      <Text style={[styles.checkbox, isActive ? styles.checkboxActive : null]}>
                        {isActive ? '☑' : '☐'}
                      </Text>
                      <View style={{ flex: 1 }}>
                        <Text
                          style={[styles.optionTitle, isActive ? styles.optionTitleActive : null]}
                        >
                          {item.label}
                        </Text>
                        {item.subtitle ? (
                          <Text style={styles.optionSubtitle}>{item.subtitle}</Text>
                        ) : null}
                      </View>
                    </Pressable>
                  );
                })
              )}
            </ScrollView>

            <View style={styles.modalFooter}>
              <Pressable onPress={handleClose} style={styles.doneBtn}>
                <Text style={styles.doneBtnText}>
                  Done{values.length > 0 ? ` (${values.length} selected)` : ''}
                </Text>
              </Pressable>
            </View>
          </Pressable>
        </Pressable>
      </Modal>
    </View>
  );
}

const styles = StyleSheet.create({
  wrapper: { gap: 6 },
  label: { fontSize: 13, fontWeight: '600', color: COLORS.text },
  trigger: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    borderWidth: 1,
    borderColor: COLORS.border,
    borderRadius: 8,
    paddingHorizontal: 12,
    paddingVertical: 10,
    backgroundColor: '#FFFFFF',
    gap: 8,
  },
  triggerTextWrap: { flex: 1 },
  triggerText: { fontSize: 14, color: COLORS.text, fontWeight: '500' },
  triggerSub: { fontSize: 12, color: COLORS.textMuted, marginTop: 1 },
  placeholder: { color: '#9CA3AF', fontWeight: '400' },
  chevron: { fontSize: 11, color: COLORS.textMuted },
  backdrop: {
    flex: 1,
    backgroundColor: 'rgba(15, 23, 42, 0.35)',
    alignItems: 'center',
    justifyContent: 'center',
    padding: 20,
  },
  backdropMobile: {
    padding: 12,
  },
  overlayCard: {
    width: '100%',
    maxWidth: 440,
    maxHeight: 420,
    backgroundColor: '#FFFFFF',
    borderRadius: 14,
    borderWidth: 1,
    borderColor: COLORS.border,
    overflow: 'hidden',
    shadowColor: '#000',
    shadowOpacity: 0.16,
    shadowRadius: 18,
    shadowOffset: { width: 0, height: 8 },
    elevation: 10,
  },
  searchWrap: {
    flexDirection: 'row',
    alignItems: 'center',
    margin: 12,
    borderWidth: 1,
    borderColor: COLORS.border,
    borderRadius: 10,
    paddingHorizontal: 10,
    backgroundColor: '#FFFFFF',
    gap: 8,
  },
  searchIcon: { fontSize: 14, color: '#9CA3AF' },
  searchInput: {
    flex: 1,
    paddingVertical: 9,
    fontSize: 14,
    color: COLORS.text,
    borderWidth: 0,
    ...(Platform.OS === 'web' ? ({ outlineStyle: 'none', outlineWidth: 0 } as any) : {}),
  },
  clearBtn: { padding: 4 },
  clearText: { fontSize: 13, color: COLORS.textMuted },
  list: {
    borderTopWidth: 1,
    borderTopColor: COLORS.border,
  },
  optionRow: {
    paddingHorizontal: 16,
    paddingVertical: 12,
    borderBottomWidth: 1,
    borderBottomColor: '#F1F5F9',
    gap: 2,
  },
  optionRowActive: {
    backgroundColor: COLORS.primaryLight,
  },
  optionRowPressed: {
    backgroundColor: '#F8FAFC',
  },
  optionTitle: {
    fontSize: 15,
    fontWeight: '500',
    color: COLORS.text,
  },
  optionTitleActive: {
    color: COLORS.primary,
    fontWeight: '700',
  },
  optionSubtitle: {
    fontSize: 13,
    color: '#9CA3AF',
  },
  emptyBox: {
    padding: 20,
    alignItems: 'center',
  },
  emptyText: {
    fontSize: 13,
    color: COLORS.textMuted,
  },
  selectedChipsWrap: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 6,
    marginTop: 2,
  },
  selectedChip: {
    backgroundColor: COLORS.primaryLight,
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: 999,
  },
  selectedChipText: {
    fontSize: 12,
    fontWeight: '600',
    color: COLORS.primary,
  },
  multiOptionRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
  },
  checkbox: {
    fontSize: 18,
    color: '#9CA3AF',
  },
  checkboxActive: {
    color: COLORS.primary,
  },
  modalFooter: {
    padding: 12,
    borderTopWidth: 1,
    borderTopColor: COLORS.border,
    alignItems: 'flex-end',
  },
  doneBtn: {
    backgroundColor: COLORS.primary,
    paddingHorizontal: 16,
    paddingVertical: 8,
    borderRadius: 8,
  },
  doneBtnText: {
    color: '#FFFFFF',
    fontWeight: '700',
    fontSize: 13,
  },
});
