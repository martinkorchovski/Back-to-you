const API_URL: string = import.meta.env.VITE_API_URL ?? 'http://localhost:8080'
const TOKEN_KEY = 'token'

export function getToken(): string | null {
    return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token: string): void {
    localStorage.setItem(TOKEN_KEY, token)
}

export function clearToken(): void {
    localStorage.removeItem(TOKEN_KEY)
}

export function assetUrl(path: string | null | undefined): string | null {
    return path ? `${API_URL}${path}` : null
}

export class ApiError extends Error {
    status: number
    fieldErrors?: Record<string, string>

    constructor(status: number, message: string, fieldErrors?: Record<string, string>) {
        super(message)
        this.status = status
        this.fieldErrors = fieldErrors
    }
}

interface RequestOptions {
    method?: string
    body?: unknown
    formData?: FormData
}

export async function request<T>(path: string, options: RequestOptions = {}): Promise<T> {
    const headers: Record<string, string> = {}

    const token = getToken()
    if (token) {
        headers['Authorization'] = `Bearer ${token}`
    }

    let body: BodyInit | undefined
    if (options.formData) {
        body = options.formData
    } else if (options.body !== undefined) {
        headers['Content-Type'] = 'application/json'
        body = JSON.stringify(options.body)
    }

    const response = await fetch(`${API_URL}${path}`, {
        method: options.method ?? 'GET',
        headers,
        body,
    })

    if (!response.ok) {
        let message = `Request failed (${response.status})`
        let fieldErrors: Record<string, string> | undefined
        try {
            const data = await response.json()
            message = data.message ?? message
            fieldErrors = data.errors
        } catch {
            // the response has no JSON body (for example a plain 401)
        }
        throw new ApiError(response.status, message, fieldErrors)
    }

    if (response.status === 204) {
        return undefined as T
    }
    return (await response.json()) as T
}