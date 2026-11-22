import { request } from './client'
import type { Category } from '../types/api'

export const categoriesApi = {
    list: () => request<Category[]>('/api/categories'),
}