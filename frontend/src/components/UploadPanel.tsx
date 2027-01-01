/**
 * @author Kumar.Kunal
 * File: UploadPanel.tsx
 * Project: ClearPact
 * Year: 2027
 */
import { useRef, useState } from 'react';
import {
  ArrowRight,
  FileCode2,
  FileText,
  Lock,
  Sparkles,
  UploadCloud,
} from 'lucide-react';
import type { SampleContract } from '../types/audit';

interface UploadPanelProps {
  samples: SampleContract[];
  isLoading: boolean;
  onAuditPdf: (file: File) => void;
  onAuditText: (name: string, text: string) => void;
  onAuditSample: (sampleId: string) => void;
}

export function UploadPanel({
  samples,
  isLoading,
  onAuditPdf,
  onAuditText,
  onAuditSample,
}: UploadPanelProps) {
  const [mode, setMode] = useState<'pdf' | 'text'>('pdf');
  const [contractName, setContractName] = useState('Vendor Service Agreement');
  const [contractText, setContractText] = useState('');
  const [isDragging, setIsDragging] = useState(false);
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  const handleFileSelected = (file: File | undefined) => {
    if (!file || isLoading) {
      return;
    }
    onAuditPdf(file);
  };

  const handleTextSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!contractName.trim() || contractText.trim().length < 50 || isLoading) {
      return;
    }
    onAuditText(contractName.trim(), contractText.trim());
  };

  return (
    <section className="grid gap-6 lg:grid-cols-12">
      {/* Left: Primary Upload / Paste Studio */}
      <div className="flex flex-col rounded-2xl border border-slate-200/90 bg-white p-6 shadow-sm lg:col-span-7">
        <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
          <div>
            <h2 className="text-base font-semibold text-slate-900">Upload Agreement for Audit</h2>
            <p className="mt-0.5 text-sm text-slate-500">
              Detect auto-renewal traps, liability caps, and unilateral pricing before you sign.
            </p>
          </div>

          <div className="inline-flex rounded-xl border border-slate-200 bg-slate-100/80 p-1">
            <button
              type="button"
              onClick={() => setMode('pdf')}
              className={`flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-semibold transition ${
                mode === 'pdf'
                  ? 'bg-white text-slate-900 shadow-sm'
                  : 'text-slate-600 hover:text-slate-900'
              }`}
            >
              <UploadCloud className="h-3.5 w-3.5" />
              Upload PDF
            </button>
            <button
              type="button"
              onClick={() => setMode('text')}
              className={`flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-semibold transition ${
                mode === 'text'
                  ? 'bg-white text-slate-900 shadow-sm'
                  : 'text-slate-600 hover:text-slate-900'
              }`}
            >
              <FileCode2 className="h-3.5 w-3.5" />
              Paste Clauses
            </button>
          </div>
        </div>

        {mode === 'pdf' ? (
          <div
            onDragOver={(e) => {
              e.preventDefault();
              setIsDragging(true);
            }}
            onDragLeave={() => setIsDragging(false)}
            onDrop={(e) => {
              e.preventDefault();
              setIsDragging(false);
              handleFileSelected(e.dataTransfer.files?.[0]);
            }}
            onClick={() => !isLoading && fileInputRef.current?.click()}
            className={`group flex flex-1 cursor-pointer flex-col items-center justify-center rounded-xl border-2 border-dashed px-6 py-12 text-center transition ${
              isDragging
                ? 'border-indigo-500 bg-indigo-50/70'
                : 'border-slate-300 bg-slate-50/70 hover:border-indigo-400 hover:bg-indigo-50/30'
            } ${isLoading ? 'pointer-events-none opacity-60' : ''}`}
          >
            <input
              ref={fileInputRef}
              type="file"
              accept=".pdf,application/pdf"
              className="hidden"
              onChange={(e) => handleFileSelected(e.target.files?.[0])}
            />
            <div className="mb-4 flex h-12 w-12 items-center justify-center rounded-xl border border-slate-200 bg-white text-indigo-600 shadow-sm transition group-hover:scale-105 group-hover:border-indigo-200">
              <FileText className="h-6 w-6" />
            </div>
            <p className="text-sm font-semibold text-slate-800">
              Drop a contract PDF here, or{' '}
              <span className="text-indigo-600 underline decoration-indigo-300 underline-offset-2">
                choose a file
              </span>
            </p>
            <p className="mt-1.5 text-xs text-slate-500">
              Selectable-text PDF up to 10 MB • MSAs, SaaS Terms, NDAs, and Commercial Leases
            </p>
            <div className="mt-5 inline-flex items-center gap-1.5 rounded-full border border-slate-200 bg-white px-3 py-1 text-[11px] font-medium text-slate-600 shadow-2xs">
              <Lock className="h-3 w-3 text-emerald-600" />
              Processed via your configured ClearPact engine
            </div>
          </div>
        ) : (
          <form onSubmit={handleTextSubmit} className="flex flex-1 flex-col space-y-3.5">
            <div>
              <label
                htmlFor="contractName"
                className="mb-1.5 block text-xs font-semibold text-slate-700"
              >
                Agreement Title
              </label>
              <input
                id="contractName"
                type="text"
                value={contractName}
                onChange={(e) => setContractName(e.target.value)}
                maxLength={200}
                required
                className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm text-slate-900 placeholder-slate-400 shadow-2xs focus:border-indigo-500 focus:ring-2 focus:ring-indigo-500/15 focus:outline-none"
              />
            </div>
            <div className="flex-1">
              <label
                htmlFor="contractText"
                className="mb-1.5 block text-xs font-semibold text-slate-700"
              >
                Contract Clauses (minimum 50 characters)
              </label>
              <textarea
                id="contractText"
                rows={7}
                value={contractText}
                onChange={(e) => setContractText(e.target.value)}
                placeholder="Paste numbered sections or clauses from a vendor agreement, NDA, or commercial lease..."
                required
                className="w-full rounded-xl border border-slate-300 bg-white p-3.5 text-sm leading-relaxed text-slate-900 placeholder-slate-400 shadow-2xs focus:border-indigo-500 focus:ring-2 focus:ring-indigo-500/15 focus:outline-none"
              />
            </div>
            <div className="flex items-center justify-between pt-1">
              <span className="text-xs text-slate-500">
                {contractText.trim().length} characters
              </span>
              <button
                type="submit"
                disabled={isLoading || contractText.trim().length < 50}
                className="inline-flex items-center gap-2 rounded-xl bg-slate-900 px-4 py-2.5 text-xs font-semibold text-white shadow-sm transition hover:bg-indigo-600 disabled:cursor-not-allowed disabled:opacity-45"
              >
                <Sparkles className="h-3.5 w-3.5" />
                Run Compliance Audit
              </button>
            </div>
          </form>
        )}
      </div>

      {/* Right: 1-Click Sample Contracts */}
      <div className="flex flex-col rounded-2xl border border-slate-200/90 bg-white p-6 shadow-sm lg:col-span-5">
        <div className="mb-4 flex items-center justify-between">
          <div>
            <h2 className="text-base font-semibold text-slate-900">Instant Sample Audits</h2>
            <p className="mt-0.5 text-xs text-slate-500">
              Test ClearPact on realistic B2B agreements with embedded traps.
            </p>
          </div>
          <span className="inline-flex items-center gap-1 rounded-full bg-amber-50 px-2.5 py-1 text-[11px] font-semibold text-amber-700 ring-1 ring-amber-200/80">
            <Sparkles className="h-3 w-3" />
            1-Click Demo
          </span>
        </div>

        <div className="flex flex-1 flex-col gap-3">
          {samples.length === 0 ? (
            <div className="flex flex-1 items-center justify-center rounded-xl border border-dashed border-slate-200 bg-slate-50 p-6 text-center text-xs text-slate-500">
              Start the ClearPact backend on port 8080 to load sample contracts.
            </div>
          ) : (
            samples.map((sample) => (
              <button
                key={sample.id}
                type="button"
                disabled={isLoading}
                onClick={() => onAuditSample(sample.id)}
                className="group flex flex-1 flex-col justify-between rounded-xl border border-slate-200 bg-slate-50/70 p-4 text-left transition hover:border-indigo-300 hover:bg-white hover:shadow-md disabled:cursor-not-allowed disabled:opacity-50"
              >
                <div>
                  <div className="mb-2 flex items-center justify-between gap-2">
                    <span className="rounded-md bg-indigo-50 px-2 py-0.5 text-[11px] font-semibold text-indigo-700 ring-1 ring-indigo-200/70">
                      {sample.category}
                    </span>
                    <ArrowRight className="h-4 w-4 text-slate-400 transition group-hover:translate-x-0.5 group-hover:text-indigo-600" />
                  </div>
                  <h3 className="text-sm font-semibold text-slate-900 group-hover:text-indigo-700">
                    {sample.title}
                  </h3>
                  <p className="mt-1 text-xs leading-relaxed text-slate-600">
                    {sample.description}
                  </p>
                </div>
                <div className="mt-3 text-[11px] font-semibold text-indigo-600">
                  Run full clause audit →
                </div>
              </button>
            ))
          )}
        </div>
      </div>
    </section>
  );
}
