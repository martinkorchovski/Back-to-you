import { request } from './client'
import type { Match, Page, Report, ReportImage, ReportType } from '../types/api'

export type UpdateReportPayload = Omit<CreateReportPayload, 'type'>

export interface CreateReportPayload {
    type: ReportType
    title: string
    description: string
    categoryId: number
    city: string
    location: string
    eventDate: string
}

export interface ReportFilters {
    type?: string
    categoryId?: string
    city?: string
    keyword?: string
    dateFrom?: string
    dateTo?: string
    page?: number
    size?: number
    userId?: number
}

function toQuery(params: ReportFilters): string {
    const search = new URLSearchParams()
    Object.entries(params).forEach(([key, value]) => {
        if (value !== undefined && String(value).trim() !== '') {
            search.set(key, String(value).trim())
        }
    })
    const query = search.toString()
    return query ? `?${query}` : ''
}

export const reportsApi = {
    search: (filters: ReportFilters) => request<Page<Report>>(`/api/reports${toQuery(filters)}`),

    create: (payload: CreateReportPayload) =>
        request<Report>('/api/reports', { method: 'POST', body: payload }),

    uploadImage: (reportId: number, file: File) => {
        const formData = new FormData()
        formData.append('file', file)
        return request<unknown>(`/api/reports/${reportId}/images`, { method: 'POST', formData })
    },

    getById: (id: number) => request<Report>(`/api/reports/${id}`),

    images: (id: number) => request<ReportImage[]>(`/api/reports/${id}/images`),

    update: (id: number, payload: UpdateReportPayload) =>
        request<Report>(`/api/reports/${id}`, { method: 'PUT', body: payload }),

    remove: (id: number) => request<void>(`/api/reports/${id}`, { method: 'DELETE' }),

    changeStatus: (id: number, status: 'ACTIVE' | 'RESOLVED') =>
        request<Report>(`/api/reports/${id}/status`, { method: 'PATCH', body: { status } }),

    deleteImage: (reportId: number, imageId: number) =>
        request<void>(`/api/reports/${reportId}/images/${imageId}`, { method: 'DELETE' }),

    matches: (id: number) => request<Match[]>(`/api/reports/${id}/matches`),
}