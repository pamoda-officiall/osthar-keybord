import React, { useMemo, useState } from 'react';
import JSZip from 'jszip';
import { Check, Copy, Download, FileCode2, FolderOpen, Search } from 'lucide-react';

// Load all real Android Studio project files bundled in /android-project/
const rawFiles = import.meta.glob('/android-project/**/*', {
  query: '?raw',
  import: 'default',
  eager: true,
}) as Record<string, string>;

export async function downloadAndroidProjectZip(): Promise<void> {
  const zip = new JSZip();
  const root = zip.folder('OstharKeyboard-Android');
  if (!root) return;

  for (const [fullPath, content] of Object.entries(rawFiles)) {
    const cleanPath = fullPath.replace(/^\/android-project\//, '');
    root.file(cleanPath, content);
  }

  const blob = await zip.generateAsync({ type: 'blob' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = 'OstharKeyboard-Android-Studio.zip';
  document.body.appendChild(a);
  a.click();
  a.remove();
  URL.revokeObjectURL(url);
}

export const AndroidSourceExplorer: React.FC = () => {
  const entries = useMemo(() => {
    return Object.keys(rawFiles)
      .map((fullPath) => ({
        fullPath,
        relativePath: fullPath.replace(/^\/android-project\//, ''),
        content: rawFiles[fullPath],
      }))
      .sort((a, b) => a.relativePath.localeCompare(b.relativePath));
  }, []);

  const [query, setQuery] = useState('');
  const [selectedPath, setSelectedPath] = useState<string>(
    () =>
      entries.find((e) => e.relativePath.endsWith('OstharIME.kt'))?.relativePath ??
      entries[0]?.relativePath ??
      ''
  );
  const [copied, setCopied] = useState(false);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return entries;
    return entries.filter((e) => e.relativePath.toLowerCase().includes(q));
  }, [entries, query]);

  const activeFile = useMemo(
    () => entries.find((e) => e.relativePath === selectedPath) ?? filtered[0],
    [entries, selectedPath, filtered]
  );

  const handleCopy = async () => {
    if (!activeFile) return;
    await navigator.clipboard.writeText(activeFile.content);
    setCopied(true);
    window.setTimeout(() => setCopied(false), 1800);
  };

  return (
    <div className="rounded-xl border border-stone-200 bg-white overflow-hidden">
      {/* Header Toolbar */}
      <div className="flex flex-wrap items-center justify-between gap-4 border-b border-stone-200 px-5 py-3.5">
        <div className="flex items-center gap-3">
          <FolderOpen className="h-4 w-4 text-emerald-600" />
          <span className="text-sm font-semibold text-stone-900">
            Android Studio Project ({entries.length} files · Kotlin + XML · Min SDK 24 / Target SDK 34)
          </span>
        </div>

        <div className="flex items-center gap-2">
          <div className="flex items-center gap-2 rounded-lg border border-stone-200 bg-stone-50 px-3 py-1.5">
            <Search className="h-3.5 w-3.5 text-stone-400" />
            <input
              type="text"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              placeholder="Filter files..."
              className="w-40 bg-transparent text-xs text-stone-800 outline-none placeholder:text-stone-400"
            />
          </div>
          <button
            type="button"
            onClick={() => downloadAndroidProjectZip()}
            className="flex items-center gap-1.5 rounded-lg bg-emerald-600 px-3.5 py-2 text-xs font-semibold text-white hover:bg-emerald-700 transition-colors cursor-pointer whitespace-nowrap shrink-0"
          >
            <Download className="h-3.5 w-3.5" />
            Download ZIP
          </button>
        </div>
      </div>

      {/* Split File Tree + Code Viewer */}
      <div className="grid grid-cols-1 lg:grid-cols-12">
        <div className="max-h-[560px] overflow-y-auto border-b border-stone-200 bg-stone-50/70 p-2 lg:col-span-4 lg:border-b-0 lg:border-r">
          {filtered.map((file) => {
            const active = file.relativePath === activeFile?.relativePath;
            return (
              <button
                key={file.relativePath}
                type="button"
                onClick={() => setSelectedPath(file.relativePath)}
                className={`flex w-full items-center gap-2 rounded-lg px-2.5 py-1.5 text-left text-xs font-code transition-colors cursor-pointer ${
                  active ? 'bg-emerald-600 text-white' : 'text-stone-700 hover:bg-stone-200/60'
                }`}
              >
                <FileCode2 className="h-3.5 w-3.5 shrink-0 opacity-75" />
                <span className="truncate">{file.relativePath}</span>
              </button>
            );
          })}
        </div>

        <div className="flex flex-col lg:col-span-8">
          {activeFile ? (
            <>
              <div className="flex items-center justify-between border-b border-stone-200 bg-stone-900 px-4 py-2.5 text-xs text-stone-300">
                <span className="font-code truncate">{activeFile.relativePath}</span>
                <button
                  type="button"
                  onClick={handleCopy}
                  className="flex items-center gap-1.5 rounded-md border border-stone-700 px-2.5 py-1 text-[11px] font-medium text-stone-200 hover:bg-stone-800 cursor-pointer shrink-0"
                >
                  {copied ? <Check className="h-3 w-3 text-emerald-400" /> : <Copy className="h-3 w-3" />}
                  {copied ? 'Copied' : 'Copy'}
                </button>
              </div>
              <pre className="max-h-[516px] overflow-auto bg-stone-950 p-4 text-[12px] leading-relaxed text-stone-100 font-code">
                <code>{activeFile.content}</code>
              </pre>
            </>
          ) : (
            <div className="flex h-64 items-center justify-center text-sm text-stone-500">
              No matching files found.
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
