import { request } from './client'
import type { LoginRequest, LoginResponse, RegisterRequest, User } from '../types/api'

export const authApi = {
    login: (data: LoginRequest) =>
        request<LoginResponse>('/api/auth/login', { method: 'POST', body: data }),

    register: (data: RegisterRequest) =>
        request<User>('/api/auth/register', { method: 'POST', body: data }),

    logout: () => request<void>('/api/auth/logout', { method: 'POST' }),

    me: () => request<User>('/api/users/me'),
}