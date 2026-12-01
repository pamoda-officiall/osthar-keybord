export type LayoutId = 'white_green' | 'black' | 'pink' | 'dark';
export type ThemeId = 'serif' | 'buttons' | 'medieval' | 'gummy' | 'dark_mode' | 'neon' | 'gradient';

export interface LayoutPreset {
  id: LayoutId;
  title: string;
  subtitle: string;
  bg: string;
  keyBg: string;
  specialBg: string;
  enterBg: string;
  enterText: string;
  text: string;
  subText: string;
}

export interface ThemePreset {
  id: ThemeId;
  title: string;
  description: string;
  fontClass: string;
  radiusClass: string;
  bevelClass: string;
  overrideBg?: string;
  overrideKeyBg?: string;
  overrideSpecialBg?: string;
  overrideEnterBg?: string;
  overrideText?: string;
  overrideBorder?: string;
}

export const LAYOUT_PRESETS: LayoutPreset[] = [
  {
    id: 'white_green',
    title: 'White / Green',
    subtitle: 'Crisp light grey keys with emerald Enter',
    bg: '#ECEFF1',
    keyBg: '#FFFFFF',
    specialBg: '#DCE1E6',
    enterBg: '#16A34A',
    enterText: '#FFFFFF',
    text: '#111827',
    subText: '#6B7280',
  },
  {
    id: 'black',
    title: 'Black',
    subtitle: 'True AMOLED black canvas',
    bg: '#000000',
    keyBg: '#18181B',
    specialBg: '#27272A',
    enterBg: '#10B981',
    enterText: '#FFFFFF',
    text: '#F9FAFB',
    subText: '#A1A1AA',
  },
  {
    id: 'pink',
    title: 'Pink',
    subtitle: 'Soft rose-quartz surface',
    bg: '#FDF2F8',
    keyBg: '#FFFFFF',
    specialBg: '#FCE7F3',
    enterBg: '#DB2777',
    enterText: '#FFFFFF',
    text: '#831843',
    subText: '#BE185D',
  },
  {
    id: 'dark',
    title: 'Dark',
    subtitle: 'Slate graphite high-contrast',
    bg: '#111827',
    keyBg: '#1F2937',
    specialBg: '#374151',
    enterBg: '#22C55E',
    enterText: '#FFFFFF',
    text: '#F3F4F6',
    subText: '#9CA3AF',
  },
];

export const THEME_PRESETS: ThemePreset[] = [
  {
    id: 'buttons',
    title: 'BUTTONS',
    description: 'Tactile 3D keycap bevel with crisp shadows',
    fontClass: 'font-sans',
    radiusClass: 'rounded-lg',
    bevelClass: 'shadow-[0_2px_0_rgba(0,0,0,0.16)]',
  },
  {
    id: 'serif',
    title: 'Serif',
    description: 'Classic editorial serif key legends',
    fontClass: 'font-serif',
    radiusClass: 'rounded-lg',
    bevelClass: 'shadow-[0_1px_0_rgba(0,0,0,0.14)]',
  },
  {
    id: 'medieval',
    title: 'Medieval',
    description: 'Aged bronze, parchment gold, and chiseled serif',
    fontClass: 'font-medieval',
    radiusClass: 'rounded-md',
    bevelClass: 'shadow-[0_2px_0_rgba(0,0,0,0.45)]',
    overrideBg: '#2B2118',
    overrideKeyBg: '#3E2F23',
    overrideSpecialBg: '#231A13',
    overrideEnterBg: '#B45309',
    overrideText: '#FDE68A',
    overrideBorder: '1px solid #78350F',
  },
  {
    id: 'gummy',
    title: 'GUMMY',
    description: 'Soft pillow-rounded keys with airy contrast',
    fontClass: 'font-display font-bold',
    radiusClass: 'rounded-2xl',
    bevelClass: 'shadow-[0_3px_0_rgba(14,165,233,0.18)]',
    overrideBg: '#E0F2FE',
    overrideKeyBg: '#FFFFFF',
    overrideSpecialBg: '#BAE6FD',
    overrideEnterBg: '#10B981',
    overrideText: '#0F172A',
  },
  {
    id: 'dark_mode',
    title: 'Dark Mode',
    description: 'Deep slate night surfaces',
    fontClass: 'font-sans',
    radiusClass: 'rounded-lg',
    bevelClass: 'shadow-[0_1px_0_rgba(0,0,0,0.4)]',
    overrideBg: '#0F172A',
    overrideKeyBg: '#1E293B',
    overrideSpecialBg: '#020617',
    overrideEnterBg: '#16A34A',
    overrideText: '#F8FAFC',
    overrideBorder: '1px solid #334155',
  },
  {
    id: 'neon',
    title: 'Neon',
    description: 'Emerald wireframe glow on obsidian',
    fontClass: 'font-code',
    radiusClass: 'rounded-lg',
    bevelClass: 'shadow-[0_0_8px_rgba(16,185,129,0.25)]',
    overrideBg: '#09090B',
    overrideKeyBg: '#18181B',
    overrideSpecialBg: '#111827',
    overrideEnterBg: '#00E676',
    overrideText: '#34D399',
    overrideBorder: '1px solid #10B981',
  },
  {
    id: 'gradient',
    title: 'Gradient',
    description: 'Translucent glass keys over deep emerald gradient',
    fontClass: 'font-sans',
    radiusClass: 'rounded-xl',
    bevelClass: 'backdrop-blur-sm',
    overrideBg: 'linear-gradient(135deg, #064E3B 0%, #0F172A 100%)',
    overrideKeyBg: 'rgba(255,255,255,0.16)',
    overrideSpecialBg: 'rgba(0,0,0,0.22)',
    overrideEnterBg: '#10B981',
    overrideText: '#FFFFFF',
    overrideBorder: '1px solid rgba(255,255,255,0.22)',
  },
];

export interface OstharSettingsState {
  vibration: boolean;
  sound: boolean;
  autoCapitalize: boolean;
  suggestion: boolean;
  showNumbersRow: boolean;
  showEmojiButton: boolean;
  reduceAnimation: boolean;
  highPerformanceMode: boolean;
  clipboardEnabled: boolean;
}

export const DEFAULT_SETTINGS: OstharSettingsState = {
  vibration: true,
  sound: true,
  autoCapitalize: true,
  suggestion: true,
  showNumbersRow: true,
  showEmojiButton: true,
  reduceAnimation: false,
  highPerformanceMode: true,
  clipboardEnabled: true,
};

export interface WebSticker {
  id: string;
  pack: string;
  title: string;
  caption: string;
  emoji: string;
  bg: string;
  customImageUrl?: string;
}

export const BUILT_IN_STICKERS: WebSticker[] = [
  { id: 's1', pack: 'Sri Lanka Vibes', title: 'Ayubowan', caption: 'ආයුබෝවන්!', emoji: '🙏', bg: '#16A34A' },
  { id: 's2', pack: 'Sri Lanka Vibes', title: 'Kohomada', caption: 'කොහොමද?', emoji: '😊', bg: '#0284C7' },
  { id: 's3', pack: 'Sri Lanka Vibes', title: 'Patta', caption: 'පට්ටයි!', emoji: '🔥', bg: '#EA580C' },
  { id: 's4', pack: 'Sri Lanka Vibes', title: 'Hari Hari', caption: 'හරි හරි', emoji: '👍', bg: '#0D9488' },
  { id: 's5', pack: 'Sri Lanka Vibes', title: 'Suba Udasanak', caption: 'සුබ උදෑසනක්', emoji: '☀️', bg: '#D97706' },
  { id: 's6', pack: 'Sri Lanka Vibes', title: 'Budu Saranai', caption: 'බුදු සරණයි', emoji: '🪷', bg: '#7C3AED' },
  { id: 's7', pack: 'Daily Chat', title: 'Ado', caption: 'අඩෝ...', emoji: '😂', bg: '#E11D48' },
  { id: 's8', pack: 'Daily Chat', title: 'Ennako', caption: 'එන්නකෝ', emoji: '👋', bg: '#2563EB' },
  { id: 's9', pack: 'Love & Care', title: 'Adarei', caption: 'ආදරෙයි ❤️', emoji: '🥰', bg: '#DB2777' },
  { id: 's10', pack: 'Love & Care', title: 'Raththaran', caption: 'රත්තරන්', emoji: '💛', bg: '#CA8A04' },
  { id: 's11', pack: 'Daily Chat', title: 'Bohoma Sthuthi', caption: 'බොහොම ස්තුතියි', emoji: '🌟', bg: '#059669' },
  { id: 's12', pack: 'Sri Lanka Vibes', title: 'Suba Rathriyak', caption: 'සුබ රාත්‍රියක්', emoji: '🌙', bg: '#4F46E5' },
];
