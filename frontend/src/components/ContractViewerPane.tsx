/**
 * @author Kumar.Kunal
 * File: ContractViewerPane.tsx
 * Project: ClearPact
 * Year: 2027
 */
import { useState } from 'react';
import { CheckCircle2, Search, XCircle } from 'lucide-react';
import type { ClauseAuditFinding, ReviewDecision, RiskLevel } from '../types/audit';

interface ContractViewerPaneProps {
  findings: ClauseAuditFinding[];
  selectedClauseId: string | null;
  activeFilter: RiskLevel | 'ALL';
  decisions: Record<string, ReviewDecision>;
  onSelectClause: (clauseId: string) => void;
  onFilterChange: (filter: RiskLevel | 'ALL') => void;
}

const leftRailStyles: Record<RiskLevel, string> = {
  HIGH: 'border-l-rose-500',
  MEDIUM: 'border-l-amber-500',
  LOW: 'border-l-sky-500',
  NONE: 'border-l-emerald-500',
};

const pillStyles: Record<RiskLevel, string> = {
  HIGH: 'bg-rose-50 text-rose-700 ring-rose-200',
  MEDIUM: 'bg-amber-50 text-amber-700 ring-amber-200',
  LOW: 'bg-sky-50 text-sky-700 ring-sky-200',
  NONE: 'bg-emerald-50 text-emerald-700 ring-emerald-200',
};

const filterOptions: Array<RiskLevel | 'ALL'> = ['ALL', 'HIGH', 'MEDIUM', 'LOW', 'NONE'];

export function ContractViewerPane({
  findings,
  selectedClauseId,
  activeFilter,
  decisions,
  onSelectClause,
  onFilterChange,
}: ContractViewerPaneProps) {
  const [searchQuery, setSearchQuery] = useState('');

  const filtered = findings.filter((item) => {
    const matchesLevel = activeFilter === 'ALL' || item.riskLevel === activeFilter;
    const query = searchQuery.trim().toLowerCase();
    const matchesQuery =
      query.length === 0 ||
      item.heading.toLowerCase().includes(query) ||
      item.originalText.toLowerCase().includes(query) ||
      item.category.toLowerCase().includes(query);
    return matchesLevel && matchesQuery;
  });

  return (
    <div className="flex h-[700px] flex-col rounded-2xl border border-slate-200/90 bg-white shadow-sm">
      <div className="space-y-3 border-b border-slate-200 px-4 py-3.5">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <h3 className="text-sm font-semibold text-slate-900">
            Contract Clauses{' '}
            <span className="font-normal text-slate-500">
              ({filtered.length} of {findings.length})
            </span>
          </h3>
          <div className="inline-flex rounded-lg bg-slate-100 p-0.5">
            {filterOptions.map((option) => (
              <button
                key={option}
                type="button"
                onClick={() => onFilterChange(option)}
                className={`rounded-md px-2.5 py-1 text-[11px] font-semibold transition ${
                  activeFilter === option
                    ? 'bg-white text-slate-900 shadow-2xs'
                    : 'text-slate-600 hover:text-slate-900'
                }`}
              >
                {option}
              </button>
            ))}
          </div>
        </div>

        <div className="relative">
          <Search className="pointer-events-none absolute top-1/2 left-3 h-3.5 w-3.5 -translate-y-1/2 text-slate-400" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Search clauses, categories, or keywords..."
            className="w-full rounded-lg border border-slate-200 bg-slate-50 py-1.5 pr-3 pl-8 text-xs text-slate-800 placeholder-slate-400 focus:border-indigo-400 focus:bg-white focus:outline-none"
          />
        </div>
      </div>

      <div className="flex-1 space-y-2.5 overflow-y-auto bg-slate-50/50 p-3.5">
        {filtered.length === 0 ? (
          <p className="py-16 text-center text-sm text-slate-500">
            No clauses match your filter or search query.
          </p>
        ) : (
          filtered.map((clause) => {
            const isSelected = clause.clauseId === selectedClauseId;
            const decision = decisions[clause.clauseId] ?? 'PENDING';
            return (
              <button
                key={clause.clauseId}
                type="button"
                onClick={() => onSelectClause(clause.clauseId)}
                className={`w-full rounded-xl border border-l-4 p-4 text-left transition ${
                  leftRailStyles[clause.riskLevel]
                } ${
                  isSelected
                    ? 'border-indigo-300 bg-white shadow-md ring-2 ring-indigo-500/15'
                    : 'border-slate-200/90 bg-white hover:border-slate-300 hover:shadow-xs'
                }`}
              >
                <div className="mb-2 flex flex-wrap items-center justify-between gap-2">
                  <div className="flex items-center gap-2">
                    <span className="rounded bg-slate-100 px-1.5 py-0.5 font-mono text-[11px] font-medium text-slate-600">
                      #{clause.clauseNumber}
                    </span>
                    <span className="text-sm font-semibold text-slate-900">{clause.heading}</span>
                  </div>
                  <div className="flex items-center gap-1.5">
                    {decision === 'ACCEPTED' && (
                      <span className="inline-flex items-center gap-1 rounded-full bg-emerald-50 px-2 py-0.5 text-[10px] font-semibold text-emerald-700 ring-1 ring-emerald-200">
                        <CheckCircle2 className="h-3 w-3" />
                        Accepted
                      </span>
                    )}
                    {decision === 'REJECTED' && (
                      <span className="inline-flex items-center gap-1 rounded-full bg-slate-100 px-2 py-0.5 text-[10px] font-semibold text-slate-600 ring-1 ring-slate-200">
                        <XCircle className="h-3 w-3" />
                        Dismissed
                      </span>
                    )}
                    <span
                      className={`rounded-full px-2 py-0.5 text-[10px] font-semibold ring-1 ${pillStyles[clause.riskLevel]}`}
                    >
                      {clause.riskLevel} • {clause.riskScore}
                    </span>
                  </div>
                </div>

                <p className="line-clamp-3 text-xs leading-relaxed text-slate-600">
                  {clause.originalText}
                </p>

                <div className="mt-2.5 flex items-center justify-between text-[11px] text-slate-400">
                  <span className="font-medium text-slate-500">
                    {clause.category} • {clause.policyRuleId}
                  </span>
                  <span>Page {clause.pageNumber}</span>
                </div>
              </button>
            );
          })
        )}
      </div>
    </div>
  );
}
