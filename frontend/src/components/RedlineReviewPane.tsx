/**
 * @author Kumar.Kunal
 * File: RedlineReviewPane.tsx
 * Project: ClearPact
 * Year: 2027
 */
import { useState } from 'react';
import {
  Check,
  CheckCircle2,
  Copy,
  RotateCcw,
  ShieldAlert,
  Sparkles,
  XCircle,
} from 'lucide-react';
import type { ClauseAuditFinding, ReviewDecision, RiskLevel } from '../types/audit';

interface RedlineReviewPaneProps {
  clause: ClauseAuditFinding | null;
  decision: ReviewDecision;
  onDecisionChange: (clauseId: string, decision: ReviewDecision) => void;
}

const headerBadgeStyles: Record<RiskLevel, string> = {
  HIGH: 'bg-rose-50 text-rose-700 ring-rose-200',
  MEDIUM: 'bg-amber-50 text-amber-700 ring-amber-200',
  LOW: 'bg-sky-50 text-sky-700 ring-sky-200',
  NONE: 'bg-emerald-50 text-emerald-700 ring-emerald-200',
};

export function RedlineReviewPane({
  clause,
  decision,
  onDecisionChange,
}: RedlineReviewPaneProps) {
  const [copied, setCopied] = useState(false);

  if (!clause) {
    return (
      <div className="flex h-[700px] items-center justify-center rounded-2xl border border-slate-200/90 bg-white p-8 text-center text-sm text-slate-500 shadow-sm">
        Select a clause on the left to inspect its compliance analysis and suggested redline.
      </div>
    );
  }

  const handleCopyRedline = async () => {
    try {
      await navigator.clipboard.writeText(clause.suggestedRedline);
      setCopied(true);
      window.setTimeout(() => setCopied(false), 1800);
    } catch {
      // Clipboard unavailable in insecure contexts
    }
  };

  return (
    <div className="flex h-[700px] flex-col rounded-2xl border border-slate-200/90 bg-white shadow-sm">
      <div className="flex flex-wrap items-center justify-between gap-2 border-b border-slate-200 px-5 py-4">
        <div>
          <div className="flex items-center gap-2">
            <span className="rounded bg-slate-100 px-1.5 py-0.5 font-mono text-[11px] font-semibold text-slate-600">
              {clause.clauseId}
            </span>
            <span className="text-xs text-slate-500">Page {clause.pageNumber}</span>
            {clause.auditStatus === 'FALLBACK_MANUAL_REVIEW' && (
              <span className="rounded-full bg-amber-50 px-2 py-0.5 text-[10px] font-semibold text-amber-700 ring-1 ring-amber-200">
                Manual Review Fallback
              </span>
            )}
          </div>
          <h3 className="mt-1 text-sm font-bold text-slate-900">{clause.heading}</h3>
        </div>

        <span
          className={`rounded-full px-3 py-1 text-xs font-semibold ring-1 ${headerBadgeStyles[clause.riskLevel]}`}
        >
          {clause.riskLevel} RISK • {clause.riskScore}/100
        </span>
      </div>

      <div className="flex-1 space-y-4 overflow-y-auto p-5">
        <div className="rounded-xl border border-slate-200 bg-slate-50/80 p-4">
          <div className="mb-2 flex flex-wrap items-center justify-between gap-2">
            <span className="inline-flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wider text-slate-700">
              <ShieldAlert className="h-3.5 w-3.5 text-indigo-600" />
              Plain-English Risk Analysis
            </span>
            <span className="rounded-md bg-white px-2 py-0.5 font-mono text-[11px] font-medium text-slate-700 ring-1 ring-slate-200">
              {clause.category} • {clause.policyRuleId}
            </span>
          </div>
          <p className="text-sm leading-relaxed text-slate-700">{clause.explanation}</p>
        </div>

        <div className="space-y-3">
          <div className="rounded-xl border border-rose-200/80 bg-rose-50/40 p-4">
            <div className="mb-2 text-xs font-semibold uppercase tracking-wider text-rose-700">
              Original Contract Language
            </div>
            <p className="whitespace-pre-wrap text-xs leading-relaxed text-slate-800">
              {clause.originalText}
            </p>
          </div>

          <div className="rounded-xl border border-emerald-200/90 bg-emerald-50/45 p-4">
            <div className="mb-2 flex items-center justify-between gap-2">
              <span className="inline-flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wider text-emerald-800">
                <Sparkles className="h-3.5 w-3.5 text-emerald-600" />
                Proposed Balanced Redline
              </span>
              <button
                type="button"
                onClick={handleCopyRedline}
                className="inline-flex items-center gap-1 rounded-lg border border-emerald-300 bg-white px-2.5 py-1 text-[11px] font-semibold text-emerald-700 shadow-2xs transition hover:bg-emerald-50"
              >
                {copied ? <Check className="h-3 w-3" /> : <Copy className="h-3 w-3" />}
                {copied ? 'Copied' : 'Copy Redline'}
              </button>
            </div>
            <p className="whitespace-pre-wrap text-xs leading-relaxed text-slate-900">
              {clause.suggestedRedline}
            </p>
          </div>
        </div>
      </div>

      <div className="flex flex-wrap items-center justify-between gap-2 border-t border-slate-200 bg-slate-50 px-5 py-3.5">
        <span className="text-xs text-slate-500">
          Review Status:{' '}
          <strong className="font-semibold text-slate-900">{decision}</strong>
        </span>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={() => onDecisionChange(clause.clauseId, 'ACCEPTED')}
            className={`inline-flex items-center gap-1.5 rounded-xl px-3.5 py-2 text-xs font-semibold transition ${
              decision === 'ACCEPTED'
                ? 'bg-emerald-600 text-white shadow-sm'
                : 'border border-emerald-300 bg-white text-emerald-700 hover:bg-emerald-50'
            }`}
          >
            <CheckCircle2 className="h-3.5 w-3.5" />
            Accept Redline
          </button>

          <button
            type="button"
            onClick={() => onDecisionChange(clause.clauseId, 'REJECTED')}
            className={`inline-flex items-center gap-1.5 rounded-xl px-3.5 py-2 text-xs font-semibold transition ${
              decision === 'REJECTED'
                ? 'bg-slate-700 text-white shadow-sm'
                : 'border border-slate-300 bg-white text-slate-700 hover:bg-slate-100'
            }`}
          >
            <XCircle className="h-3.5 w-3.5" />
            Dismiss
          </button>

          {decision !== 'PENDING' && (
            <button
              type="button"
              onClick={() => onDecisionChange(clause.clauseId, 'PENDING')}
              className="inline-flex items-center gap-1 rounded-xl border border-slate-200 bg-white px-2.5 py-2 text-xs font-medium text-slate-500 hover:text-slate-900"
            >
              <RotateCcw className="h-3.5 w-3.5" />
              Reset
            </button>
          )}
        </div>
      </div>
    </div>
  );
}
