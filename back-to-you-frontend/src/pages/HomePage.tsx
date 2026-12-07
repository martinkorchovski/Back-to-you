import {Link} from 'react-router';
import {useAuth} from '../context/useAuth';

const steps = [
    {n: '1', title: 'Post a report', text: 'Describe what you lost or found, add photos, place and date.'},
    {n: '2', title: 'Get matched', text: 'Our smart matching compares reports and notifies you of likely matches.'},
    {n: '3', title: 'Reunite', text: 'Send a claim, chat securely and get your belonging back.'},
];

export default function HomePage() {
    const {user} = useAuth();

    return (
        <div className="space-y-20">
            <section
                className="relative overflow-hidden rounded-[2rem] bg-brand-900 px-8 py-16 text-white shadow-xl sm:px-14 sm:py-24">
                <div
                    className="pointer-events-none absolute -right-24 -top-24 h-80 w-80 rounded-full bg-brand-500/40 blur-3xl"/>
                <div
                    className="pointer-events-none absolute -bottom-32 left-1/3 h-72 w-72 rounded-full bg-sun-500/30 blur-3xl"/>

                <div className="relative max-w-2xl">
                    <span className="inline-block rounded-full bg-white/10 px-4 py-1 text-sm font-medium text-sun-400">
                        Lost &amp; Found, made simple
                    </span>
                    <h1 className="mt-5 text-4xl font-bold leading-tight sm:text-6xl">
                        Lost something?
                        <br/>
                        <span className="text-sun-400">Found something?</span>
                    </h1>
                    <p className="mt-5 text-lg text-white/75">
                        BackToYou connects people who lost belongings with people who found them, so things get back
                        to where they belong.
                    </p>
                    <div className="mt-8 flex flex-wrap gap-3">
                        <Link
                            to="/reports"
                            className="rounded-full bg-sun-500 px-7 py-3 font-semibold text-brand-900 shadow-lg transition hover:bg-sun-400"
                        >
                            Browse reports
                        </Link>
                        <Link
                            to={user ? '/reports/new' : '/register'}
                            className="rounded-full border border-white/30 px-7 py-3 font-semibold text-white transition hover:bg-white/10"
                        >
                            {user ? 'Create a report' : 'Join for free'}
                        </Link>
                    </div>
                </div>
            </section>

            <section>
                <h2 className="text-center text-3xl font-bold text-brand-900">How it works</h2>
                <div className="mt-10 grid gap-6 md:grid-cols-3">
                    {steps.map((s) => (
                        <div
                            key={s.n}
                            className="rounded-3xl border border-black/5 bg-white p-7 shadow-sm transition hover:-translate-y-1 hover:shadow-md"
                        >
                            <span
                                className="flex h-11 w-11 items-center justify-center rounded-2xl bg-brand-100 font-display text-lg font-bold text-brand-700">
                                {s.n}
                            </span>
                            <h3 className="mt-5 text-xl font-semibold">{s.title}</h3>
                            <p className="mt-2 text-ink/65">{s.text}</p>
                        </div>
                    ))}
                </div>
            </section>

            <section className="rounded-3xl bg-sun-100 px-8 py-12 text-center">
                <h2 className="text-3xl font-bold text-brand-900">Ready to find it?</h2>
                <p className="mx-auto mt-3 max-w-md text-ink/70">
                    {user
                        ? 'Post a report and let our smart matching do the rest.'
                        : 'Create an account in a minute and start matching today.'}
                </p>
                <Link
                    to={user ? '/reports/new' : '/register'}
                    className="mt-6 inline-block rounded-full bg-brand-600 px-8 py-3 font-semibold text-white shadow-sm transition hover:bg-brand-700"
                >
                    {user ? 'Create a report' : 'Get started'}
                </Link>
            </section>
        </div>
    );
}