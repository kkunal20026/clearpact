/**
 * @author Kumar.Kunal
 * File: audit.ts
 * Project: ClearPact
 * Year: 2027
 */
export type RiskLevel = 'HIGH' | 'MEDIUM' | 'LOW' | 'NONE';

export type ReviewDecision = 'PENDING' | 'ACCEPTED' | 'REJECTED';

export interface PolicyRule {
  ruleId: string;
  category: string;
  title: string;
  guidance: string;
  defaultSeverity: RiskLevel;
  keywords: string[];
}

export interface ClauseAuditFinding {
  clauseId: string;
  clauseNumber: number;
  heading: string;
  pageNumber: number;
  originalText: string;
  riskLevel: RiskLevel;
  riskScore: number;
  category: string;
  policyRuleId: string;
  explanation: string;
  suggestedRedline: string;
  auditStatus: string;
}

export interface AuditSummary {
  totalClauses: number;
  highRiskCount: number;
  mediumRiskCount: number;
  lowRiskCount: number;
  cleanCount: number;
  overallRiskScore: number;
  overallRiskLevel: RiskLevel;
  missingMandatoryCategories: string[];
}

export interface AuditResponse {
  auditId: string;
  documentName: string;
  provider: string;
  pageCount: number;
  auditedAt: string;
  processingTimeMs: number;
  summary: AuditSummary;
  findings: ClauseAuditFinding[];
}

export interface SampleContract {
  id: string;
  title: string;
  category: string;
  description: string;
  content: string;
}

export interface ApiErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  details: string[];
}
