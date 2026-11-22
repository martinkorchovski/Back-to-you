import { Link, Outlet, useNavigate } from 'react-router'
import { useAuth } from '../context/useAuth'

export default function Layout() {
    const { user, loading, logout } = useAuth()
    const navigate = useNavigate()

    async function handleLogout() {
        await logout()
        navigate('/')
    }

    return (
        <div className="min-h-screen bg-slate-50 text-slate-900">
            <header className="border-b border-slate-200 bg-white">
                <nav className="mx-auto flex max-w-6xl items-center justify-between px-4 py-3">
                    <Link to="/" className="text-xl font-bold text-indigo-600">
                        BackToYou
                    </Link>

                    <div className="flex items-center gap-4 text-sm font-medium">
                        <Link to="/" className="hover:text-indigo-600">
                            Home
                        </Link>

                        {loading ? null : user ? (
                            <>
                                <span className="text-slate-600">{user.fullName}</span>
                                <button
                                    onClick={handleLogout}
                                    className="rounded-md border border-slate-300 px-3 py-1.5 hover:bg-slate-100"
                                >
                                    Logout
                                </button>
                            </>
                        ) : (
                            <>
                                <Link to="/login" className="hover:text-indigo-600">
                                    Login
                                </Link>
                                <Link
                                    to="/register"
                                    className="rounded-md bg-indigo-600 px-3 py-1.5 text-white hover:bg-indigo-700"
                                >
                                    Register
                                </Link>
                            </>
                        )}
                    </div>
                </nav>
            </header>

            <main className="mx-auto max-w-6xl px-4 py-8">
                <Outlet />
            </main>
        </div>
    )
}