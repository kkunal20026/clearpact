/**
 * @author Kumar.Kunal
 * File: RiskSummaryBar.tsx
 * Project: ClearPact
 * Year: 2027
 */
import {
  AlertTriangle,
  CheckCircle2,
  Clock,
  Download,
  FilePlus2,
  ShieldAlert,
} from 'lucide-react';
import type { AuditResponse, ReviewDecision, RiskLevel } from '../types/audit';

interface RiskSummaryBarProps {
  audit: AuditResponse;
  decisions: Record<string, ReviewDecision>;
  onExportRedlines: () => void;
  onResetAudit: () => void;
}

const ringStrokeColor: Record<RiskLevel, string> = {
  HIGH: '#e11d48',
  MEDIUM: '#d97706',
  LOW: '#0284c7',
  NONE: '#059669',
};

const levelPillStyles: Record<RiskLevel, string> = {
  HIGH: 'bg-rose-50 text-rose-700 ring-rose-200',
  MEDIUM: 'bg-amber-50 text-amber-700 ring-amber-200',
  LOW: 'bg-sky-50 text-sky-700 ring-sky-200',
  NONE: 'bg-emerald-50 text-emerald-700 ring-emerald-200',
};

export function RiskSummaryBar({
  audit,
  decisions,
  onExportRedlines,
  onResetAudit,
}: RiskSummaryBarProps) {
  const { summary } = audit;
  const acceptedCount = Object.values(decisions).filter((d) => d === 'ACCEPTED').length;
  const radius = 26;
  const circumference = 2 * Math.PI * radius;
  const dashOffset = circumference - (summary.overallRiskScore / 100) * circumference;

  return (
    <section className="rounded-2xl border border-slate-200/90 bg-white p-5 shadow-sm">
      <div className="flex flex-wrap items-center justify-between gap-5">
        <div className="flex items-center gap-4">
          <div className="relative flex h-16 w-16 shrink-0 items-center justify-center">
            <svg className="h-16 w-16 -rotate-90" viewBox="0 0 64 64">
              <circle
                cx="32"
                cy="32"
                r={radius}
                fill="none"
                stroke="#e2e8f0"
                strokeWidth="5"
              />
              <circle
                cx="32"
                cy="32"
                r={radius}
                fill="none"
                stroke={ringStrokeColor[summary.overallRiskLevel]}
                strokeWidth="5"
                strokeLinecap="round"
                strokeDasharray={circumference}
                strokeDashoffset={dashOffset}
              />
            </svg>
            <div className="absolute flex flex-col items-center">
              <span className="text-lg font-bold leading-none text-slate-900">
                {summary.overallRiskScore}
              </span>
              <span className="text-[9px] font-semibold uppercase tracking-wider text-slate-500">
                Risk
              </span>
            </div>
          </div>

          <div>
            <div className="flex flex-wrap items-center gap-2">
              <h2 className="text-base font-bold text-slate-900">{audit.documentName}</h2>
              <span
                className={`rounded-full px-2.5 py-0.5 text-[11px] font-semibold ring-1 ${levelPillStyles[summary.overallRiskLevel]}`}
              >
                {summary.overallRiskLevel} RISK
              </span>
            </div>
            <div className="mt-1 flex flex-wrap items-center gap-2.5 text-xs text-slate-500">
              <span>{audit.pageCount} page(s)</span>
              <span>•</span>
              <span>{summary.totalClauses} clauses analyzed</span>
              <span>•</span>
              <span className="inline-flex items-center gap-1">
                <Clock className="h-3.5 w-3.5" />
                {(audit.processingTimeMs / 1000).toFixed(1)}s
              </span>
              <span>•</span>
              <span className="font-medium uppercase text-slate-700">{audit.provider}</span>
            </div>
          </div>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <div className="flex items-center gap-1.5 rounded-lg bg-rose-50 px-3 py-1.5 text-xs font-semibold text-rose-700 ring-1 ring-rose-200/80">
            <ShieldAlert className="h-3.5 w-3.5" />
            High {summary.highRiskCount}
          </div>
          <div className="flex items-center gap-1.5 rounded-lg bg-amber-50 px-3 py-1.5 text-xs font-semibold text-amber-700 ring-1 ring-amber-200/80">
            <AlertTriangle className="h-3.5 w-3.5" />
            Medium {summary.mediumRiskCount}
          </div>
          <div className="flex items-center gap-1.5 rounded-lg bg-sky-50 px-3 py-1.5 text-xs font-semibold text-sky-700 ring-1 ring-sky-200/80">
            Low {summary.lowRiskCount}
          </div>
          <div className="flex items-center gap-1.5 rounded-lg bg-emerald-50 px-3 py-1.5 text-xs font-semibold text-emerald-700 ring-1 ring-emerald-200/80">
            <CheckCircle2 className="h-3.5 w-3.5" />
            Clean {summary.cleanCount}
          </div>

          <div className="ml-1 flex items-center gap-2 border-l border-slate-200 pl-3">
            <button
              type="button"
              onClick={onExportRedlines}
              className="inline-flex items-center gap-1.5 rounded-xl bg-slate-900 px-3.5 py-2 text-xs font-semibold text-white shadow-sm transition hover:bg-indigo-600"
            >
              <Download className="h-3.5 w-3.5" />
              Export Report ({acceptedCount})
            </button>
            <button
              type="button"
              onClick={onResetAudit}
              className="inline-flex items-center gap-1.5 rounded-xl border border-slate-300 bg-white px-3 py-2 text-xs font-semibold text-slate-700 transition hover:bg-slate-50"
            >
              <FilePlus2 className="h-3.5 w-3.5" />
              New Audit
            </button>
          </div>
        </div>
      </div>

      {summary.missingMandatoryCategories.length > 0 && (
        <div className="mt-4 flex flex-wrap items-center gap-2 rounded-xl border border-amber-200 bg-amber-50/80 px-4 py-2.5 text-xs text-amber-900">
          <AlertTriangle className="h-4 w-4 shrink-0 text-amber-600" />
          <span className="font-semibold">Missing Mandatory Protections:</span>
          <span>{summary.missingMandatoryCategories.join(', ')}</span>
        </div>
      )}
    </section>
  );
}
