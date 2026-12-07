export type Role = 'USER' | 'MODERATOR' | 'ADMIN'
export type ReportType = 'LOST' | 'FOUND'
export type ReportStatus = 'ACTIVE' | 'RESOLVED' | 'REMOVED'
export type ClaimStatus = 'PENDING' | 'ACCEPTED' | 'REJECTED' | 'COMPLETED'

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

export interface Claim {
    id: number
    reportId: number
    reportTitle: string
    claimantId: number
    claimantFullName: string
    message: string
    privateProof: string
    status: ClaimStatus
    createdAt: string
    updatedAt: string
}

export interface Category {
    id: number
    name: string
}

export interface Report {
    id: number
    type: ReportType
    title: string
    description: string
    category: Category
    city: string
    location: string
    eventDate: string
    status: ReportStatus
    userId: number
    userFullName: string
    userProfilePictureUrl: string | null
    coverImageUrl: string | null
    imageCount: number
    createdAt: string
    updatedAt: string
}

export interface Page<T> {
    content: T[]
    totalElements: number
    totalPages: number
    number: number
    size: number
    first: boolean
    last: boolean
}

export interface ReportImage {
    id: number
    url: string
}

export interface MatchScore {
    total: number
}

export interface Match {
    report: Report
    score: MatchScore
}

export interface CreateClaimPayload {
    message: string
    privateProof: string
}