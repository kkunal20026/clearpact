/**
 * @author Kumar.Kunal
 * File: auditApi.ts
 * Project: ClearPact
 * Year: 2027
 */
import type {
  ApiErrorResponse,
  AuditResponse,
  PolicyRule,
  SampleContract,
} from '../types/audit';

const API_BASE = (import.meta.env.VITE_API_BASE_URL ?? '').replace(/\/$/, '');

async function handleResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    let errorMessage = `Request failed with status ${response.status}`;
    try {
      const errBody = (await response.json()) as Partial<ApiErrorResponse>;
      if (errBody.message) {
        errorMessage = errBody.details?.length
          ? `${errBody.message} (${errBody.details.join('; ')})`
          : errBody.message;
      }
    } catch {
      // Ignore JSON parse errors on non-JSON error responses
    }
    throw new Error(errorMessage);
  }
  return (await response.json()) as T;
}

export async function fetchSamples(): Promise<SampleContract[]> {
  const response = await fetch(`${API_BASE}/api/v1/audits/samples`);
  return handleResponse<SampleContract[]>(response);
}

export async function fetchPlaybook(): Promise<PolicyRule[]> {
  const response = await fetch(`${API_BASE}/api/v1/audits/playbook`);
  return handleResponse<PolicyRule[]>(response);
}

export async function auditPdfFile(file: File): Promise<AuditResponse> {
  const formData = new FormData();
  formData.append('file', file);
  const response = await fetch(`${API_BASE}/api/v1/audits/pdf`, {
    method: 'POST',
    body: formData,
  });
  return handleResponse<AuditResponse>(response);
}

export async function auditContractText(
  contractName: string,
  contractText: string
): Promise<AuditResponse> {
  const response = await fetch(`${API_BASE}/api/v1/audits/text`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ contractName, contractText }),
  });
  return handleResponse<AuditResponse>(response);
}

export async function auditSampleContract(sampleId: string): Promise<AuditResponse> {
  const response = await fetch(
    `${API_BASE}/api/v1/audits/samples/${encodeURIComponent(sampleId)}`,
    { method: 'POST' }
  );
  return handleResponse<AuditResponse>(response);
}
