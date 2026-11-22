import { createContext } from 'react'
import type { LoginRequest, RegisterRequest, User } from '../types/api'

export interface AuthContextValue {
    user: User | null
    loading: boolean
    login: (data: LoginRequest) => Promise<void>
    register: (data: RegisterRequest) => Promise<void>
    logout: () => Promise<void>
}

export const AuthContext = createContext<AuthContextValue | undefined>(undefined)