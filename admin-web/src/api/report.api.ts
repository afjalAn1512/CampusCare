import api from './axios';
import type { ReportSummary } from '../types';

export const getReportSummary = (): Promise<ReportSummary> =>
  api.get<ReportSummary>('/reports/summary').then((r) => r.data);
