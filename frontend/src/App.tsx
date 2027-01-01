/**
 * @author Kumar.Kunal
 * File: App.tsx
 * Project: ClearPact
 * Year: 2027
 */
import { useEffect, useState } from 'react';
import {
  AlertCircle,
  BookOpen,
  CheckCircle2,
  Cpu,
  Loader2,
  Lock,
  Scale,
  ShieldCheck,
} from 'lucide-react';
import {
  auditContractText,
  auditPdfFile,
  auditSampleContract,
  fetchPlaybook,
  fetchSamples,
} from './api/auditApi';
import type {
  AuditResponse,
  PolicyRule,
  ReviewDecision,
  RiskLevel,
  SampleContract,
} from './types/audit';
import { UploadPanel } from './components/UploadPanel';
import { RiskSummaryBar } from './components/RiskSummaryBar';
import { ContractViewerPane } from './components/ContractViewerPane';
import { RedlineReviewPane } from './components/RedlineReviewPane';
import { PlaybookModal } from './components/PlaybookModal';

export function App() {
  const [samples, setSamples] = useState<SampleContract[]>([]);
  const [playbook, setPlaybook] = useState<PolicyRule[]>([]);
  const [isPlaybookOpen, setIsPlaybookOpen] = useState(false);
  const [apiConnected, setApiConnected] = useState(false);

  const [audit, setAudit] = useState<AuditResponse | null>(null);
  const [selectedClauseId, setSelectedClauseId] = useState<string | null>(null);
  const [activeFilter, setActiveFilter] = useState<RiskLevel | 'ALL'>('ALL');
  const [decisions, setDecisions] = useState<Record<string, ReviewDecision>>({});

  const [isLoading, setIsLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    let active = true;
    Promise.all([fetchSamples(), fetchPlaybook()])
      .then(([sampleList, rules]) => {
        if (!active) {
          return;
        }
        setSamples(sampleList);
        setPlaybook(rules);
        setApiConnected(true);
      })
      .catch((err: unknown) => {
        if (!active) {
          return;
        }
        setApiConnected(false);
        const message = err instanceof Error ? err.message : 'Unable to reach ClearPact API.';
        setErrorMessage(message);
      });
    return () => {
      active = false;
    };
  }, []);

  const runAudit = async (operation: () => Promise<AuditResponse>) => {
    setIsLoading(true);
    setErrorMessage(null);
    try {
      const result = await operation();
      setAudit(result);
      setActiveFilter('ALL');
      setDecisions({});
      setSelectedClauseId(result.findings[0]?.clauseId ?? null);
    } catch (err: unknown) {
      const rawMessage = err instanceof Error ? err.message : 'Contract audit failed.';
      const friendlyMessage = rawMessage.includes('502')
        ? 'The backend or local LLM took too long to respond (502). Ensure Ollama is running and increase CLEARPACT_CLAUSE_TIMEOUT_SECONDS or use qwen2.5:3b on CPU.'
        : rawMessage;
      setErrorMessage(friendlyMessage);
    } finally {
      setIsLoading(false);
    }
  };

  const handleDecisionChange = (clauseId: string, decision: ReviewDecision) => {
    setDecisions((prev) => ({ ...prev, [clauseId]: decision }));
  };

  const handleResetAudit = () => {
    setAudit(null);
    setSelectedClauseId(null);
    setActiveFilter('ALL');
    setDecisions({});
    setErrorMessage(null);
  };

  const handleExportRedlines = () => {
    if (!audit) {
      return;
    }
    const lines: string[] = [
      `ClearPact — Compliance Audit & Redline Report`,
      `Document: ${audit.documentName}`,
      `Audit ID: ${audit.auditId}`,
      `Overall Risk: ${audit.summary.overallRiskLevel} (${audit.summary.overallRiskScore}/100)`,
      `====================================================================`,
      '',
    ];

    for (const finding of audit.findings) {
      const decision = decisions[finding.clauseId] ?? 'PENDING';
      lines.push(
        `[${finding.clauseId}] ${finding.heading} | Risk: ${finding.riskLevel} (${finding.riskScore}) | Rule: ${finding.policyRuleId} | Decision: ${decision}`,
        `Explanation: ${finding.explanation}`,
        `Original: ${finding.originalText}`,
        `Suggested Redline: ${finding.suggestedRedline}`,
        '--------------------------------------------------------------------',
        ''
      );
    }

    const blob = new Blob([lines.join('\n')], { type: 'text/plain;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `clearpact-report-${audit.auditId.slice(0, 8)}.txt`;
    link.click();
    URL.revokeObjectURL(url);
  };

  const selectedClause =
    audit?.findings.find((item) => item.clauseId === selectedClauseId) ?? null;

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900">
      {/* Top Navigation */}
      <header className="sticky top-0 z-30 border-b border-slate-200/90 bg-white/90 backdrop-blur-md">
        <div className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-4 px-6 py-3.5">
          <button
            type="button"
            onClick={handleResetAudit}
            className="flex items-center gap-3 text-left"
          >
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-slate-900 text-white shadow-sm">
              <ShieldCheck className="h-5 w-5" />
            </div>
            <div>
              <span className="block text-base font-bold tracking-tight text-slate-900">
                ClearPact
              </span>
              <span className="block text-[11px] font-medium text-slate-500">
                Contract Risk &amp; Redline Studio
              </span>
            </div>
          </button>

          <div className="flex items-center gap-3">
            <span
              className={`inline-flex items-center gap-1.5 rounded-full px-3 py-1 text-xs font-medium ring-1 ${
                apiConnected
                  ? 'bg-emerald-50 text-emerald-700 ring-emerald-200'
                  : 'bg-amber-50 text-amber-700 ring-amber-200'
              }`}
            >
              <CheckCircle2 className="h-3.5 w-3.5" />
              {apiConnected ? 'API Connected' : 'API Offline'}
            </span>

            <button
              type="button"
              onClick={() => setIsPlaybookOpen(true)}
              className="inline-flex items-center gap-2 rounded-xl border border-slate-200 bg-white px-3.5 py-2 text-xs font-semibold text-slate-700 shadow-2xs transition hover:border-indigo-300 hover:text-indigo-700"
            >
              <BookOpen className="h-3.5 w-3.5 text-indigo-600" />
              Playbook ({playbook.length})
            </button>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-7xl space-y-6 px-6 py-8">
        {/* Executive Hero (shown before an audit is loaded) */}
        {!audit && !isLoading && (
          <section className="space-y-6">
            <div className="max-w-3xl">
              <div className="mb-3 inline-flex items-center gap-2 rounded-full bg-indigo-50 px-3 py-1 text-xs font-semibold text-indigo-700 ring-1 ring-indigo-200/80">
                <Scale className="h-3.5 w-3.5" />
                Built for Founders, Procurement &amp; Small-Business Teams
              </div>
              <h1 className="text-3xl font-bold tracking-tight text-slate-900 sm:text-4xl">
                Spot hidden contract traps before you sign.
              </h1>
              <p className="mt-2.5 text-sm leading-relaxed text-slate-600 sm:text-base">
                ClearPact audits vendor agreements, SaaS MSAs, NDAs, and commercial leases against
                a deterministic compliance playbook—flagging auto-renewals, asymmetric liability,
                and uncapped price hikes with balanced redline rewrites.
              </p>
            </div>

            <div className="grid gap-4 sm:grid-cols-3">
              <div className="rounded-xl border border-slate-200/90 bg-white p-4 shadow-2xs">
                <div className="flex items-center gap-2 text-xs font-semibold text-slate-900">
                  <BookOpen className="h-4 w-4 text-indigo-600" />
                  10-Rule Risk Playbook
                </div>
                <p className="mt-1 text-xs text-slate-500">
                  Every finding cites a specific commercial policy rule and deterministic risk score.
                </p>
              </div>
              <div className="rounded-xl border border-slate-200/90 bg-white p-4 shadow-2xs">
                <div className="flex items-center gap-2 text-xs font-semibold text-slate-900">
                  <Cpu className="h-4 w-4 text-indigo-600" />
                  Java 25 Parallel Engine
                </div>
                <p className="mt-1 text-xs text-slate-500">
                  Audits multi-page PDFs with Virtual Threads and strict Spring AI JSON schemas.
                </p>
              </div>
              <div className="rounded-xl border border-slate-200/90 bg-white p-4 shadow-2xs">
                <div className="flex items-center gap-2 text-xs font-semibold text-slate-900">
                  <Lock className="h-4 w-4 text-emerald-600" />
                  Local-First Privacy
                </div>
                <p className="mt-1 text-xs text-slate-500">
                  Run privately with local Ollama or switch to cloud providers via env config.
                </p>
              </div>
            </div>
          </section>
        )}

        {errorMessage && (
          <div className="flex items-start gap-3 rounded-xl border border-rose-200 bg-rose-50 px-4 py-3.5 text-sm text-rose-800 shadow-2xs">
            <AlertCircle className="mt-0.5 h-4 w-4 shrink-0 text-rose-600" />
            <span>{errorMessage}</span>
          </div>
        )}

        {!audit && !isLoading && (
          <UploadPanel
            samples={samples}
            isLoading={isLoading}
            onAuditPdf={(file) => void runAudit(() => auditPdfFile(file))}
            onAuditText={(name, text) => void runAudit(() => auditContractText(name, text))}
            onAuditSample={(sampleId) => void runAudit(() => auditSampleContract(sampleId))}
          />
        )}

        {isLoading && (
          <div className="flex flex-col items-center justify-center rounded-2xl border border-slate-200 bg-white py-20 text-center shadow-sm">
            <div className="mb-4 flex h-12 w-12 items-center justify-center rounded-2xl bg-indigo-50 text-indigo-600">
              <Loader2 className="h-6 w-6 animate-spin" />
            </div>
            <h2 className="text-base font-semibold text-slate-900">
              Auditing contract clauses against compliance playbook…
            </h2>
            <p className="mt-1.5 max-w-md text-xs leading-relaxed text-slate-500">
              ClearPact is evaluating each clause in parallel and drafting balanced redlines. On
              CPU-only local Ollama, the first audit may take 30–90 seconds.
            </p>
          </div>
        )}

        {audit && !isLoading && (
          <div className="space-y-5">
            <RiskSummaryBar
              audit={audit}
              decisions={decisions}
              onExportRedlines={handleExportRedlines}
              onResetAudit={handleResetAudit}
            />

            <div className="grid gap-5 lg:grid-cols-2">
              <ContractViewerPane
                findings={audit.findings}
                selectedClauseId={selectedClauseId}
                activeFilter={activeFilter}
                decisions={decisions}
                onSelectClause={setSelectedClauseId}
                onFilterChange={setActiveFilter}
              />

              <RedlineReviewPane
                clause={selectedClause}
                decision={
                  selectedClause ? (decisions[selectedClause.clauseId] ?? 'PENDING') : 'PENDING'
                }
                onDecisionChange={handleDecisionChange}
              />
            </div>
          </div>
        )}
      </main>

      <footer className="mt-12 border-t border-slate-200 bg-white py-5">
        <div className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-2 px-6 text-xs text-slate-500">
          <span>ClearPact • Compliance-First Contract &amp; Policy Auditor</span>
          <span>Assists commercial review only — not formal legal advice.</span>
        </div>
      </footer>

      <PlaybookModal
        isOpen={isPlaybookOpen}
        rules={playbook}
        onClose={() => setIsPlaybookOpen(false)}
      />
    </div>
  );
}
