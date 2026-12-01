import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  ArrowLeft,
  Check,
  Clipboard,
  Delete,
  Heart,
  ImagePlus,
  Keyboard,
  Mic,
  Search,
  Send,
  Settings,
  Share2,
  Smile,
  Sticker,
  Trash2,
  Volume2,
} from 'lucide-react';
import {
  getKeyboardRows,
  getSinhalaSuggestions,
  KeyDef,
  transliterateSinglishWord,
  TypingMode,
} from '../engine/singlish';
import {
  ALL_EMOJIS,
  EMOJI_CATEGORIES,
  EmojiCategoryId,
  EmojiWebItem,
  getSkinToneVariants,
} from '../data/emojis';
import {
  BUILT_IN_STICKERS,
  LAYOUT_PRESETS,
  LayoutId,
  OstharSettingsState,
  THEME_PRESETS,
  ThemeId,
  WebSticker,
} from '../data/themesAndSettings';

interface OstharPhoneSimulatorProps {
  layoutId: LayoutId;
  themeId: ThemeId;
  settings: OstharSettingsState;
  onChangeLayout: (id: LayoutId) => void;
  onChangeTheme: (id: ThemeId) => void;
  onChangeSetting: <K extends keyof OstharSettingsState>(key: K, val: OstharSettingsState[K]) => void;
  externalPanelRequest?: 'keyboard' | 'emoji' | 'sticker' | 'clipboard' | null;
  onClearExternalRequest?: () => void;
}

type CompanionTab = 'chat' | 'home' | 'onboarding' | 'layouts' | 'themes' | 'settings' | 'stickers';
type ImePanel = 'keys' | 'emoji' | 'sticker' | 'clipboard';

export const OstharPhoneSimulator: React.FC<OstharPhoneSimulatorProps> = ({
  layoutId,
  themeId,
  settings,
  onChangeLayout,
  onChangeTheme,
  onChangeSetting,
  externalPanelRequest,
  onClearExternalRequest,
}) => {
  const [companionTab, setCompanionTab] = useState<CompanionTab>('chat');
  const [onboardingStep, setOnboardingStep] = useState<1 | 2 | 3 | 4>(1);
  const [layoutTab, setLayoutTab] = useState<'keyboard' | 'emoji'>('keyboard');

  const [typingMode, setTypingMode] = useState<TypingMode>('SINGLISH');
  const [shifted, setShifted] = useState(false);
  const [symbols, setSymbols] = useState(false);
  const [imePanel, setImePanel] = useState<ImePanel>('keys');
  const [keyboardOpen, setKeyboardOpen] = useState(true);

  // Composer state
  const [messages, setMessages] = useState<Array<{ id: string; text: string; sticker?: WebSticker }>>([
    { id: 'm1', text: 'ආයුබෝවන්! Osthar Keyboard try කරලා බලන්න.' },
  ]);
  const [committedText, setCommittedText] = useState('');
  const [composingRaw, setComposingRaw] = useState('');

  // Long-press & key press feedback
  const [pressedKeyId, setPressedKeyId] = useState<string | null>(null);
  const [variantPopup, setVariantPopup] = useState<{ key: KeyDef; variants: string[] } | null>(null);
  const longPressTimerRef = useRef<number | null>(null);
  const repeatDeleteRef = useRef<number | null>(null);

  // Glide / Swipe state
  const keyboardAreaRef = useRef<HTMLDivElement | null>(null);
  const [isGliding, setIsGliding] = useState(false);
  const [glidePoints, setGlidePoints] = useState<Array<{ x: number; y: number }>>([]);
  const glideCharsRef = useRef<string[]>([]);

  // Emoji panel state
  const [emojiCategory, setEmojiCategory] = useState<EmojiCategoryId>('SMILEYS_PEOPLE');
  const [emojiSearch, setEmojiSearch] = useState('');
  const [recentEmojis, setRecentEmojis] = useState<string[]>(['❤️', '😂', '🙏', '🔥', '🇱🇰', '🥰', '👍']);
  const [emojiPopup, setEmojiPopup] = useState<{ emoji: string; variants: string[] } | null>(null);
  const emojiLongPressRef = useRef<number | null>(null);

  // Stickers, Clipboard, Favourites
  const [customStickers, setCustomStickers] = useState<WebSticker[]>([]);
  const [clipboardItems, setClipboardItems] = useState<string[]>([
    'ආයුබෝවන්! කොහොමද?',
    'Osthar Keyboard — Super Fast Sinhala',
    'mage nama Osthar',
  ]);
  const [favourites, setFavourites] = useState<string[]>(['බුදු සරණයි', 'ස්තුතියි 🙏', 'සුබ දවසක්']);
  const [toastMsg, setToastMsg] = useState<string | null>(null);

  // AudioContext for subtle mechanical click
  const audioCtxRef = useRef<AudioContext | null>(null);

  useEffect(() => {
    if (!externalPanelRequest) return;
    setCompanionTab('chat');
    setKeyboardOpen(true);
    if (externalPanelRequest === 'keyboard') setImePanel('keys');
    if (externalPanelRequest === 'emoji') setImePanel('emoji');
    if (externalPanelRequest === 'sticker') setImePanel('sticker');
    if (externalPanelRequest === 'clipboard') setImePanel('clipboard');
    onClearExternalRequest?.();
  }, [externalPanelRequest, onClearExternalRequest]);

  const showToast = (msg: string) => {
    setToastMsg(msg);
    window.setTimeout(() => setToastMsg((prev) => (prev === msg ? null : prev)), 2200);
  };

  const playClickSound = () => {
    if (!settings.sound) return;
    try {
      const AudioCtx = window.AudioContext || (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
      if (!audioCtxRef.current) {
        audioCtxRef.current = new AudioCtx();
      }
      const ctx = audioCtxRef.current;
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = 'triangle';
      osc.frequency.setValueAtTime(680, ctx.currentTime);
      osc.frequency.exponentialRampToValueAtTime(180, ctx.currentTime + 0.025);
      gain.gain.setValueAtTime(0.05, ctx.currentTime);
      gain.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + 0.025);
      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start();
      osc.stop(ctx.currentTime + 0.03);
    } catch {
      // Ignore audio errors if blocked
    }
  };

  const activeLayout = useMemo(
    () => LAYOUT_PRESETS.find((l) => l.id === layoutId) ?? LAYOUT_PRESETS[0],
    [layoutId]
  );

  const activeTheme = useMemo(
    () => THEME_PRESETS.find((t) => t.id === themeId) ?? THEME_PRESETS[0],
    [themeId]
  );

  const keySurfaceStyle = useMemo(() => {
    const bg = activeTheme.overrideBg ?? activeLayout.bg;
    const keyBg = activeTheme.overrideKeyBg ?? activeLayout.keyBg;
    const specialBg = activeTheme.overrideSpecialBg ?? activeLayout.specialBg;
    const enterBg = activeTheme.overrideEnterBg ?? activeLayout.enterBg;
    const text = activeTheme.overrideText ?? activeLayout.text;
    const subText = activeLayout.subText;
    const border = activeTheme.overrideBorder ?? '1px solid rgba(0,0,0,0.06)';
    return { bg, keyBg, specialBg, enterBg, text, subText, border };
  }, [activeLayout, activeTheme]);

  const rows = useMemo(
    () => getKeyboardRows(typingMode, shifted, symbols, settings.showNumbersRow),
    [typingMode, shifted, symbols, settings.showNumbersRow]
  );

  const composingSinhala = useMemo(() => {
    if (typingMode !== 'SINGLISH' || !composingRaw) return '';
    return transliterateSinglishWord(composingRaw);
  }, [typingMode, composingRaw]);

  const suggestions = useMemo(() => {
    if (!settings.suggestion) return [];
    return getSinhalaSuggestions(composingRaw);
  }, [composingRaw, settings.suggestion]);

  const displayDraft = committedText + (typingMode === 'SINGLISH' ? composingSinhala : composingRaw);

  const commitComposing = (extra = '') => {
    const chunk = typingMode === 'SINGLISH' ? composingSinhala : composingRaw;
    setCommittedText((prev) => prev + chunk + extra);
    setComposingRaw('');
  };

  const handleBackspace = () => {
    playClickSound();
    if (composingRaw.length > 0) {
      setComposingRaw((prev) => prev.slice(0, -1));
      return;
    }
    setCommittedText((prev) => {
      const chars = Array.from(prev);
      chars.pop();
      return chars.join('');
    });
  };

  const handleKeyAction = (key: KeyDef) => {
    playClickSound();
    if (key.type === 'shift') {
      setShifted((s) => !s);
      return;
    }
    if (key.type === 'symbols') {
      commitComposing();
      setSymbols((s) => !s);
      return;
    }
    if (key.type === 'lang') {
      commitComposing();
      setTypingMode((m) => (m === 'SINGLISH' ? 'WIJESEKARA' : m === 'WIJESEKARA' ? 'ENGLISH' : 'SINGLISH'));
      return;
    }
    if (key.type === 'backspace') {
      handleBackspace();
      return;
    }
    if (key.type === 'space') {
      commitComposing(' ');
      return;
    }
    if (key.type === 'enter') {
      const finalMsg = (committedText + (typingMode === 'SINGLISH' ? composingSinhala : composingRaw)).trim();
      if (finalMsg) {
        setMessages((prev) => [...prev, { id: String(Date.now()), text: finalMsg }]);
        if (settings.clipboardEnabled) {
          setClipboardItems((prev) => [finalMsg, ...prev.filter((x) => x !== finalMsg)].slice(0, 20));
        }
      }
      setCommittedText('');
      setComposingRaw('');
      return;
    }

    const ch = key.label;
    if (typingMode === 'SINGLISH' && !symbols && /^[a-zA-Z]$/.test(ch)) {
      setComposingRaw((prev) => prev + ch);
    } else {
      commitComposing(ch);
      if (shifted && settings.autoCapitalize) {
        setShifted(false);
      }
    }
  };

  const handlePointerDownKey = (key: KeyDef, e: React.PointerEvent) => {
    setPressedKeyId(key.id);
    setVariantPopup(null);

    if (key.type === 'backspace') {
      longPressTimerRef.current = window.setTimeout(() => {
        repeatDeleteRef.current = window.setInterval(() => {
          handleBackspace();
        }, 55);
      }, 320);
    } else if (key.longPress && key.longPress.length > 0) {
      longPressTimerRef.current = window.setTimeout(() => {
        setVariantPopup({ key, variants: key.longPress! });
      }, 380);
    }

    if (key.type === 'char' && keyboardAreaRef.current) {
      const rect = keyboardAreaRef.current.getBoundingClientRect();
      setGlidePoints([{ x: e.clientX - rect.left, y: e.clientY - rect.top }]);
      glideCharsRef.current = [key.label.toLowerCase()];
    }
  };

  const handlePointerMoveArea = (e: React.PointerEvent) => {
    if (glidePoints.length === 0 || !keyboardAreaRef.current) return;
    const rect = keyboardAreaRef.current.getBoundingClientRect();
    const x = e.clientX - rect.left;
    const y = e.clientY - rect.top;
    const first = glidePoints[0];
    const dist = Math.hypot(x - first.x, y - first.y);

    if (dist > 18) {
      if (!isGliding) {
        setIsGliding(true);
        if (longPressTimerRef.current) clearTimeout(longPressTimerRef.current);
      }
      setGlidePoints((prev) => [...prev.slice(-45), { x, y }]);
      const el = document.elementFromPoint(e.clientX, e.clientY);
      const keyChar = el?.getAttribute('data-glide-char');
      if (keyChar && glideCharsRef.current[glideCharsRef.current.length - 1] !== keyChar) {
        glideCharsRef.current.push(keyChar);
      }
    }
  };

  const handlePointerUpGlobal = (clickedKey?: KeyDef) => {
    if (longPressTimerRef.current) {
      clearTimeout(longPressTimerRef.current);
      longPressTimerRef.current = null;
    }
    if (repeatDeleteRef.current) {
      clearInterval(repeatDeleteRef.current);
      repeatDeleteRef.current = null;
    }

    if (isGliding) {
      const raw = glideCharsRef.current.join('');
      if (raw.length >= 2) {
        const word = typingMode === 'SINGLISH' ? transliterateSinglishWord(raw) : raw;
        commitComposing(word + ' ');
      }
      setIsGliding(false);
      setGlidePoints([]);
      glideCharsRef.current = [];
      setPressedKeyId(null);
      return;
    }

    setGlidePoints([]);
    glideCharsRef.current = [];

    if (variantPopup) {
      setPressedKeyId(null);
      return;
    }

    if (clickedKey) {
      handleKeyAction(clickedKey);
    }
    setPressedKeyId(null);
  };

  const insertEmoji = (emoji: string) => {
    playClickSound();
    commitComposing(emoji);
    setRecentEmojis((prev) => [emoji, ...prev.filter((e) => e !== emoji)].slice(0, 35));
  };

  const filteredEmojis: EmojiWebItem[] = useMemo(() => {
    const q = emojiSearch.trim().toLowerCase();
    if (q) {
      return ALL_EMOJIS.filter((item) => item.keywords.includes(q)).slice(0, 140);
    }
    if (emojiCategory === 'RECENT') {
      return recentEmojis.map((e) => ({
        emoji: e,
        category: 'RECENT',
        keywords: e,
        supportsSkinTone: false,
      }));
    }
    return ALL_EMOJIS.filter((item) => item.category === emojiCategory);
  }, [emojiCategory, emojiSearch, recentEmojis]);

  const handleUploadCustomSticker = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const url = URL.createObjectURL(file);
    const created: WebSticker = {
      id: `custom_${Date.now()}`,
      pack: 'My Stickers',
      title: file.name.replace(/\.[^.]+$/, '').slice(0, 14),
      caption: 'My Sticker',
      emoji: '✨',
      bg: '#16A34A',
      customImageUrl: url,
    };
    setCustomStickers((prev) => [created, ...prev]);
    showToast('Sticker created from gallery');
  };

  const simulateSinglishPhrase = (phrase: string) => {
    setCompanionTab('chat');
    setKeyboardOpen(true);
    setImePanel('keys');
    setTypingMode('SINGLISH');
    setSymbols(false);
    const words = phrase.split(' ');
    const converted = words.map((w) => transliterateSinglishWord(w)).join(' ') + ' ';
    setCommittedText((prev) => prev + converted);
    setComposingRaw('');
  };

  return (
    <div className="flex flex-col items-center">
      {/* Quick Simulator Controls above phone */}
      <div className="mb-3 flex flex-wrap items-center justify-center gap-2">
        <button
          type="button"
          onClick={() => simulateSinglishPhrase('amma kohomada')}
          className="rounded-lg border border-stone-200 bg-white px-3 py-1.5 text-xs font-medium text-stone-700 hover:border-emerald-600 hover:text-emerald-700 transition-colors cursor-pointer whitespace-nowrap shrink-0"
        >
          Try: &ldquo;amma kohomada&rdquo;
        </button>
        <button
          type="button"
          onClick={() => simulateSinglishPhrase('mage nama Osthar')}
          className="rounded-lg border border-stone-200 bg-white px-3 py-1.5 text-xs font-medium text-stone-700 hover:border-emerald-600 hover:text-emerald-700 transition-colors cursor-pointer whitespace-nowrap shrink-0"
        >
          Try: &ldquo;mage nama&rdquo;
        </button>
        <button
          type="button"
          onClick={() => {
            setCompanionTab((t) => (t === 'chat' ? 'home' : 'chat'));
          }}
          className="rounded-lg bg-stone-900 px-3 py-1.5 text-xs font-medium text-white hover:bg-stone-800 transition-colors cursor-pointer whitespace-nowrap shrink-0"
        >
          {companionTab === 'chat' ? 'Open App Screens' : 'Back to Live Typing'}
        </button>
      </div>

      {/* Android Smartphone Hardware Frame */}
      <div className="relative w-full max-w-[390px] overflow-hidden rounded-[36px] border-[8px] border-stone-900 bg-stone-50 shadow-xl">
        {/* Android Status Bar */}
        <div className="flex items-center justify-between bg-white px-5 py-2 text-[11px] font-medium text-stone-600 border-b border-stone-100">
          <span className="tabular-nums">21:05</span>
          <div className="h-3.5 w-20 rounded-full bg-stone-900" />
          <span className="tabular-nums">5G · 98%</span>
        </div>

        {/* Toast overlay */}
        {toastMsg && (
          <div className="absolute left-1/2 top-12 z-50 -translate-x-1/2 rounded-lg bg-stone-900 px-3 py-1.5 text-xs font-medium text-white shadow-lg whitespace-nowrap">
            {toastMsg}
          </div>
        )}

        {/* Phone Body Viewport */}
        <div className="flex h-[610px] flex-col justify-between bg-stone-50">
          {companionTab === 'chat' ? (
            <>
              {/* Chat App Header & Messages */}
              <div className="flex-1 overflow-y-auto px-3.5 py-3">
                <div className="mb-3 flex items-center justify-between border-b border-stone-200 pb-2">
                  <div>
                    <div className="text-sm font-semibold text-stone-900">Osthar Live Test</div>
                    <div className="text-[11px] text-stone-500">
                      Mode: {typingMode === 'SINGLISH' ? 'Singlish Phonetic' : typingMode === 'WIJESEKARA' ? 'Sinhala Wijesekara' : 'English QWERTY'}
                    </div>
                  </div>
                  <button
                    type="button"
                    onClick={() => setKeyboardOpen((o) => !o)}
                    className="rounded-md border border-stone-200 bg-white px-2.5 py-1 text-[11px] font-medium text-stone-700 hover:bg-stone-100 cursor-pointer"
                  >
                    {keyboardOpen ? 'Hide KB' : 'Show KB'}
                  </button>
                </div>

                <div className="space-y-2.5">
                  {messages.map((m) => (
                    <div key={m.id} className="flex justify-end">
                      {m.sticker ? (
                        <div
                          className="flex h-24 w-24 flex-col items-center justify-center rounded-2xl text-white shadow-sm"
                          style={{ background: m.sticker.bg }}
                        >
                          {m.sticker.customImageUrl ? (
                            <img src={m.sticker.customImageUrl} alt={m.sticker.title} className="h-20 w-20 rounded-xl object-cover" />
                          ) : (
                            <>
                              <span className="text-3xl">{m.sticker.emoji}</span>
                              <span className="mt-1 font-sinhala text-[11px] font-semibold">{m.sticker.caption}</span>
                            </>
                          )}
                        </div>
                      ) : (
                        <div className="max-w-[85%] rounded-2xl rounded-br-sm bg-emerald-600 px-3.5 py-2 text-sm text-white font-sinhala">
                          {m.text}
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              </div>

              {/* Message Input Bar */}
              <div className="flex items-center gap-2 border-t border-stone-200 bg-white px-3 py-2">
                <div
                  onClick={() => setKeyboardOpen(true)}
                  className="flex min-h-[38px] flex-1 items-center rounded-xl border border-stone-200 bg-stone-50 px-3 py-1.5 text-sm text-stone-900 font-sinhala cursor-text"
                >
                  {displayDraft ? (
                    <span className="break-all">
                      {committedText}
                      <span className="underline decoration-emerald-600 decoration-2 underline-offset-2">
                        {typingMode === 'SINGLISH' ? composingSinhala : composingRaw}
                      </span>
                      <span className="ml-0.5 inline-block h-4 w-0.5 animate-pulse bg-emerald-600 align-middle" />
                    </span>
                  ) : (
                    <span className="text-stone-400">Type Singlish (e.g. kohomada)...</span>
                  )}
                </div>
                <button
                  type="button"
                  aria-label="Send message"
                  onClick={() => handleKeyAction({ id: 'enter', label: '➔', type: 'enter' })}
                  className="flex h-9 w-9 items-center justify-center rounded-xl bg-emerald-600 text-white hover:bg-emerald-700 cursor-pointer shrink-0"
                >
                  <Send className="h-4 w-4" />
                </button>
              </div>

              {/* Osthar IME Container */}
              {keyboardOpen && (
                <div
                  className="relative select-none transition-all"
                  style={{
                    background: keySurfaceStyle.bg,
                    transitionDuration: settings.reduceAnimation ? '0ms' : '300ms',
                  }}
                >
                  {/* Top Bar: [Emoji] [Sticker] [Clipboard] [Mic] [Settings] [Keyboard] */}
                  <div
                    className="flex h-10 items-center justify-between px-2 border-b border-black/5"
                    style={{ color: keySurfaceStyle.text }}
                  >
                    {settings.showEmojiButton && (
                      <button
                        type="button"
                        aria-label="Emoji panel"
                        onClick={() => setImePanel((p) => (p === 'emoji' ? 'keys' : 'emoji'))}
                        className={`flex h-8 w-10 items-center justify-center rounded-lg cursor-pointer transition-colors ${
                          imePanel === 'emoji' ? 'bg-emerald-600 text-white' : 'hover:bg-black/5'
                        }`}
                      >
                        <Smile className="h-4 w-4" />
                      </button>
                    )}
                    <button
                      type="button"
                      aria-label="Sticker panel"
                      onClick={() => setImePanel((p) => (p === 'sticker' ? 'keys' : 'sticker'))}
                      className={`flex h-8 w-10 items-center justify-center rounded-lg cursor-pointer transition-colors ${
                        imePanel === 'sticker' ? 'bg-emerald-600 text-white' : 'hover:bg-black/5'
                      }`}
                    >
                      <Sticker className="h-4 w-4" />
                    </button>
                    <button
                      type="button"
                      aria-label="Clipboard panel"
                      onClick={() => setImePanel((p) => (p === 'clipboard' ? 'keys' : 'clipboard'))}
                      className={`flex h-8 w-10 items-center justify-center rounded-lg cursor-pointer transition-colors ${
                        imePanel === 'clipboard' ? 'bg-emerald-600 text-white' : 'hover:bg-black/5'
                      }`}
                    >
                      <Clipboard className="h-4 w-4" />
                    </button>
                    <button
                      type="button"
                      aria-label="Voice input"
                      onClick={() => {
                        commitComposing('ආයුබෝවන් කොහොමද ');
                        showToast('Voice dictated: ආයුබෝවන් කොහොමද');
                      }}
                      className="flex h-8 w-10 items-center justify-center rounded-lg hover:bg-black/5 cursor-pointer"
                    >
                      <Mic className="h-4 w-4" />
                    </button>
                    <button
                      type="button"
                      aria-label="Settings"
                      onClick={() => setCompanionTab('settings')}
                      className="flex h-8 w-10 items-center justify-center rounded-lg hover:bg-black/5 cursor-pointer"
                    >
                      <Settings className="h-4 w-4" />
                    </button>
                    <button
                      type="button"
                      aria-label="Switch keyboard language"
                      onClick={() => {
                        setImePanel('keys');
                        handleKeyAction({ id: 'lang', label: 'lang', type: 'lang' });
                      }}
                      className="flex h-8 w-10 items-center justify-center rounded-lg hover:bg-black/5 cursor-pointer"
                    >
                      <Keyboard className="h-4 w-4" />
                    </button>
                  </div>

                  {/* Suggestion Bar */}
                  {imePanel === 'keys' && settings.suggestion && (
                    <div className="grid h-8 grid-cols-3 border-b border-black/5">
                      {suggestions.map((word, idx) => (
                        <button
                          key={`${word}-${idx}`}
                          type="button"
                          onClick={() => {
                            playClickSound();
                            setCommittedText((prev) => prev + word + ' ');
                            setComposingRaw('');
                          }}
                          className={`truncate px-2 text-xs font-sinhala cursor-pointer hover:bg-black/5 ${
                            idx === 0 ? 'font-bold' : 'font-normal'
                          }`}
                          style={{ color: keySurfaceStyle.text }}
                        >
                          {word}
                        </button>
                      ))}
                    </div>
                  )}

                  {/* PANEL: KEYS */}
                  {imePanel === 'keys' && (
                    <div
                      ref={keyboardAreaRef}
                      onPointerMove={handlePointerMoveArea}
                      onPointerUp={() => handlePointerUpGlobal()}
                      onPointerLeave={() => {
                        if (isGliding) handlePointerUpGlobal();
                      }}
                      className="relative px-1 py-1.5"
                      style={{ height: settings.showNumbersRow ? 236 : 196 }}
                    >
                      {/* Glide SVG Trail */}
                      {isGliding && glidePoints.length > 1 && (
                        <svg className="pointer-events-none absolute inset-0 z-20 h-full w-full">
                          <polyline
                            fill="none"
                            stroke="#10B981"
                            strokeWidth="4"
                            strokeLinecap="round"
                            strokeLinejoin="round"
                            opacity="0.85"
                            points={glidePoints.map((p) => `${p.x},${p.y}`).join(' ')}
                          />
                        </svg>
                      )}

                      {/* Long-Press Variants Popup */}
                      {variantPopup && (
                        <div className="absolute left-1/2 top-2 z-30 flex -translate-x-1/2 items-center gap-1 rounded-xl border border-stone-200 bg-white p-1.5 shadow-xl">
                          {variantPopup.variants.map((v) => (
                            <button
                              key={v}
                              type="button"
                              onClick={() => {
                                commitComposing(v);
                                setVariantPopup(null);
                              }}
                              className="flex h-9 w-9 items-center justify-center rounded-lg text-base font-medium text-stone-900 hover:bg-emerald-600 hover:text-white cursor-pointer font-sinhala"
                            >
                              {v}
                            </button>
                          ))}
                          <button
                            type="button"
                            onClick={() => setVariantPopup(null)}
                            className="ml-1 px-2 text-xs text-stone-500 hover:text-stone-900 cursor-pointer"
                          >
                            ✕
                          </button>
                        </div>
                      )}

                      <div className="flex h-full flex-col justify-between gap-[5px]">
                        {rows.map((row, rIdx) => (
                          <div key={rIdx} className="flex flex-1 gap-[4px]">
                            {row.map((k) => {
                              const isEnter = k.type === 'enter';
                              const isSpecial =
                                k.type === 'shift' ||
                                k.type === 'backspace' ||
                                k.type === 'symbols' ||
                                k.type === 'lang';
                              const isPressed = pressedKeyId === k.id;
                              return (
                                <button
                                  key={k.id}
                                  type="button"
                                  data-glide-char={k.type === 'char' ? k.label.toLowerCase() : undefined}
                                  onPointerDown={(e) => handlePointerDownKey(k, e)}
                                  onPointerUp={(e) => {
                                    e.stopPropagation();
                                    handlePointerUpGlobal(k);
                                  }}
                                  style={{
                                    flexGrow: k.weight ?? 1,
                                    flexBasis: 0,
                                    background: isEnter
                                      ? keySurfaceStyle.enterBg
                                      : isSpecial
                                        ? keySurfaceStyle.specialBg
                                        : keySurfaceStyle.keyBg,
                                    color: isEnter ? activeLayout.enterText : keySurfaceStyle.text,
                                    border: keySurfaceStyle.border,
                                    transform: isPressed && !settings.reduceAnimation ? 'scale(0.95)' : 'scale(1)',
                                    transition: settings.reduceAnimation ? 'none' : 'transform 80ms cubic-bezier(0.16, 1, 0.3, 1)',
                                  }}
                                  className={`relative flex items-center justify-center select-none cursor-pointer ${activeTheme.radiusClass} ${activeTheme.bevelClass} ${activeTheme.fontClass}`}
                                >
                                  {k.secondary && (
                                    <span
                                      className="absolute right-1 top-0.5 text-[9px] font-sinhala leading-none opacity-70"
                                      style={{ color: keySurfaceStyle.subText }}
                                    >
                                      {k.secondary}
                                    </span>
                                  )}
                                  <span
                                    className={`font-sinhala leading-none ${
                                      k.type === 'space'
                                        ? 'text-[11px] font-medium tracking-tight opacity-85'
                                        : k.label.length > 2
                                          ? 'text-[11px] font-semibold'
                                          : 'text-[15px] font-medium'
                                    }`}
                                  >
                                    {k.label}
                                  </span>
                                </button>
                              );
                            })}
                          </div>
                        ))}
                      </div>
                    </div>
                  )}

                  {/* PANEL: EMOJI (ALL 10 CATEGORIES + SEARCH + SKIN TONES) */}
                  {imePanel === 'emoji' && (
                    <div className="relative flex h-[250px] flex-col bg-white text-stone-900">
                      {/* Category Tabs */}
                      <div className="flex items-center overflow-x-auto border-b border-stone-200 px-1 py-1 no-scrollbar">
                        {EMOJI_CATEGORIES.map((cat) => (
                          <button
                            key={cat.id}
                            type="button"
                            title={cat.title}
                            onClick={() => {
                              setEmojiCategory(cat.id);
                              setEmojiSearch('');
                            }}
                            className={`flex h-8 w-9 shrink-0 items-center justify-center rounded-md text-base cursor-pointer ${
                              emojiCategory === cat.id && !emojiSearch ? 'bg-emerald-50 ring-1 ring-emerald-500' : 'hover:bg-stone-100'
                            }`}
                          >
                            {cat.icon}
                          </button>
                        ))}
                      </div>

                      {/* Search Bar */}
                      <div className="flex items-center gap-2 px-2 py-1.5 border-b border-stone-100">
                        <Search className="h-3.5 w-3.5 text-stone-400 shrink-0" />
                        <input
                          type="text"
                          value={emojiSearch}
                          onChange={(e) => setEmojiSearch(e.target.value)}
                          placeholder='Search emoji (e.g. "love", "flag")...'
                          className="w-full bg-transparent text-xs text-stone-800 outline-none placeholder:text-stone-400"
                        />
                        {emojiSearch && (
                          <button
                            type="button"
                            onClick={() => setEmojiSearch('')}
                            className="text-[11px] text-stone-400 hover:text-stone-700 cursor-pointer"
                          >
                            Clear
                          </button>
                        )}
                      </div>

                      {/* Skin Tone / Big Preview Popup */}
                      {emojiPopup && (
                        <div className="absolute left-1/2 top-16 z-30 flex -translate-x-1/2 items-center gap-1 rounded-xl border border-stone-200 bg-white p-1.5 shadow-xl">
                          {emojiPopup.variants.length > 0 ? (
                            emojiPopup.variants.map((v) => (
                              <button
                                key={v}
                                type="button"
                                onClick={() => {
                                  insertEmoji(v);
                                  setEmojiPopup(null);
                                }}
                                className="flex h-9 w-9 items-center justify-center rounded-lg text-2xl hover:bg-stone-100 cursor-pointer"
                              >
                                {v}
                              </button>
                            ))
                          ) : (
                            <div className="px-3 py-1 text-4xl">{emojiPopup.emoji}</div>
                          )}
                          <button
                            type="button"
                            onClick={() => setEmojiPopup(null)}
                            className="px-2 text-xs text-stone-400 hover:text-stone-800 cursor-pointer"
                          >
                            ✕
                          </button>
                        </div>
                      )}

                      {/* 7-Column Emoji Grid */}
                      <div className="grid flex-1 grid-cols-7 content-start overflow-y-auto px-1 py-1">
                        {filteredEmojis.map((item, i) => (
                          <button
                            key={`${item.emoji}-${i}`}
                            type="button"
                            onPointerDown={() => {
                              emojiLongPressRef.current = window.setTimeout(() => {
                                setEmojiPopup({
                                  emoji: item.emoji,
                                  variants: getSkinToneVariants(item.emoji),
                                });
                              }, 360);
                            }}
                            onPointerUp={() => {
                              if (emojiLongPressRef.current) {
                                clearTimeout(emojiLongPressRef.current);
                                emojiLongPressRef.current = null;
                              }
                            }}
                            onClick={() => {
                              if (!emojiPopup) insertEmoji(item.emoji);
                            }}
                            onContextMenu={(e) => {
                              e.preventDefault();
                              setEmojiPopup({
                                emoji: item.emoji,
                                variants: getSkinToneVariants(item.emoji),
                              });
                            }}
                            className="flex h-11 items-center justify-center rounded-lg text-[24px] hover:bg-stone-100 active:scale-110 transition-transform cursor-pointer"
                          >
                            {item.emoji}
                          </button>
                        ))}
                      </div>

                      {/* Bottom Bar */}
                      <div className="flex h-9 items-center justify-between border-t border-stone-200 px-3">
                        <button
                          type="button"
                          onClick={() => setImePanel('keys')}
                          className="text-xs font-semibold text-emerald-700 hover:underline cursor-pointer"
                        >
                          ABC
                        </button>
                        <span className="text-[11px] text-stone-400">
                          {emojiSearch ? `${filteredEmojis.length} matches` : EMOJI_CATEGORIES.find((c) => c.id === emojiCategory)?.title}
                        </span>
                        <button
                          type="button"
                          onClick={handleBackspace}
                          aria-label="Backspace"
                          className="p-1.5 text-stone-600 hover:text-stone-900 cursor-pointer"
                        >
                          <Delete className="h-4 w-4" />
                        </button>
                      </div>
                    </div>
                  )}

                  {/* PANEL: STICKERS */}
                  {imePanel === 'sticker' && (
                    <div className="flex h-[250px] flex-col bg-white p-2 text-stone-900">
                      <div className="mb-2 flex items-center justify-between">
                        <span className="text-xs font-semibold text-stone-800">Stickers &amp; WhatsApp Packs</span>
                        <label className="flex items-center gap-1 rounded-md bg-stone-900 px-2 py-1 text-[11px] font-medium text-white cursor-pointer hover:bg-stone-800">
                          <ImagePlus className="h-3 w-3" />
                          Create
                          <input type="file" accept="image/*" onChange={handleUploadCustomSticker} className="hidden" />
                        </label>
                      </div>
                      <div className="grid flex-1 grid-cols-4 gap-2 overflow-y-auto pb-1">
                        {[...customStickers, ...BUILT_IN_STICKERS].map((s) => (
                          <button
                            key={s.id}
                            type="button"
                            onClick={() => {
                              setMessages((prev) => [...prev, { id: String(Date.now()), text: '', sticker: s }]);
                              showToast(`Sent "${s.title}" sticker`);
                            }}
                            style={{ background: s.bg }}
                            className="flex h-20 flex-col items-center justify-center rounded-xl p-1 text-white hover:opacity-90 cursor-pointer"
                          >
                            {s.customImageUrl ? (
                              <img src={s.customImageUrl} alt={s.title} className="h-14 w-14 rounded-lg object-cover" />
                            ) : (
                              <>
                                <span className="text-2xl">{s.emoji}</span>
                                <span className="mt-1 truncate w-full text-center font-sinhala text-[10px] font-semibold">
                                  {s.caption}
                                </span>
                              </>
                            )}
                          </button>
                        ))}
                      </div>
                    </div>
                  )}

                  {/* PANEL: CLIPBOARD + FAVOURITES */}
                  {imePanel === 'clipboard' && (
                    <div className="flex h-[250px] flex-col bg-white p-2.5 text-stone-900">
                      <div className="mb-2 flex items-center justify-between">
                        <span className="text-xs font-semibold text-stone-800">Clipboard &amp; Favourites</span>
                        <button
                          type="button"
                          onClick={() => onChangeSetting('clipboardEnabled', !settings.clipboardEnabled)}
                          className={`rounded-md px-2 py-0.5 text-[11px] font-medium cursor-pointer ${
                            settings.clipboardEnabled ? 'bg-emerald-600 text-white' : 'bg-stone-200 text-stone-700'
                          }`}
                        >
                          {settings.clipboardEnabled ? 'Monitor On' : 'Monitor Off'}
                        </button>
                      </div>
                      <div className="flex-1 space-y-1.5 overflow-y-auto">
                        {clipboardItems.map((clip, i) => (
                          <div key={`${clip}-${i}`} className="flex items-center justify-between rounded-lg border border-stone-200 px-2.5 py-1.5">
                            <button
                              type="button"
                              onClick={() => commitComposing(clip + ' ')}
                              className="flex-1 truncate text-left text-xs text-stone-800 font-sinhala cursor-pointer"
                            >
                              {clip}
                            </button>
                            <div className="ml-2 flex items-center gap-1">
                              <button
                                type="button"
                                aria-label="Save favourite"
                                onClick={() => {
                                  if (!favourites.includes(clip)) {
                                    setFavourites((f) => [clip, ...f]);
                                    showToast('Saved to Favourites');
                                  }
                                }}
                                className="p-1 text-stone-400 hover:text-rose-600 cursor-pointer"
                              >
                                <Heart className="h-3.5 w-3.5" />
                              </button>
                              <button
                                type="button"
                                aria-label="Delete clip"
                                onClick={() => setClipboardItems((prev) => prev.filter((_, idx) => idx !== i))}
                                className="p-1 text-stone-400 hover:text-red-600 cursor-pointer"
                              >
                                <Trash2 className="h-3.5 w-3.5" />
                              </button>
                            </div>
                          </div>
                        ))}
                        <div className="pt-2 text-[11px] font-semibold text-stone-500">Favourites</div>
                        <div className="flex flex-wrap gap-1.5">
                          {favourites.map((fav) => (
                            <button
                              key={fav}
                              type="button"
                              onClick={() => commitComposing(fav + ' ')}
                              className="rounded-md border border-stone-200 bg-stone-50 px-2 py-1 text-xs font-sinhala text-stone-700 hover:border-emerald-500 cursor-pointer"
                            >
                              {fav}
                            </button>
                          ))}
                        </div>
                      </div>
                    </div>
                  )}
                </div>
              )}
            </>
          ) : (
            /* COMPANION APP SCREENS INSIDE PHONE */
            <div className="flex flex-1 flex-col justify-between bg-stone-50 overflow-hidden">
              <div className="flex-1 overflow-y-auto p-4">
                {companionTab === 'home' && (
                  <div>
                    <div className="flex items-center justify-between">
                      <div>
                        <h3 className="text-lg font-bold text-stone-900">Osthar Keyboard</h3>
                        <p className="text-xs text-stone-500">Fast Sinhala &amp; English IME</p>
                      </div>
                      <button
                        type="button"
                        onClick={() => setCompanionTab('onboarding')}
                        className="text-xs font-medium text-emerald-700 hover:underline cursor-pointer"
                      >
                        Setup Wizard
                      </button>
                    </div>

                    <div className="mt-4 grid grid-cols-2 gap-3">
                      <button
                        type="button"
                        onClick={() => setCompanionTab('layouts')}
                        className="flex h-28 flex-col items-start justify-between rounded-2xl border border-stone-200 bg-white p-3.5 text-left hover:border-emerald-600 cursor-pointer"
                      >
                        <Keyboard className="h-5 w-5 text-emerald-600" />
                        <div>
                          <div className="text-sm font-semibold text-stone-900">Layouts</div>
                          <div className="text-[11px] text-stone-500">White, Black, Pink, Dark</div>
                        </div>
                      </button>

                      <button
                        type="button"
                        onClick={() => setCompanionTab('themes')}
                        className="flex h-28 flex-col items-start justify-between rounded-2xl border border-stone-200 bg-white p-3.5 text-left hover:border-emerald-600 cursor-pointer"
                      >
                        <Smile className="h-5 w-5 text-emerald-600" />
                        <div>
                          <div className="text-sm font-semibold text-stone-900">Themes</div>
                          <div className="text-[11px] text-stone-500">7 Custom Styles</div>
                        </div>
                      </button>

                      <button
                        type="button"
                        onClick={() => setCompanionTab('settings')}
                        className="flex h-28 flex-col items-start justify-between rounded-2xl border border-stone-200 bg-white p-3.5 text-left hover:border-emerald-600 cursor-pointer"
                      >
                        <Settings className="h-5 w-5 text-emerald-600" />
                        <div>
                          <div className="text-sm font-semibold text-stone-900">Settings</div>
                          <div className="text-[11px] text-stone-500">Speed, Sound, Haptics</div>
                        </div>
                      </button>

                      <button
                        type="button"
                        onClick={() => showToast('Share link copied!')}
                        className="flex h-28 flex-col items-start justify-between rounded-2xl bg-emerald-600 p-3.5 text-left text-white hover:bg-emerald-700 cursor-pointer"
                      >
                        <Share2 className="h-5 w-5 text-white" />
                        <div>
                          <div className="text-sm font-semibold">Share App</div>
                          <div className="text-[11px] text-emerald-100">Invite Friends</div>
                        </div>
                      </button>
                    </div>
                  </div>
                )}

                {companionTab === 'onboarding' && (
                  <div className="flex h-full flex-col justify-between py-4 text-center">
                    <div className="flex items-center justify-between text-xs text-stone-500">
                      <span>Step {onboardingStep} of 4</span>
                      <button
                        type="button"
                        onClick={() => setCompanionTab('home')}
                        className="font-medium text-stone-700 hover:underline cursor-pointer"
                      >
                        Skip
                      </button>
                    </div>
                    <div className="my-auto px-2">
                      {onboardingStep === 4 && (
                        <div className="mx-auto mb-4 flex h-16 w-16 items-center justify-center rounded-full bg-emerald-600 text-white">
                          <Check className="h-8 w-8" />
                        </div>
                      )}
                      <h3 className="text-xl font-bold text-stone-900">
                        {onboardingStep === 1 && 'Welcome Osthar Keyboard'}
                        {onboardingStep === 2 && 'Enable Keyboard'}
                        {onboardingStep === 3 && 'Select Keyboard'}
                        {onboardingStep === 4 && 'Done! Ready to Type'}
                      </h3>
                      <p className="mt-2 text-xs text-stone-600 leading-relaxed">
                        {onboardingStep === 1 && 'Ultra-fast Sinhala (Singlish & Wijesekara), English, and 3,000+ Unicode 15.1 Emojis.'}
                        {onboardingStep === 2 && 'Enable Osthar Keyboard in Android Language & Input Settings.'}
                        {onboardingStep === 3 && 'Choose Osthar Keyboard as your active input method.'}
                        {onboardingStep === 4 && 'You are all set. Enjoy zero-lag typing in Sinhala and English.'}
                      </p>
                    </div>
                    <button
                      type="button"
                      onClick={() => {
                        if (onboardingStep < 4) setOnboardingStep((s) => (s + 1) as 1 | 2 | 3 | 4);
                        else {
                          setOnboardingStep(1);
                          setCompanionTab('chat');
                        }
                      }}
                      className="w-full rounded-xl bg-emerald-600 py-3 text-sm font-semibold text-white hover:bg-emerald-700 cursor-pointer"
                    >
                      {onboardingStep === 1 && 'Get Started'}
                      {onboardingStep === 2 && 'Enable Osthar Keyboard'}
                      {onboardingStep === 3 && 'Select Input Method'}
                      {onboardingStep === 4 && 'Start Typing'}
                    </button>
                  </div>
                )}

                {companionTab === 'layouts' && (
                  <div>
                    <div className="mb-3 flex items-center gap-2">
                      <button type="button" onClick={() => setCompanionTab('home')} className="p-1 cursor-pointer">
                        <ArrowLeft className="h-4 w-4" />
                      </button>
                      <h3 className="text-base font-bold text-stone-900">Layouts</h3>
                    </div>
                    <div className="mb-3 grid grid-cols-2 gap-1 rounded-lg bg-stone-200 p-1">
                      <button
                        type="button"
                        onClick={() => setLayoutTab('emoji')}
                        className={`rounded-md py-1.5 text-xs font-semibold cursor-pointer ${
                          layoutTab === 'emoji' ? 'bg-white text-stone-900 shadow-xs' : 'text-stone-600'
                        }`}
                      >
                        Emoji
                      </button>
                      <button
                        type="button"
                        onClick={() => setLayoutTab('keyboard')}
                        className={`rounded-md py-1.5 text-xs font-semibold cursor-pointer ${
                          layoutTab === 'keyboard' ? 'bg-white text-stone-900 shadow-xs' : 'text-stone-600'
                        }`}
                      >
                        Keyboard
                      </button>
                    </div>

                    {layoutTab === 'keyboard' ? (
                      <div className="space-y-2.5">
                        {LAYOUT_PRESETS.map((l) => (
                          <button
                            key={l.id}
                            type="button"
                            onClick={() => {
                              onChangeLayout(l.id);
                              showToast(`${l.title} applied`);
                            }}
                            style={{ background: l.bg, color: l.text }}
                            className="flex w-full items-center justify-between rounded-xl border border-stone-200 p-3.5 text-left cursor-pointer"
                          >
                            <div>
                              <div className="text-sm font-bold">{l.title}</div>
                              <div className="text-[11px] opacity-75">{l.subtitle}</div>
                            </div>
                            {layoutId === l.id && <Check className="h-4 w-4 text-emerald-500" />}
                          </button>
                        ))}
                      </div>
                    ) : (
                      <div className="rounded-xl border border-stone-200 bg-white p-3">
                        <label className="flex items-center justify-between text-xs font-medium text-stone-800">
                          <span>Show Emoji Quick Button</span>
                          <input
                            type="checkbox"
                            checked={settings.showEmojiButton}
                            onChange={(e) => onChangeSetting('showEmojiButton', e.target.checked)}
                            className="h-4 w-4 accent-emerald-600"
                          />
                        </label>
                      </div>
                    )}
                  </div>
                )}

                {companionTab === 'themes' && (
                  <div>
                    <div className="mb-3 flex items-center gap-2">
                      <button type="button" onClick={() => setCompanionTab('home')} className="p-1 cursor-pointer">
                        <ArrowLeft className="h-4 w-4" />
                      </button>
                      <h3 className="text-base font-bold text-stone-900">Themes</h3>
                    </div>
                    <div className="space-y-2">
                      {THEME_PRESETS.map((t) => (
                        <button
                          key={t.id}
                          type="button"
                          onClick={() => {
                            onChangeTheme(t.id);
                            showToast(`${t.title} theme applied`);
                          }}
                          className={`flex w-full items-center justify-between rounded-xl border p-3 text-left cursor-pointer ${
                            themeId === t.id ? 'border-emerald-600 bg-emerald-50/50' : 'border-stone-200 bg-white'
                          }`}
                        >
                          <div>
                            <div className={`text-sm font-bold text-stone-900 ${t.fontClass}`}>{t.title}</div>
                            <div className="text-[11px] text-stone-500">{t.description}</div>
                          </div>
                          {themeId === t.id && <Check className="h-4 w-4 text-emerald-600" />}
                        </button>
                      ))}
                    </div>
                  </div>
                )}

                {companionTab === 'settings' && (
                  <div>
                    <div className="mb-3 flex items-center gap-2">
                      <button type="button" onClick={() => setCompanionTab('home')} className="p-1 cursor-pointer">
                        <ArrowLeft className="h-4 w-4" />
                      </button>
                      <h3 className="text-sm font-bold tracking-wide text-stone-900">KEYBOARD SETTINGS</h3>
                    </div>
                    <div className="divide-y divide-stone-100 rounded-xl border border-stone-200 bg-white px-3">
                      {[
                        { key: 'vibration' as const, label: 'VIBRATION' },
                        { key: 'sound' as const, label: 'KEYBOARD SOUND' },
                        { key: 'autoCapitalize' as const, label: 'AUTO CAPITALIZE' },
                        { key: 'suggestion' as const, label: 'SUGGESTION' },
                        { key: 'showNumbersRow' as const, label: 'Show Numbers Row' },
                        { key: 'showEmojiButton' as const, label: 'Show Emoji Button' },
                        { key: 'reduceAnimation' as const, label: 'Reduce Animation' },
                        { key: 'highPerformanceMode' as const, label: 'High Performance Mode' },
                      ].map((row) => (
                        <label key={row.key} className="flex h-11 items-center justify-between text-xs font-semibold text-stone-800 cursor-pointer">
                          <span>{row.label}</span>
                          <input
                            type="checkbox"
                            checked={settings[row.key]}
                            onChange={(e) => onChangeSetting(row.key, e.target.checked)}
                            className="h-4 w-4 accent-emerald-600 cursor-pointer"
                          />
                        </label>
                      ))}
                    </div>
                  </div>
                )}

                {companionTab === 'stickers' && (
                  <div>
                    <div className="mb-3 flex items-center justify-between">
                      <h3 className="text-base font-bold text-stone-900">Stickers</h3>
                      <button
                        type="button"
                        onClick={() => showToast('WhatsApp Sticker Pack exported!')}
                        className="rounded-lg bg-emerald-600 px-2.5 py-1 text-[11px] font-semibold text-white cursor-pointer"
                      >
                        Add to WhatsApp
                      </button>
                    </div>
                    <div className="grid grid-cols-3 gap-2">
                      {[...customStickers, ...BUILT_IN_STICKERS].map((s) => (
                        <div
                          key={s.id}
                          style={{ background: s.bg }}
                          className="flex h-24 flex-col items-center justify-center rounded-xl p-1 text-white"
                        >
                          {s.customImageUrl ? (
                            <img src={s.customImageUrl} alt={s.title} className="h-16 w-16 rounded-lg object-cover" />
                          ) : (
                            <>
                              <span className="text-2xl">{s.emoji}</span>
                              <span className="mt-1 font-sinhala text-[10px] font-semibold">{s.caption}</span>
                            </>
                          )}
                        </div>
                      ))}
                    </div>
                  </div>
                )}
              </div>

              {/* Android Companion Bottom Nav: Keyboard, Emoji, Stickers, Settings */}
              <div className="grid grid-cols-4 border-t border-stone-200 bg-white py-1.5">
                {[
                  { id: 'chat' as const, label: 'Keyboard', icon: Keyboard },
                  { id: 'home' as const, label: 'Home', icon: Smile },
                  { id: 'stickers' as const, label: 'Stickers', icon: Sticker },
                  { id: 'settings' as const, label: 'Settings', icon: Settings },
                ].map((nav) => {
                  const Icon = nav.icon;
                  const active = companionTab === nav.id;
                  return (
                    <button
                      key={nav.id}
                      type="button"
                      onClick={() => setCompanionTab(nav.id)}
                      className={`flex flex-col items-center justify-center py-1 text-[10px] font-medium cursor-pointer ${
                        active ? 'text-emerald-600' : 'text-stone-500'
                      }`}
                    >
                      <Icon className="mb-0.5 h-4 w-4" />
                      <span>{nav.label}</span>
                    </button>
                  );
                })}
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Sound hint */}
      <div className="mt-3 flex items-center gap-2 text-xs text-stone-500">
        <Volume2 className="h-3.5 w-3.5" />
        <span>Drag across keys for Glide typing · Hold keys for Sinhala variants</span>
      </div>
    </div>
  );
};
