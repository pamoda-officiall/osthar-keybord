export type TypingMode = 'SINGLISH' | 'WIJESEKARA' | 'ENGLISH';

interface ConsonantRule {
  key: string;
  base: string;
}

interface VowelRule {
  key: string;
  independent: string;
  sign: string;
}

const CONSONANTS: ConsonantRule[] = [
  { key: 'nndh', base: 'ඳ' },
  { key: 'nnd', base: 'ඬ' },
  { key: 'nng', base: 'ඟ' },
  { key: 'nny', base: 'ඤ' },
  { key: 'chh', base: 'ඡ' },
  { key: 'ksh', base: 'ක්ෂ' },
  { key: 'thh', base: 'ථ' },
  { key: 'dhh', base: 'ධ' },
  { key: 'shh', base: 'ෂ' },
  { key: 'gn', base: 'ඥ' },
  { key: 'kn', base: 'ඤ' },
  { key: 'ng', base: 'ං' },
  { key: 'mb', base: 'ඹ' },
  { key: 'nd', base: 'ඳ' },
  { key: 'ch', base: 'ච' },
  { key: 'kh', base: 'ඛ' },
  { key: 'gh', base: 'ඝ' },
  { key: 'jh', base: 'ඣ' },
  { key: 'th', base: 'ත' },
  { key: 'dh', base: 'ද' },
  { key: 'ph', base: 'ඵ' },
  { key: 'bh', base: 'භ' },
  { key: 'sh', base: 'ශ' },
  { key: 'Sh', base: 'ෂ' },
  { key: 'Th', base: 'ඨ' },
  { key: 'Dh', base: 'ඪ' },
  { key: 'N', base: 'ණ' },
  { key: 'L', base: 'ළ' },
  { key: 'T', base: 'ට' },
  { key: 'D', base: 'ඩ' },
  { key: 'S', base: 'ෂ' },
  { key: 'k', base: 'ක' },
  { key: 'g', base: 'ග' },
  { key: 'c', base: 'ච' },
  { key: 'j', base: 'ජ' },
  { key: 't', base: 'ට' },
  { key: 'd', base: 'ඩ' },
  { key: 'n', base: 'න' },
  { key: 'p', base: 'ප' },
  { key: 'b', base: 'බ' },
  { key: 'm', base: 'ම' },
  { key: 'y', base: 'ය' },
  { key: 'r', base: 'ර' },
  { key: 'l', base: 'ල' },
  { key: 'v', base: 'ව' },
  { key: 'w', base: 'ව' },
  { key: 's', base: 'ස' },
  { key: 'h', base: 'හ' },
  { key: 'f', base: 'ෆ' },
  { key: 'z', base: 'ස' },
];

const VOWELS: VowelRule[] = [
  { key: 'aee', independent: 'ඈ', sign: 'ෑ' },
  { key: 'aa', independent: 'ආ', sign: 'ා' },
  { key: 'ae', independent: 'ඇ', sign: 'ැ' },
  { key: 'ii', independent: 'ඊ', sign: 'ී' },
  { key: 'ee', independent: 'ඒ', sign: 'ේ' },
  { key: 'uu', independent: 'ඌ', sign: 'ූ' },
  { key: 'oo', independent: 'ඕ', sign: 'ෝ' },
  { key: 'ai', independent: 'ඓ', sign: 'ෛ' },
  { key: 'au', independent: 'ඖ', sign: 'ෞ' },
  { key: 'ruu', independent: 'ඎ', sign: 'ෲ' },
  { key: 'ru', independent: 'ඍ', sign: 'ෘ' },
  { key: 'a', independent: 'අ', sign: '' },
  { key: 'i', independent: 'ඉ', sign: 'ි' },
  { key: 'u', independent: 'උ', sign: 'ු' },
  { key: 'e', independent: 'එ', sign: 'ෙ' },
  { key: 'o', independent: 'ඔ', sign: 'ො' },
];

export const SINGLISH_DICTIONARY: Record<string, string[]> = {
  amma: ['අම්මා', 'අම්ම', 'අම්මේ'],
  thaththa: ['තාත්තා', 'තාත්ත', 'තාත්තේ'],
  kohomada: ['කොහොමද', 'කොහොම', 'කොහේද'],
  mage: ['මගේ', 'මගෙ', 'මග'],
  nama: ['නම', 'නමේ', 'නම්'],
  mama: ['මම', 'මාමා', 'මමත්'],
  oya: ['ඔයා', 'ඔය', 'ඔයාගේ'],
  oyata: ['ඔයාට', 'ඔබට', 'ඔයාටත්'],
  oyage: ['ඔයාගේ', 'ඔබගේ', 'ඔයාගෙ'],
  suba: ['සුබ', 'සුභ', 'සුබම'],
  udasanak: ['උදෑසනක්', 'උදැසනක්', 'උදේ'],
  rathriyak: ['රාත්‍රියක්', 'රාත්‍රි', 'රෑ'],
  ayubowan: ['ආයුබෝවන්', 'ආයුබොවන්', 'ආයු'],
  bohoma: ['බොහොම', 'බොහෝම', 'බොහොමයක්'],
  sthuthi: ['ස්තුතියි', 'ස්තූතියි', 'ස්තුති'],
  hari: ['හරි', 'හරියට', 'හරී'],
  hondai: ['හොඳයි', 'හොදයි', 'හොඳින්'],
  hodai: ['හොඳයි', 'හොදයි', 'හොඳම'],
  mokada: ['මොකද', 'මොකක්ද', 'මොකද්ද'],
  koheda: ['කොහේද', 'කොහෙද', 'කොහේ'],
  yanawa: ['යනවා', 'යනව', 'යනවාද'],
  enawa: ['එනවා', 'එනව', 'එනවාද'],
  ennako: ['එන්නකෝ', 'එන්නකො', 'එන්න'],
  enna: ['එන්න', 'එන්නම්', 'එන්නකෝ'],
  yanna: ['යන්න', 'යන්නම්', 'යන්නකෝ'],
  kanna: ['කන්න', 'කන්නම්', 'කන්නද'],
  bonna: ['බොන්න', 'බොන්නම්', 'බොන්නද'],
  lassanai: ['ලස්සනයි', 'ලස්සන', 'ලස්සනට'],
  adarei: ['ආදරෙයි', 'ආදරේ', 'ආදරය'],
  raththaran: ['රත්තරන්', 'රත්තරං', 'රත්තරනේ'],
  gedara: ['ගෙදර', 'ගෙදරට', 'ගෙදරින්'],
  karanne: ['කරන්නේ', 'කරන්නෙ', 'කරන්න'],
  innawa: ['ඉන්නවා', 'ඉන්නව', 'ඉන්නවාද'],
  kawda: ['කවුද', 'කව්ද', 'කවුරු'],
  monawada: ['මොනවද', 'මොනවාද', 'මොනවා'],
  dan: ['දැන්', 'දන්', 'දැනට'],
  heta: ['හෙට', 'හෙටට', 'හෙටත්'],
  ada: ['අද', 'අදට', 'අදත්'],
  naha: ['නැහැ', 'නෑ', 'නැත'],
  ow: ['ඔව්', 'ඔව්වා', 'ඔව්නේ'],
  lankawa: ['ලංකාව', 'ලංකාවේ', 'ලංකාවට'],
  colombo: ['කොළඹ', 'කොලඹ', 'කොළඹට'],
  malli: ['මල්ලි', 'මල්ලී', 'මල්ලියේ'],
  akka: ['අක්කා', 'අක්කේ', 'අක්ක'],
  ayya: ['අයියා', 'අයියේ', 'අයිය'],
  nangi: ['නංගි', 'නංගී', 'නංගියේ'],
  yaluwa: ['යාලුවා', 'යාළුවා', 'යාලු'],
  watura: ['වතුර', 'වතුරට', 'වතුරෙන්'],
  salli: ['සල්ලි', 'සල්ලී', 'සල්ලිත්'],
  puluwan: ['පුළුවන්', 'පුලුවන්', 'පුළුවන්ද'],
  one: ['ඕනේ', 'ඕන', 'ඕනෑ'],
  epa: ['එපා', 'එපාද', 'එපාමයි'],
  osthar: ['ඔස්තාර්', 'ඔස්තාර් කීබෝඩ්', 'ඔස්තාර්ම'],
};

const DICT_KEYS = Object.keys(SINGLISH_DICTIONARY).sort();

function isVowelStart(ch: string): boolean {
  return 'aeiouAEIOU'.includes(ch);
}

function matchConsonant(input: string, idx: number): ConsonantRule | null {
  const slice = input.slice(idx);
  for (const r of CONSONANTS) {
    if (slice.startsWith(r.key)) return r;
  }
  const lower = slice.toLowerCase();
  for (const r of CONSONANTS) {
    if (lower.startsWith(r.key.toLowerCase())) return r;
  }
  return null;
}

function matchVowel(input: string, idx: number): VowelRule | null {
  const lower = input.slice(idx).toLowerCase();
  for (const r of VOWELS) {
    if (lower.startsWith(r.key)) return r;
  }
  return null;
}

export function transliteratePhonetic(raw: string): string {
  if (!raw) return '';
  let out = '';
  let i = 0;
  const len = raw.length;

  while (i < len) {
    const ch = raw[i];
    if (!/[a-zA-Z]/.test(ch)) {
      out += ch;
      i++;
      continue;
    }

    if (i + 1 < len && raw.slice(i, i + 2).toLowerCase() === 'ng') {
      const next = raw[i + 2];
      if (!next || !isVowelStart(next)) {
        out += 'ං';
        i += 2;
        continue;
      }
    }

    const cons = matchConsonant(raw, i);
    if (cons) {
      i += cons.key.length;
      let hasRakara = false;
      let hasYansaya = false;

      if (i < len && raw[i].toLowerCase() === 'r' && cons.key !== 'r' && i + 1 < len && isVowelStart(raw[i + 1])) {
        hasRakara = true;
        i++;
      } else if (i < len && raw[i].toLowerCase() === 'y' && cons.key !== 'y' && i + 1 < len && isVowelStart(raw[i + 1])) {
        hasYansaya = true;
        i++;
      }

      const vowel = matchVowel(raw, i);
      if (vowel) {
        i += vowel.key.length;
        out += cons.base;
        if (hasRakara) out += '\u0DCA\u200Dර';
        if (hasYansaya) out += '\u0DCA\u200Dය';
        out += vowel.sign;
      } else {
        out += cons.base;
        if (cons.base !== 'ං' && cons.base !== 'ඃ') {
          out += '්';
        }
      }
      continue;
    }

    const vowel = matchVowel(raw, i);
    if (vowel) {
      out += vowel.independent;
      i += vowel.key.length;
      continue;
    }

    out += ch;
    i++;
  }

  return out;
}

export function transliterateSinglishWord(input: string): string {
  if (!input) return '';
  const lower = input.toLowerCase();
  if (SINGLISH_DICTIONARY[lower]?.[0]) {
    return SINGLISH_DICTIONARY[lower][0];
  }
  return transliteratePhonetic(input);
}

export function getSinhalaSuggestions(composing: string): string[] {
  if (!composing.trim()) {
    return ['මම', 'ඔයා', 'කොහොමද'];
  }
  const lower = composing.toLowerCase();
  const out = new Set<string>();

  if (SINGLISH_DICTIONARY[lower]) {
    SINGLISH_DICTIONARY[lower].forEach((w) => out.add(w));
  }

  const phonetic = transliteratePhonetic(composing);
  if (phonetic) out.add(phonetic);

  for (const key of DICT_KEYS) {
    if (out.size >= 3) break;
    if (key.startsWith(lower) && key !== lower) {
      const candidate = SINGLISH_DICTIONARY[key]?.[0];
      if (candidate) out.add(candidate);
    }
  }

  if (out.size < 3) {
    out.add(composing);
  }
  return Array.from(out).slice(0, 3);
}

export interface KeyDef {
  id: string;
  label: string;
  secondary?: string;
  longPress?: string[];
  weight?: number;
  type?: 'char' | 'shift' | 'backspace' | 'symbols' | 'lang' | 'space' | 'enter';
}

export function getKeyboardRows(
  mode: TypingMode,
  shifted: boolean,
  symbols: boolean,
  showNumberRow: boolean
): KeyDef[][] {
  if (symbols) {
    return [
      ['1', '2', '3', '4', '5', '6', '7', '8', '9', '0'].map((n) => ({ id: n, label: n, type: 'char' })),
      ['@', '#', '$', '_', '&', '-', '+', '(', ')', '/'].map((s) => ({ id: s, label: s, type: 'char' })),
      [
        { id: 'sym-abc', label: 'ABC', weight: 1.4, type: 'symbols' },
        ...['*', '"', "'", ':', ';', '!', '?'].map((s) => ({ id: s, label: s, type: 'char' as const })),
        { id: 'bksp', label: '⌫', weight: 1.4, type: 'backspace' },
      ],
      [
        { id: 'sym-abc-2', label: 'ABC', weight: 1.5, type: 'symbols' },
        { id: ',', label: ',', weight: 1.1, type: 'char' },
        { id: 'space', label: 'Osthar Keyboard', weight: 4.6, type: 'space' },
        { id: '.', label: '.', weight: 1.0, type: 'char' },
        { id: 'enter', label: '➔', weight: 1.8, type: 'enter' },
      ],
    ];
  }

  const rows: KeyDef[][] = [];

  if (showNumberRow) {
    rows.push(
      ['1', '2', '3', '4', '5', '6', '7', '8', '9', '0'].map((n) => ({ id: n, label: n, type: 'char' }))
    );
  }

  if (mode === 'WIJESEKARA') {
    if (!shifted) {
      rows.push([
        { id: 'w1', label: 'ු', secondary: 'ූ', longPress: ['ූ', 'උ', 'ඌ'], type: 'char' },
        { id: 'w2', label: 'අ', secondary: 'ආ', longPress: ['ආ', 'ඇ', 'ඈ'], type: 'char' },
        { id: 'w3', label: 'ැ', secondary: 'ෑ', longPress: ['ෑ', 'ඇ', 'ඈ'], type: 'char' },
        { id: 'w4', label: 'ර', secondary: 'ඍ', longPress: ['ඍ', '්‍ර'], type: 'char' },
        { id: 'w5', label: 'එ', secondary: 'ඒ', longPress: ['ඒ', 'ඓ'], type: 'char' },
        { id: 'w6', label: 'හ', secondary: 'ඟ', longPress: ['ඟ'], type: 'char' },
        { id: 'w7', label: 'ම', secondary: 'ඹ', longPress: ['ඹ'], type: 'char' },
        { id: 'w8', label: 'ස', secondary: 'ශ', longPress: ['ශ', 'ෂ'], type: 'char' },
        { id: 'w9', label: 'ද', secondary: 'ධ', longPress: ['ධ', 'ඳ'], type: 'char' },
        { id: 'w10', label: 'ච', secondary: 'ඡ', longPress: ['ඡ'], type: 'char' },
      ]);
      rows.push([
        { id: 'w11', label: '්', secondary: 'ං', longPress: ['ං', 'ඃ'], type: 'char' },
        { id: 'w12', label: 'ි', secondary: 'ී', longPress: ['ී', 'ඉ', 'ඊ'], type: 'char' },
        { id: 'w13', label: 'ල', secondary: 'ළ', longPress: ['ළ'], type: 'char' },
        { id: 'w14', label: 'ෙ', secondary: 'ේ', longPress: ['ේ', 'ෛ'], type: 'char' },
        { id: 'w15', label: 'ා', secondary: 'ෝ', longPress: ['ා', 'ෝ'], type: 'char' },
        { id: 'w16', label: 'ත', secondary: 'ථ', longPress: ['ථ'], type: 'char' },
        { id: 'w17', label: 'න', secondary: 'ණ', longPress: ['ණ', 'ඤ'], type: 'char' },
        { id: 'w18', label: 'ක', secondary: 'ඛ', longPress: ['ඛ'], type: 'char' },
        { id: 'w19', label: 'ප', secondary: 'ඵ', longPress: ['ඵ'], type: 'char' },
        { id: 'w20', label: 'බ', secondary: 'භ', longPress: ['භ'], type: 'char' },
      ]);
      rows.push([
        { id: 'shift', label: '⇧', weight: 1.4, type: 'shift' },
        { id: 'w21', label: 'ං', secondary: 'ඃ', longPress: ['ඃ'], type: 'char' },
        { id: 'w22', label: 'ජ', secondary: 'ඣ', longPress: ['ඣ', 'ඦ'], type: 'char' },
        { id: 'w23', label: 'ඩ', secondary: 'ඪ', longPress: ['ඪ', 'ඬ'], type: 'char' },
        { id: 'w24', label: 'ඉ', secondary: 'ඊ', longPress: ['ඊ'], type: 'char' },
        { id: 'w25', label: 'ට', secondary: 'ඨ', longPress: ['ඨ'], type: 'char' },
        { id: 'w26', label: 'ව', secondary: 'ඌ', longPress: ['ඌ'], type: 'char' },
        { id: 'w27', label: 'ය', secondary: '්‍ය', longPress: ['්‍ය'], type: 'char' },
        { id: 'bksp', label: '⌫', weight: 1.4, type: 'backspace' },
      ]);
    } else {
      rows.push([
        { id: 'ws1', label: 'ූ', type: 'char' },
        { id: 'ws2', label: 'ආ', longPress: ['ඇ', 'ඈ'], type: 'char' },
        { id: 'ws3', label: 'ෑ', type: 'char' },
        { id: 'ws4', label: 'ඍ', type: 'char' },
        { id: 'ws5', label: 'ඒ', type: 'char' },
        { id: 'ws6', label: 'ඟ', type: 'char' },
        { id: 'ws7', label: 'ඹ', type: 'char' },
        { id: 'ws8', label: 'ශ', longPress: ['ෂ'], type: 'char' },
        { id: 'ws9', label: 'ධ', type: 'char' },
        { id: 'ws10', label: 'ඡ', type: 'char' },
      ]);
      rows.push([
        { id: 'ws11', label: 'ඃ', type: 'char' },
        { id: 'ws12', label: 'ී', type: 'char' },
        { id: 'ws13', label: 'ළ', type: 'char' },
        { id: 'ws14', label: 'ේ', type: 'char' },
        { id: 'ws15', label: 'ෝ', type: 'char' },
        { id: 'ws16', label: 'ථ', type: 'char' },
        { id: 'ws17', label: 'ණ', type: 'char' },
        { id: 'ws18', label: 'ඛ', type: 'char' },
        { id: 'ws19', label: 'ඵ', type: 'char' },
        { id: 'ws20', label: 'භ', type: 'char' },
      ]);
      rows.push([
        { id: 'shift', label: '⇧', weight: 1.4, type: 'shift' },
        { id: 'ws21', label: 'ග', longPress: ['ඝ'], type: 'char' },
        { id: 'ws22', label: 'ඣ', type: 'char' },
        { id: 'ws23', label: 'ඪ', type: 'char' },
        { id: 'ws24', label: 'ඔ', longPress: ['ඕ', 'ඖ'], type: 'char' },
        { id: 'ws25', label: 'ඨ', type: 'char' },
        { id: 'ws26', label: 'ෂ', type: 'char' },
        { id: 'ws27', label: 'ෆ', type: 'char' },
        { id: 'bksp', label: '⌫', weight: 1.4, type: 'backspace' },
      ]);
    }
  } else {
    const isSinglish = mode === 'SINGLISH';
    const c = (ch: string, si: string, lp: string[]): KeyDef => ({
      id: ch,
      label: shifted ? ch.toUpperCase() : ch,
      secondary: isSinglish ? si : undefined,
      longPress: lp,
      type: 'char',
    });

    rows.push([
      c('q', 'අ', ['1', 'අ', 'ආ']),
      c('w', 'ව', ['2', 'ව', 'ව්']),
      c('e', 'එ', ['3', 'එ', 'ඒ', 'ඓ']),
      c('r', 'ර', ['4', 'ර', 'ඍ', '්‍ර']),
      c('t', 'ත', ['5', 'ත', 'ට', 'ථ']),
      c('y', 'ය', ['6', 'ය', '්‍ය']),
      c('u', 'උ', ['7', 'උ', 'ඌ']),
      c('i', 'ඉ', ['8', 'ඉ', 'ඊ']),
      c('o', 'ඔ', ['9', 'ඔ', 'ඕ', 'ඖ']),
      c('p', 'ප', ['0', 'ප', 'ඵ']),
    ]);

    rows.push([
      c('a', 'අ', ['අ', 'ආ', 'ඇ', 'ඈ']),
      c('s', 'ස', ['ස', 'ශ', 'ෂ']),
      c('d', 'ද', ['ද', 'ඩ', 'ධ', 'ඳ']),
      c('f', 'ෆ', ['ෆ']),
      c('g', 'ග', ['ග', 'ඝ', 'ඟ']),
      c('h', 'හ', ['හ', 'ං', 'ඃ']),
      c('j', 'ජ', ['ජ', 'ඣ', 'ඦ']),
      c('k', 'ක', ['ක', 'ඛ']),
      c('l', 'ල', ['ල', 'ළ']),
    ]);

    rows.push([
      { id: 'shift', label: '⇧', weight: 1.4, type: 'shift' },
      c('z', 'ස', ['ස', 'ඳ']),
      c('x', 'ක්ෂ', ['ක්ෂ']),
      c('c', 'ච', ['ච', 'ඡ']),
      c('v', 'ව', ['ව']),
      c('b', 'බ', ['බ', 'භ', 'ඹ']),
      c('n', 'න', ['න', 'ණ', 'ඤ']),
      c('m', 'ම', ['ම', 'ඹ']),
      { id: 'bksp', label: '⌫', weight: 1.4, type: 'backspace' },
    ]);
  }

  rows.push([
    { id: 'sym', label: '123', weight: 1.4, type: 'symbols' },
    {
      id: 'lang',
      label: mode === 'SINGLISH' ? 'සිං' : mode === 'WIJESEKARA' ? 'විජේ' : 'EN',
      weight: 1.3,
      type: 'lang',
    },
    { id: 'space', label: 'Osthar Keyboard', weight: 4.5, type: 'space' },
    { id: '.', label: '.', longPress: [',', '?', '!', '෴', '@'], weight: 1.0, type: 'char' },
    { id: 'enter', label: '➔', weight: 1.8, type: 'enter' },
  ]);

  return rows;
}
