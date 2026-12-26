import React, { useState } from 'react';
import { Pressable, ScrollView, StyleSheet, Text, useWindowDimensions, View } from 'react-native';
import { usePathname, useRouter } from 'expo-router';
import { logoutApi } from '../api/auth.api';
import { useAuthStore } from '../store/authStore';
import { COLORS } from '../utils/constants';

interface NavItem {
  label: string;
  href:
    | '/dashboard'
    | '/complaints'
    | '/categories'
    | '/rooms'
    | '/departments'
    | '/staff-list'
    | '/students'
    | '/users'
    | '/maintenance'
    | '/reports'
    | '/profile';
}

const NAV_ITEMS: NavItem[] = [
  { label: 'Dashboard', href: '/dashboard' },
  { label: 'Complaints', href: '/complaints' },
  { label: 'Categories', href: '/categories' },
  { label: 'Rooms', href: '/rooms' },
  { label: 'Departments', href: '/departments' },
  { label: 'Staff', href: '/staff-list' },
  { label: 'Students', href: '/students' },
  { label: 'Approvals', href: '/users' },
  { label: 'Maintenance', href: '/maintenance' },
  { label: 'Reports', href: '/reports' },
  { label: 'Profile', href: '/profile' },
];

export function AdminLayout({ children }: { children: React.ReactNode }) {
  const { width } = useWindowDimensions();
  const isDesktop = width >= 1024;
  const isMobile = width < 768;
  const [sidebarOpen, setSidebarOpen] = useState(isDesktop);

  const pathname = usePathname();
  const router = useRouter();
  const user = useAuthStore((s) => s.user);
  const logout = useAuthStore((s) => s.logout);

  const showSidebar = isDesktop || sidebarOpen;

  const handleNavigate = (href: NavItem['href']) => {
    router.push(href);
    if (!isDesktop) {
      setSidebarOpen(false);
    }
  };

  const handleLogout = async () => {
    try {
      await logoutApi();
    } finally {
      logout();
      router.replace('/login');
    }
  };

  return (
    <View style={styles.root}>
      {showSidebar ? (
        <View style={[styles.sidebar, isMobile ? styles.sidebarOverlay : null]}>
          <View style={styles.brand}>
            <Text style={styles.brandTitle}>CampusCare</Text>
            <Text style={styles.brandSub}>Admin Panel</Text>
          </View>

          <View style={styles.navList}>
            {NAV_ITEMS.map((item) => {
              const active =
                pathname === item.href ||
                (item.href !== '/dashboard' && pathname.startsWith(item.href));
              return (
                <Pressable
                  key={item.href}
                  onPress={() => handleNavigate(item.href)}
                  accessibilityRole="link"
                  accessibilityLabel={item.label}
                  style={[styles.navItem, active ? styles.navItemActive : null]}
                >
                  <Text style={[styles.navLabel, active ? styles.navLabelActive : null]}>
                    {item.label}
                  </Text>
                </Pressable>
              );
            })}
          </View>

          <Pressable
            onPress={handleLogout}
            accessibilityRole="button"
            accessibilityLabel="Logout"
            style={styles.logoutBtn}
          >
            <Text style={styles.logoutText}>Logout</Text>
          </Pressable>
        </View>
      ) : null}

      <View style={styles.main}>
        <View style={styles.header}>
          <View style={styles.headerLeft}>
            {!isDesktop ? (
              <Pressable
                onPress={() => setSidebarOpen((v) => !v)}
                accessibilityRole="button"
                accessibilityLabel="Toggle navigation menu"
                style={styles.menuBtn}
              >
                <Text style={styles.menuBtnText}>{sidebarOpen ? '✕' : '☰'}</Text>
              </Pressable>
            ) : null}
            <Text style={styles.headerTitle}>
              {process.env.EXPO_PUBLIC_APP_NAME || 'CampusCare Admin'}
            </Text>
          </View>

          <View style={styles.headerRight}>
            <Text style={styles.adminEmail}>{user?.email ?? 'Admin'}</Text>
          </View>
        </View>

        <ScrollView style={styles.content} contentContainerStyle={styles.contentInner}>
          {children}
        </ScrollView>
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  root: {
    flex: 1,
    flexDirection: 'row',
    backgroundColor: COLORS.background,
    minHeight: '100%' as unknown as number,
  },
  sidebar: {
    width: 240,
    backgroundColor: '#102A43',
    paddingVertical: 24,
    paddingHorizontal: 16,
    justifyContent: 'space-between',
  },
  sidebarOverlay: {
    position: 'absolute',
    top: 0,
    bottom: 0,
    left: 0,
    zIndex: 30,
  },
  brand: {
    marginBottom: 28,
    paddingHorizontal: 8,
  },
  brandTitle: {
    color: '#FFFFFF',
    fontSize: 20,
    fontWeight: '700',
  },
  brandSub: {
    color: '#9FB3C8',
    fontSize: 12,
    marginTop: 2,
  },
  navList: {
    flex: 1,
    gap: 6,
  },
  navItem: {
    paddingVertical: 11,
    paddingHorizontal: 12,
    borderRadius: 8,
  },
  navItemActive: {
    backgroundColor: COLORS.primary,
  },
  navLabel: {
    color: '#D9E2EC',
    fontSize: 15,
    fontWeight: '500',
  },
  navLabelActive: {
    color: '#FFFFFF',
    fontWeight: '700',
  },
  logoutBtn: {
    paddingVertical: 10,
    paddingHorizontal: 12,
    borderRadius: 8,
    borderWidth: 1,
    borderColor: '#334E68',
    alignItems: 'center',
  },
  logoutText: {
    color: '#FFCDD2',
    fontSize: 14,
    fontWeight: '600',
  },
  main: {
    flex: 1,
    backgroundColor: COLORS.background,
  },
  header: {
    height: 60,
    backgroundColor: COLORS.surface,
    borderBottomWidth: 1,
    borderBottomColor: COLORS.border,
    paddingHorizontal: 20,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  headerLeft: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  menuBtn: {
    paddingHorizontal: 10,
    paddingVertical: 6,
    borderRadius: 6,
    backgroundColor: COLORS.background,
  },
  menuBtnText: {
    fontSize: 16,
    color: COLORS.text,
    fontWeight: '700',
  },
  headerTitle: {
    fontSize: 16,
    fontWeight: '700',
    color: COLORS.text,
  },
  headerRight: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  adminEmail: {
    fontSize: 13,
    color: COLORS.textMuted,
    fontWeight: '500',
  },
  content: {
    flex: 1,
  },
  contentInner: {
    padding: 24,
    maxWidth: 1280,
    width: '100%',
    alignSelf: 'center',
    gap: 20,
  },
});
