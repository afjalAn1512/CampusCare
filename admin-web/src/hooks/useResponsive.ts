import { useWindowDimensions } from 'react-native';

export const BREAKPOINTS = {
  mobile: 640,
  tablet: 1024,
} as const;

export function useResponsive() {
  const { width, height } = useWindowDimensions();
  const isMobile = width < BREAKPOINTS.mobile;
  const isTablet = width >= BREAKPOINTS.mobile && width < BREAKPOINTS.tablet;
  const isDesktop = width >= BREAKPOINTS.tablet;
  const isCompact = width < 768;

  return {
    width,
    height,
    isMobile,
    isTablet,
    isDesktop,
    isCompact,
  };
}
