/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import { useState } from 'react';
import { Check, Clipboard, Download, Palette, Sliders, Smile, Sticker } from 'lucide-react';
import { OstharPhoneSimulator } from './components/OstharPhoneSimulator';
import { AndroidSourceExplorer, downloadAndroidProjectZip } from './components/AndroidSourceExplorer';
import {
  DEFAULT_SETTINGS,
  LAYOUT_PRESETS,
  LayoutId,
  OstharSettingsState,
  THEME_PRESETS,
  ThemeId,
} from './data/themesAndSettings';

type ControlTab = 'layouts' | 'themes' | 'settings';

export default function App() {
  const [layoutId, setLayoutId] = useState<LayoutId>('white_green');
  const [themeId, setThemeId] = useState<ThemeId>('buttons');
  const [settings, setSettings] = useState<OstharSettingsState>(DEFAULT_SETTINGS);
  const [controlTab, setControlTab] = useState<ControlTab>('layouts');
  const [externalPanelRequest, setExternalPanelRequest] = useState<
    'keyboard' | 'emoji' | 'sticker' | 'clipboard' | null
  >(null);
  const [downloading, setDownloading] = useState(false);

  const handleChangeSetting = <K extends keyof OstharSettingsState>(
    key: K,
    value: OstharSettingsState[K]
  ) => {
    setSettings((prev) => ({ ...prev, [key]: value }));
  };

  const handleDownloadZip = async () => {
    setDownloading(true);
    try {
      await downloadAndroidProjectZip();
    } finally {
      setDownloading(false);
    }
  };

  return (
    <div className="min-h-screen bg-stone-50 text-stone-900">
      {/* Three-Zone Top Bar */}
      <header className="sticky top-0 z-40 border-b border-stone-200 bg-white/95 backdrop-blur-sm">
        <div className="mx-auto flex max-w-7xl items-center justify-between gap-8 px-6 py-3.5">
          <a
            href="#top"
            className="text-lg font-bold tracking-tight text-stone-900 whitespace-nowrap shrink-0 font-display"
          >
            Osthar Keyboard
          </a>

          <nav className="hidden md:flex items-center gap-6 text-sm font-medium text-stone-600">
            <a
              href="#simulator"
              className="hover:text-stone-900 transition-colors whitespace-nowrap shrink-0"
            >
              Live Keyboard
            </a>
            <a
              href="#customization"
              onClick={() => setControlTab('themes')}
              className="hover:text-stone-900 transition-colors whitespace-nowrap shrink-0"
            >
              Themes &amp; Layouts
            </a>
            <a
              href="#customization"
              onClick={() => setControlTab('settings')}
              className="hover:text-stone-900 transition-colors whitespace-nowrap shrink-0"
            >
              Settings
            </a>
            <a
              href="#android-source"
              className="hover:text-stone-900 transition-colors whitespace-nowrap shrink-0"
            >
              Android Source
            </a>
          </nav>

          <div className="flex items-center gap-3 shrink-0">
            <button
              type="button"
              onClick={handleDownloadZip}
              disabled={downloading}
              className="flex items-center gap-2 rounded-lg bg-emerald-600 px-4 py-2 text-xs font-semibold text-white hover:bg-emerald-700 transition-colors cursor-pointer whitespace-nowrap shrink-0 disabled:opacity-60"
            >
              <Download className="h-3.5 w-3.5" />
              {downloading ? 'Preparing ZIP...' : 'Download Android ZIP'}
            </button>
          </div>
        </div>
      </header>

      <main id="top" className="mx-auto max-w-7xl px-6 py-10">
        {/* Hero + Live Interactive Studio */}
        <section id="simulator" className="grid grid-cols-1 items-start gap-10 lg:grid-cols-12">
          {/* Left Column: Specification & Live Controls */}
          <div className="space-y-8 lg:col-span-7">
            <div>
              <div className="flex flex-wrap items-center gap-2 text-xs text-stone-500">
                <span>com.osthar.keyboard</span>
                <span aria-hidden="true">·</span>
                <span>Kotlin &amp; XML</span>
                <span aria-hidden="true">·</span>
                <span className="tabular-nums">Min SDK 24 / Target SDK 34</span>
              </div>
              <h1 className="mt-2.5 text-3xl font-extrabold tracking-tight text-stone-900 sm:text-4xl font-display text-balance">
                Fast, zero-lag Sinhala &amp; English keyboard for Android
              </h1>
              <p className="mt-3 max-w-2xl text-[15px] leading-relaxed text-stone-600">
                Built with ViewBinding, <span className="font-code text-xs text-stone-800">KeyObjectPool</span>,{' '}
                <span className="font-code text-xs text-stone-800">LruCache</span>, Room DB, Paging 3 emoji loading,
                EmojiCompat, and <span className="font-code text-xs text-stone-800">Dispatchers.Default</span>{' '}
                transliteration. Test Singlish, Wijesekara, glide typing, Unicode 15.1 emojis, stickers, and themes
                directly in the live Android phone simulator.
              </p>

              {/* Direct Simulator Panel Triggers */}
              <div className="mt-5 flex flex-wrap items-center gap-2.5">
                <button
                  type="button"
                  onClick={() => setExternalPanelRequest('emoji')}
                  className="flex items-center gap-2 rounded-lg border border-stone-200 bg-white px-3.5 py-2 text-xs font-semibold text-stone-800 hover:border-emerald-600 hover:text-emerald-700 transition-colors cursor-pointer whitespace-nowrap shrink-0"
                >
                  <Smile className="h-3.5 w-3.5 text-emerald-600" />
                  Open Emoji Catalog
                </button>
                <button
                  type="button"
                  onClick={() => setExternalPanelRequest('sticker')}
                  className="flex items-center gap-2 rounded-lg border border-stone-200 bg-white px-3.5 py-2 text-xs font-semibold text-stone-800 hover:border-emerald-600 hover:text-emerald-700 transition-colors cursor-pointer whitespace-nowrap shrink-0"
                >
                  <Sticker className="h-3.5 w-3.5 text-emerald-600" />
                  Open Stickers
                </button>
                <button
                  type="button"
                  onClick={() => setExternalPanelRequest('clipboard')}
                  className="flex items-center gap-2 rounded-lg border border-stone-200 bg-white px-3.5 py-2 text-xs font-semibold text-stone-800 hover:border-emerald-600 hover:text-emerald-700 transition-colors cursor-pointer whitespace-nowrap shrink-0"
                >
                  <Clipboard className="h-3.5 w-3.5 text-emerald-600" />
                  Clipboard &amp; Favourites
                </button>
              </div>
            </div>

            {/* Interactive Customization Workspace */}
            <div id="customization" className="rounded-xl border border-stone-200 bg-white p-5">
              <div className="flex items-center justify-between gap-4 border-b border-stone-200 pb-4">
                <div className="flex items-center gap-1 rounded-lg bg-stone-100 p-1">
                  <button
                    type="button"
                    onClick={() => setControlTab('layouts')}
                    className={`flex items-center gap-1.5 rounded-md px-3 py-1.5 text-xs font-semibold transition-colors cursor-pointer whitespace-nowrap shrink-0 ${
                      controlTab === 'layouts' ? 'bg-white text-stone-900 shadow-xs' : 'text-stone-600 hover:text-stone-900'
                    }`}
                  >
                    <Palette className="h-3.5 w-3.5" />
                    Layouts (4)
                  </button>
                  <button
                    type="button"
                    onClick={() => setControlTab('themes')}
                    className={`flex items-center gap-1.5 rounded-md px-3 py-1.5 text-xs font-semibold transition-colors cursor-pointer whitespace-nowrap shrink-0 ${
                      controlTab === 'themes' ? 'bg-white text-stone-900 shadow-xs' : 'text-stone-600 hover:text-stone-900'
                    }`}
                  >
                    <Palette className="h-3.5 w-3.5" />
                    Themes (7)
                  </button>
                  <button
                    type="button"
                    onClick={() => setControlTab('settings')}
                    className={`flex items-center gap-1.5 rounded-md px-3 py-1.5 text-xs font-semibold transition-colors cursor-pointer whitespace-nowrap shrink-0 ${
                      controlTab === 'settings' ? 'bg-white text-stone-900 shadow-xs' : 'text-stone-600 hover:text-stone-900'
                    }`}
                  >
                    <Sliders className="h-3.5 w-3.5" />
                    Keyboard Settings
                  </button>
                </div>
              </div>

              {controlTab === 'layouts' && (
                <div className="mt-4 grid grid-cols-1 gap-3 sm:grid-cols-2">
                  {LAYOUT_PRESETS.map((preset) => {
                    const active = layoutId === preset.id;
                    return (
                      <button
                        key={preset.id}
                        type="button"
                        onClick={() => {
                          setLayoutId(preset.id);
                          setExternalPanelRequest('keyboard');
                        }}
                        className={`flex items-center justify-between rounded-xl border p-4 text-left transition-colors cursor-pointer ${
                          active
                            ? 'border-emerald-600 bg-emerald-50/40'
                            : 'border-stone-200 bg-white hover:border-stone-300'
                        }`}
                      >
                        <div className="flex items-center gap-3">
                          <div
                            className="flex h-10 w-10 items-center justify-center rounded-lg border border-black/10"
                            style={{ background: preset.bg }}
                          >
                            <div
                              className="h-4 w-6 rounded-sm"
                              style={{ background: preset.enterBg }}
                            />
                          </div>
                          <div>
                            <div className="text-sm font-semibold text-stone-900">{preset.title}</div>
                            <div className="text-xs text-stone-500">{preset.subtitle}</div>
                          </div>
                        </div>
                        {active && <Check className="h-4 w-4 text-emerald-600 shrink-0" />}
                      </button>
                    );
                  })}
                </div>
              )}

              {controlTab === 'themes' && (
                <div className="mt-4 grid grid-cols-1 gap-2.5 sm:grid-cols-2">
                  {THEME_PRESETS.map((theme) => {
                    const active = themeId === theme.id;
                    return (
                      <button
                        key={theme.id}
                        type="button"
                        onClick={() => {
                          setThemeId(theme.id);
                          setExternalPanelRequest('keyboard');
                        }}
                        className={`flex items-center justify-between rounded-xl border p-3.5 text-left transition-colors cursor-pointer ${
                          active
                            ? 'border-emerald-600 bg-emerald-50/40'
                            : 'border-stone-200 bg-white hover:border-stone-300'
                        }`}
                      >
                        <div>
                          <div className={`text-sm font-bold text-stone-900 ${theme.fontClass}`}>
                            {theme.title}
                          </div>
                          <div className="text-xs text-stone-500">{theme.description}</div>
                        </div>
                        {active && <Check className="h-4 w-4 text-emerald-600 shrink-0" />}
                      </button>
                    );
                  })}
                </div>
              )}

              {controlTab === 'settings' && (
                <div className="mt-4 grid grid-cols-1 gap-x-6 divide-y divide-stone-100 sm:grid-cols-2">
                  {[
                    { key: 'vibration' as const, label: 'VIBRATION', hint: 'Haptic tick on keypress' },
                    { key: 'sound' as const, label: 'KEYBOARD SOUND', hint: 'WebAudio / AudioManager click' },
                    { key: 'autoCapitalize' as const, label: 'AUTO CAPITALIZE', hint: 'Sentence & shift release' },
                    { key: 'suggestion' as const, label: 'SUGGESTION', hint: '3-word Sinhala prediction bar' },
                    { key: 'showNumbersRow' as const, label: 'Show Numbers Row', hint: 'Dedicated 1–0 row on top' },
                    { key: 'showEmojiButton' as const, label: 'Show Emoji Button', hint: 'Toolbar emoji panel icon' },
                    { key: 'reduceAnimation' as const, label: 'Reduce Animation', hint: 'Zero-motion mode for low-end RAM' },
                    { key: 'highPerformanceMode' as const, label: 'High Performance Mode', hint: 'ObjectPool + LruCache priority' },
                  ].map((item) => (
                    <label
                      key={item.key}
                      className="flex items-center justify-between py-3 cursor-pointer"
                    >
                      <div>
                        <div className="text-xs font-semibold text-stone-900">{item.label}</div>
                        <div className="text-[11px] text-stone-500">{item.hint}</div>
                      </div>
                      <input
                        type="checkbox"
                        checked={settings[item.key]}
                        onChange={(e) => handleChangeSetting(item.key, e.target.checked)}
                        className="h-4 w-4 accent-emerald-600 cursor-pointer"
                      />
                    </label>
                  ))}
                </div>
              )}
            </div>

            {/* Architecture Highlights Grid */}
            <div className="grid grid-cols-2 gap-4 sm:grid-cols-4">
              <div className="rounded-xl border border-stone-200 bg-white p-4">
                <div className="text-xs text-stone-500">IME Engine</div>
                <div className="mt-1 text-base font-bold text-stone-900 font-display">OstharIME.kt</div>
                <div className="mt-1 text-xs text-stone-600">Fixed-height Canvas + ObjectPool</div>
              </div>
              <div className="rounded-xl border border-stone-200 bg-white p-4">
                <div className="text-xs text-stone-500">Sinhala Typing</div>
                <div className="mt-1 text-base font-bold text-stone-900 font-display">2 Modes</div>
                <div className="mt-1 text-xs text-stone-600">Singlish + SLS 1134 Wijesekara</div>
              </div>
              <div className="rounded-xl border border-stone-200 bg-white p-4">
                <div className="text-xs text-stone-500">Emoji Catalog</div>
                <div className="mt-1 text-base font-bold text-stone-900 font-display tabular-nums">3,000+</div>
                <div className="mt-1 text-xs text-stone-600">Unicode 15.1 · Paging 3 · EmojiCompat</div>
              </div>
              <div className="rounded-xl border border-stone-200 bg-white p-4">
                <div className="text-xs text-stone-500">Persistence</div>
                <div className="mt-1 text-base font-bold text-stone-900 font-display">Room DB</div>
                <div className="mt-1 text-xs text-stone-600">Recent Emoji · Clipboard · Stickers</div>
              </div>
            </div>
          </div>

          {/* Right Column: Live Smartphone Simulator */}
          <div className="lg:col-span-5">
            <OstharPhoneSimulator
              layoutId={layoutId}
              themeId={themeId}
              settings={settings}
              onChangeLayout={setLayoutId}
              onChangeTheme={setThemeId}
              onChangeSetting={handleChangeSetting}
              externalPanelRequest={externalPanelRequest}
              onClearExternalRequest={() => setExternalPanelRequest(null)}
            />
          </div>
        </section>

        {/* Full Android Studio Source Code Explorer */}
        <section id="android-source" className="mt-16 border-t border-stone-200 pt-10">
          <div className="mb-5 flex flex-wrap items-end justify-between gap-4">
            <div>
              <h2 className="text-2xl font-bold tracking-tight text-stone-900 font-display">
                Complete Android Studio Project
              </h2>
              <p className="mt-1 text-sm text-stone-600">
                Inspect every Kotlin, XML, Gradle, Room, Paging 3, ProGuard, and Lottie file below or download the complete project archive to open in Android Studio.
              </p>
            </div>
          </div>

          <AndroidSourceExplorer />
        </section>
      </main>
    </div>
  );
}
