export type Role = 'USER' | 'MODERATOR' | 'ADMIN'

export interface User {
    id: number
    fullName: string
    email: string
    phoneNumber: string | null
    profilePictureUrl: string | null
    role: Role
    createdAt: string
}

export interface LoginRequest {
    email: string
    password: string
}

export interface RegisterRequest {
    fullName: string
    email: string
    password: string
    phoneNumber?: string
}

export interface LoginResponse {
    token: string
    user: User
}