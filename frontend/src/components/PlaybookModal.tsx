/**
 * @author Kumar.Kunal
 * File: PlaybookModal.tsx
 * Project: ClearPact
 * Year: 2027
 */
import { BookOpen, X } from 'lucide-react';
import type { PolicyRule } from '../types/audit';

interface PlaybookModalProps {
  isOpen: boolean;
  rules: PolicyRule[];
  onClose: () => void;
}

export function PlaybookModal({ isOpen, rules, onClose }: PlaybookModalProps) {
  if (!isOpen) {
    return null;
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/45 p-4 backdrop-blur-xs">
      <div className="flex max-h-[85vh] w-full max-w-3xl flex-col rounded-2xl border border-slate-200 bg-white shadow-2xl">
        <div className="flex items-center justify-between border-b border-slate-200 px-6 py-4">
          <div className="flex items-center gap-2.5">
            <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-indigo-50 text-indigo-600">
              <BookOpen className="h-4 w-4" />
            </div>
            <div>
              <h2 className="text-base font-bold text-slate-900">
                Compliance Risk Playbook ({rules.length} Active Rules)
              </h2>
              <p className="text-xs text-slate-500">
                Every contract clause is evaluated against these deterministic commercial risk rules.
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="rounded-lg p-1.5 text-slate-400 transition hover:bg-slate-100 hover:text-slate-700"
          >
            <X className="h-4 w-4" />
          </button>
        </div>

        <div className="flex-1 space-y-3 overflow-y-auto bg-slate-50/60 p-6">
          {rules.map((rule) => (
            <div
              key={rule.ruleId}
              className="rounded-xl border border-slate-200 bg-white p-4 shadow-2xs"
            >
              <div className="mb-1.5 flex flex-wrap items-center justify-between gap-2">
                <span className="text-sm font-semibold text-slate-900">
                  <span className="mr-1.5 font-mono text-xs text-indigo-600">{rule.ruleId}</span>
                  {rule.title}
                </span>
                <span className="rounded-full bg-slate-100 px-2.5 py-0.5 text-[11px] font-semibold text-slate-700">
                  {rule.category} • {rule.defaultSeverity}
                </span>
              </div>
              <p className="text-xs leading-relaxed text-slate-600">{rule.guidance}</p>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
