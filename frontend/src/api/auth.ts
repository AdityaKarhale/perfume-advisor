import { api } from './client'

export interface UserResponse {
  id: string
  email: string
  createdAt: string
}

export interface AuthCredentials {
  email: string
  password: string
}

export const authApi = {
  me: () => api.get<UserResponse>('/api/v1/auth/me'),
  login: (credentials: AuthCredentials) =>
    api.post<UserResponse>('/api/v1/auth/login', credentials),
  register: (credentials: AuthCredentials) =>
    api.post<UserResponse>('/api/v1/auth/register', credentials),
  logout: () => api.post<void>('/api/v1/auth/logout'),
}
