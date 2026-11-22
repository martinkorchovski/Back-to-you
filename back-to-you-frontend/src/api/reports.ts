import { request } from './client'
import type { Page, Report } from '../types/api'

export interface ReportFilters {
    type?: string
    categoryId?: string
    city?: string
    keyword?: string
    dateFrom?: string
    dateTo?: string
    page?: number
    size?: number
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
}