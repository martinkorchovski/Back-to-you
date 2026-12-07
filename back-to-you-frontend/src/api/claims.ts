import { request } from './client'
import type { Claim, CreateClaimPayload } from '../types/api'

export const claimsApi = {
    create: (reportId: number, payload: CreateClaimPayload) =>
        request<Claim>(`/api/reports/${reportId}/claims`, { method: 'POST', body: payload }),

    sent: () => request<Claim[]>('/api/claims/sent'),

    received: () => request<Claim[]>('/api/claims/received'),

    decide: (id: number, action: 'accept' | 'reject' | 'complete') =>
        request<Claim>(`/api/claims/${id}/${action}`, { method: 'PATCH' }),
}