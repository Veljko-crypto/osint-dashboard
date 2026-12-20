import axios from "axios";

declare global {
  interface ImportMetaEnv {
    readonly VITE_API_BASE_URL?: string;
  }

  interface ImportMeta {
    readonly env: ImportMetaEnv;
  }
}

const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080/api";

export type ScanStatus = "PENDING" | "RUNNING" | "SUCCESS" | "FAILED";
export type ScanTool = "THE_HARVESTER";

export interface ScanSummary {
  id: number;
  domain: string;
  tool: ScanTool;
  status: ScanStatus;
  createdAt: string;
  startedAt?: string;
  finishedAt?: string;
  subdomainCount: number;
  emailCount: number;
}

export interface ScanDetails extends ScanSummary {
  subdomains: string[];
  emails: string[];
  rawOutput: string | null;
}

export interface NewScanRequest {
  domain: string;
  tool: ScanTool;
  notes?: string;
}

export const api = {
  async listScans(): Promise<ScanSummary[]> {
    const res = await axios.get(`${API_BASE_URL}/scans`);
    return res.data;
  },
  async createScan(req: NewScanRequest): Promise<ScanSummary> {
    const res = await axios.post(`${API_BASE_URL}/scans`, req);
    return res.data;
  },
  async getScan(id: number): Promise<ScanDetails> {
    const res = await axios.get(`${API_BASE_URL}/scans/${id}`);
    return res.data;
  },
  async deleteScan(id: number): Promise<void> {
    await axios.delete(`${API_BASE_URL}/scans/${id}`);
  }
};
