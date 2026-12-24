import api from './axios';
import type { LoginResponse } from '../types';

export const loginApi = (email: string, password: string): Promise<LoginResponse> =>
  api.post<LoginResponse>('/auth/login', { email, password }).then((r) => r.data);
