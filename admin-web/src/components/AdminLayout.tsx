import React, { useEffect, useState } from 'react';
import { Pressable, ScrollView, StyleSheet, Text, View } from 'react-native';
import { usePathname, useRouter } from 'expo-router';
import { logoutApi } from '../api/auth.api';
import { useResponsive } from '../hooks/useResponsive';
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
  const { isDesktop, isMobile } = useResponsive();
  const [sidebarOpen, setSidebarOpen] = useState(false);

  const pathname = usePathname();
  const router = useRouter();
  const user = useAuthStore((s) => s.user);
  const logout = useAuthStore((s) => s.logout);

  useEffect(() => {
    if (isDesktop) {
      setSidebarOpen(false);
    }
  }, [isDesktop]);

  useEffect(() => {
    if (!isDesktop) {
      setSidebarOpen(false);
    }
  }, [pathname, isDesktop]);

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
      {!isDesktop && sidebarOpen ? (
        <Pressable
          onPress={() => setSidebarOpen(false)}
          accessibilityRole="button"
          accessibilityLabel="Close navigation menu"
          style={styles.backdrop}
        />
      ) : null}

      {showSidebar ? (
        <View
          style={[
            styles.sidebar,
            !isDesktop ? styles.sidebarOverlay : null,
            isMobile ? styles.sidebarMobile : null,
          ]}
        >
          <View style={styles.brandRow}>
            <View style={styles.brand}>
              <Text style={styles.brandTitle}>CampusCare</Text>
              <Text style={styles.brandSub}>Admin Panel</Text>
            </View>
            {!isDesktop ? (
              <Pressable
                onPress={() => setSidebarOpen(false)}
                accessibilityRole="button"
                accessibilityLabel="Close sidebar"
                style={styles.closeBtn}
              >
                <Text style={styles.closeBtnText}>✕</Text>
              </Pressable>
            ) : null}
          </View>

          <ScrollView
            style={styles.navScroll}
            contentContainerStyle={styles.navList}
            showsVerticalScrollIndicator={false}
          >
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
          </ScrollView>

          <View style={styles.sidebarFooter}>
            {isMobile && user?.email ? (
              <Text style={styles.sidebarEmail} numberOfLines={1}>
                {user.email}
              </Text>
            ) : null}
            <Pressable
              onPress={handleLogout}
              accessibilityRole="button"
              accessibilityLabel="Logout"
              style={styles.logoutBtn}
            >
              <Text style={styles.logoutText}>Logout</Text>
            </Pressable>
          </View>
        </View>
      ) : null}

      <View style={styles.main}>
        <View style={[styles.header, isMobile ? styles.headerMobile : null]}>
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
            <Text style={styles.headerTitle} numberOfLines={1}>
              {process.env.EXPO_PUBLIC_APP_NAME || 'CampusCare Admin'}
            </Text>
          </View>

          {!isMobile ? (
            <View style={styles.headerRight}>
              <Text style={styles.adminEmail} numberOfLines={1}>
                {user?.email ?? 'Admin'}
              </Text>
            </View>
          ) : null}
        </View>

        <ScrollView
          style={styles.content}
          contentContainerStyle={[
            styles.contentInner,
            isMobile ? styles.contentInnerMobile : null,
          ]}
        >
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
  backdrop: {
    position: 'absolute',
    top: 0,
    left: 0,
    right: 0,
    bottom: 0,
    backgroundColor: 'rgba(15, 23, 42, 0.45)',
    zIndex: 25,
  },
  sidebar: {
    width: 248,
    backgroundColor: '#102A43',
    paddingVertical: 20,
    paddingHorizontal: 16,
    justifyContent: 'space-between',
  },
  sidebarOverlay: {
    position: 'absolute',
    top: 0,
    bottom: 0,
    left: 0,
    zIndex: 30,
    shadowColor: '#000',
    shadowOpacity: 0.25,
    shadowRadius: 16,
    shadowOffset: { width: 4, height: 0 },
    elevation: 12,
  },
  sidebarMobile: {
    width: 260,
    maxWidth: '82%' as unknown as number,
  },
  brandRow: {
    flexDirection: 'row',
    alignItems: 'flex-start',
    justifyContent: 'space-between',
    marginBottom: 20,
    paddingHorizontal: 8,
    gap: 8,
  },
  brand: {
    flex: 1,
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
  closeBtn: {
    paddingHorizontal: 9,
    paddingVertical: 5,
    borderRadius: 6,
    backgroundColor: '#243B53',
  },
  closeBtnText: {
    color: '#FFFFFF',
    fontSize: 14,
    fontWeight: '700',
  },
  navScroll: {
    flex: 1,
  },
  navList: {
    gap: 6,
    paddingBottom: 16,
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
  sidebarFooter: {
    paddingTop: 12,
    borderTopWidth: 1,
    borderTopColor: '#243B53',
    gap: 8,
  },
  sidebarEmail: {
    color: '#9FB3C8',
    fontSize: 12,
    paddingHorizontal: 4,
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
    minWidth: 0,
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
    gap: 12,
  },
  headerMobile: {
    height: 54,
    paddingHorizontal: 14,
  },
  headerLeft: {
    flex: 1,
    minWidth: 0,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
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
    flexShrink: 1,
    fontSize: 16,
    fontWeight: '700',
    color: COLORS.text,
  },
  headerRight: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
    maxWidth: '45%' as unknown as number,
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
  contentInnerMobile: {
    padding: 14,
    gap: 14,
  },
});
