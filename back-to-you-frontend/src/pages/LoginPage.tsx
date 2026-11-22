import { useState, type SyntheticEvent } from 'react'
import { Link, useLocation, useNavigate } from 'react-router'
import { ApiError } from '../api/client'
import FormField from '../components/FormField'
import { useAuth } from '../context/useAuth'

export default function LoginPage() {
    const { login } = useAuth()
    const navigate = useNavigate()

    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [error, setError] = useState<string | null>(null)
    const [submitting, setSubmitting] = useState(false)
    const location = useLocation()
    const from = (location.state as { from?: { pathname: string; search: string } } | null)?.from

    async function handleSubmit(event: SyntheticEvent<HTMLFormElement>) {
        event.preventDefault()
        setError(null)
        setSubmitting(true)
        try {
            await login({ email, password })
            navigate(from ? from.pathname + from.search : '/')
        } catch (e) {
            setError(e instanceof ApiError ? e.message : 'Something went wrong. Please try again.')
        } finally {
            setSubmitting(false)
        }
    }

    return (
        <div className="mx-auto max-w-md rounded-lg border border-slate-200 bg-white p-6 shadow-sm">
            <h1 className="text-2xl font-bold">Login</h1>

            <form onSubmit={handleSubmit} className="mt-6 space-y-4">
                <FormField
                    label="Email"
                    name="email"
                    type="email"
                    autoComplete="email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    required
                />
                <FormField
                    label="Password"
                    name="password"
                    type="password"
                    autoComplete="current-password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    required
                />

                {error && (
                    <p className="rounded-md bg-red-50 px-3 py-2 text-sm text-red-700">{error}</p>
                )}

                <button
                    type="submit"
                    disabled={submitting}
                    className="w-full rounded-md bg-indigo-600 py-2 font-medium text-white hover:bg-indigo-700 disabled:opacity-60"
                >
                    {submitting ? 'Logging in...' : 'Login'}
                </button>
            </form>

            <p className="mt-4 text-sm text-slate-600">
                No account?{' '}
                <Link to="/register" className="text-indigo-600 hover:underline">
                    Register
                </Link>
            </p>
        </div>
    )
}