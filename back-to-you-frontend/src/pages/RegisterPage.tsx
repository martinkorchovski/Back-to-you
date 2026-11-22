import { useState, type SyntheticEvent } from 'react'
import { Link, useNavigate } from 'react-router'
import { ApiError } from '../api/client'
import FormField from '../components/FormField'
import { useAuth } from '../context/useAuth'

export default function RegisterPage() {
    const { register } = useAuth()
    const navigate = useNavigate()

    const [fullName, setFullName] = useState('')
    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [phoneNumber, setPhoneNumber] = useState('')
    const [error, setError] = useState<string | null>(null)
    const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({})
    const [submitting, setSubmitting] = useState(false)

    async function handleSubmit(event: SyntheticEvent<HTMLFormElement>) {
        event.preventDefault()
        setError(null)
        setFieldErrors({})
        setSubmitting(true)
        try {
            await register({
                fullName,
                email,
                password,
                phoneNumber: phoneNumber.trim() || undefined,
            })
            navigate('/')
        } catch (e) {
            if (e instanceof ApiError) {
                setFieldErrors(e.fieldErrors ?? {})
                setError(e.fieldErrors ? null : e.message)
            } else {
                setError('Something went wrong. Please try again.')
            }
        } finally {
            setSubmitting(false)
        }
    }

    return (
        <div className="mx-auto max-w-md rounded-lg border border-slate-200 bg-white p-6 shadow-sm">
            <h1 className="text-2xl font-bold">Create account</h1>

            <form onSubmit={handleSubmit} className="mt-6 space-y-4" noValidate>
                <FormField
                    label="Full name"
                    name="fullName"
                    autoComplete="name"
                    value={fullName}
                    onChange={(e) => setFullName(e.target.value)}
                    error={fieldErrors.fullName}
                />
                <FormField
                    label="Email"
                    name="email"
                    type="email"
                    autoComplete="email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    error={fieldErrors.email}
                />
                <FormField
                    label="Password"
                    name="password"
                    type="password"
                    autoComplete="new-password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    error={fieldErrors.password}
                />
                <FormField
                    label="Phone number (optional)"
                    name="phoneNumber"
                    type="tel"
                    autoComplete="tel"
                    value={phoneNumber}
                    onChange={(e) => setPhoneNumber(e.target.value)}
                    error={fieldErrors.phoneNumber}
                />

                {error && (
                    <p className="rounded-md bg-red-50 px-3 py-2 text-sm text-red-700">{error}</p>
                )}

                <button
                    type="submit"
                    disabled={submitting}
                    className="w-full rounded-md bg-indigo-600 py-2 font-medium text-white hover:bg-indigo-700 disabled:opacity-60"
                >
                    {submitting ? 'Creating account...' : 'Register'}
                </button>
            </form>

            <p className="mt-4 text-sm text-slate-600">
                Already have an account?{' '}
                <Link to="/login" className="text-indigo-600 hover:underline">
                    Login
                </Link>
            </p>
        </div>
    )
}