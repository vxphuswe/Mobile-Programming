/** Bảng màu "Aurora" – hai chế độ tối / sáng (Task 7). */
export interface Palette {
  dark: boolean;
  bg: string;
  surface: string;
  surfaceAlt: string;
  border: string;
  text: string;
  muted: string;
  faint: string;
  primary: string;
  primarySoft: string;
  onPrimary: string;
  danger: string;
  dangerSoft: string;
  success: string;
  display: string;
  displayText: string;
}

export const darkPalette: Palette = {
  dark: true,
  bg: '#0A0E1A',
  surface: '#131A2B',
  surfaceAlt: '#1A2338',
  border: '#24304A',
  text: '#EEF2FF',
  muted: '#93A0BF',
  faint: '#5B6785',
  primary: '#7C5CFF',
  primarySoft: 'rgba(124,92,255,0.16)',
  onPrimary: '#FFFFFF',
  danger: '#FF5C7A',
  dangerSoft: 'rgba(255,92,122,0.14)',
  success: '#34D399',
  display: '#0F1526',
  displayText: '#FFFFFF',
};

export const lightPalette: Palette = {
  dark: false,
  bg: '#F3F5FB',
  surface: '#FFFFFF',
  surfaceAlt: '#EEF1F8',
  border: '#DFE4F0',
  text: '#141A2E',
  muted: '#5E6A88',
  faint: '#9AA4BD',
  primary: '#6A4BFF',
  primarySoft: 'rgba(106,75,255,0.10)',
  onPrimary: '#FFFFFF',
  danger: '#E8435F',
  dangerSoft: 'rgba(232,67,95,0.10)',
  success: '#10B981',
  display: '#1B2140',
  displayText: '#FFFFFF',
};

export const radius = { sm: 10, md: 14, lg: 20, xl: 26 };
export const space = { xs: 4, sm: 8, md: 12, lg: 16, xl: 20 };
