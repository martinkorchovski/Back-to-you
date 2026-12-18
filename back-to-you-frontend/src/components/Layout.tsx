import { Link, NavLink, Outlet } from 'react-router';
import { useQuery } from '@tanstack/react-query';
import { useAuth } from '../context/useAuth';
import { claimsApi } from '../api/claims';
import ThemeToggle from './ThemeToggle';

const navLink = ({ isActive }: { isActive: boolean }) =>
    `rounded-full px-4 py-2 text-sm font-medium transition ${
        isActive ? 'bg-brand-100 text-brand-700' : 'text-ink/70 hover:bg-brand-50 hover:text-brand-700'
    }`;

export default function Layout() {
    const { user, logout } = useAuth();
    const displayName = user?.fullName ?? user?.email ?? '';

    const { data: received } = useQuery({
        queryKey: ['claims', 'received'],
        queryFn: claimsApi.received,
        enabled: !!user,
        refetchInterval: 30000,
    });
    const pendingCount = received?.filter((c) => c.status === 'PENDING').length ?? 0;

    return (
        <div className="flex min-h-screen flex-col">
            <header className="sticky top-0 z-20 border-b border-black/5 bg-cream/80 backdrop-blur">
                <div className="flex h-16 w-full items-center justify-between px-6 lg:px-10">
                    <Link to="/" className="flex items-center gap-2">
                        <span className="flex h-9 w-9 items-center justify-center rounded-xl bg-brand-600 text-white shadow-sm">
                            <svg
                                viewBox="0 0 24 24"
                                className="h-5 w-5"
                                fill="none"
                                stroke="currentColor"
                                strokeWidth="2"
                                strokeLinecap="round"
                                strokeLinejoin="round"
                            >
                                <path d="M12 21s-7-6.2-7-11a7 7 0 1 1 14 0c0 4.8-7 11-7 11z" />
                                <circle cx="12" cy="10" r="2.5" />
                            </svg>
                        </span>
                        <span className="font-display text-xl font-bold text-brand-900">BackToYou</span>
                    </Link>

                    <nav className="flex items-center gap-1">
                        <NavLink to="/" end className={navLink}>
                            Home
                        </NavLink>
                        <NavLink to="/reports" className={navLink}>
                            Reports
                        </NavLink>
                        <NavLink to="/help" className={navLink}>
                            Help
                        </NavLink>

                        {user ? (
                            <>
                                <NavLink to="/claims" className={navLink}>
                                    Claims
                                    {pendingCount > 0 && (
                                        <span className="ml-1.5 rounded-full bg-sun-500 px-1.5 py-0.5 text-xs font-bold text-brand-900">
                                            {pendingCount}
                                        </span>
                                    )}
                                </NavLink>

                                <Link
                                    to="/reports/new"
                                    className="ml-2 rounded-full bg-sun-500 px-4 py-2 text-sm font-semibold text-brand-900 shadow-sm transition hover:bg-sun-400"
                                >
                                    + New report
                                </Link>

                                <div className="ml-2 flex items-center gap-2 rounded-full bg-white py-1 pl-1 pr-4 shadow-sm ring-1 ring-black/5">
                                    <span className="flex h-8 w-8 items-center justify-center rounded-full bg-brand-600 text-sm font-bold uppercase text-white">
                                        {displayName.charAt(0)}
                                    </span>
                                    <span className="max-w-[160px] truncate text-sm font-semibold text-brand-900">
                                        {displayName}
                                    </span>
                                </div>

                                <ThemeToggle />

                                <button
                                    onClick={logout}
                                    className="rounded-full border border-brand-600/30 px-4 py-2 text-sm font-semibold text-brand-700 transition hover:bg-brand-50"
                                >
                                    Logout
                                </button>
                            </>
                        ) : (
                            <>
                                <NavLink to="/login" className={navLink}>
                                    Login
                                </NavLink>
                                <Link
                                    to="/register"
                                    className="ml-2 rounded-full bg-brand-600 px-5 py-2 text-sm font-semibold text-white shadow-sm transition hover:bg-brand-700"
                                >
                                    Register
                                </Link>
                                <ThemeToggle />
                            </>
                        )}
                    </nav>
                </div>
            </header>

            <main className="w-full flex-1 px-6 py-8 lg:px-10">
                <Outlet />
            </main>

            <footer className="border-t border-black/5 py-6 text-center text-sm text-ink/50">
                © {new Date().getFullYear()} BackToYou. Helping belongings find their way home.
            </footer>
        </div>
    );
}