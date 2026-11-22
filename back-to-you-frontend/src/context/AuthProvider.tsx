import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { useQueryClient } from '@tanstack/react-query'
import { authApi } from '../api/auth'
import { clearToken, getToken, setToken } from '../api/client'
import type { LoginRequest, RegisterRequest, User } from '../types/api'
import { AuthContext } from './AuthContext'

export default function AuthProvider({ children }: { children: ReactNode }) {
    const queryClient = useQueryClient()
    const [user, setUser] = useState<User | null>(null)
    const [loading, setLoading] = useState<boolean>(() => getToken() !== null)

    useEffect(() => {
        if (!getToken()) {
            return
        }
        authApi
            .me()
            .then(setUser)
            .catch(() => clearToken())
            .finally(() => setLoading(false))
    }, [])

    const login = useCallback(async (data: LoginRequest) => {
        const response = await authApi.login(data)
        setToken(response.token)
        setUser(response.user)
    }, [])

    const register = useCallback(
        async (data: RegisterRequest) => {
            await authApi.register(data)
            await login({ email: data.email, password: data.password })
        },
        [login],
    )

    const logout = useCallback(async () => {
        try {
            await authApi.logout()
        } catch {
            // the token may already be invalid, we log out locally anyway
        }
        clearToken()
        setUser(null)
        queryClient.clear()
    }, [queryClient])

    const value = useMemo(
        () => ({ user, loading, login, register, logout }),
        [user, loading, login, register, logout],
    )

    return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}