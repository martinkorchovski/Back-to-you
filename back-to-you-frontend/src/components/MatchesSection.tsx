import { Link } from 'react-router'
import { useQuery } from '@tanstack/react-query'
import { reportsApi } from '../api/reports'
import { assetUrl } from '../api/client'

function scoreStyle(total: number) {
    if (total >= 70) return 'bg-brand-100 text-brand-700'
    if (total >= 50) return 'bg-sun-100 text-brand-900'
    return 'bg-black/5 text-ink/60'
}

export default function MatchesSection({ reportId }: { reportId: number }) {
    const { data, isPending, isError } = useQuery({
        queryKey: ['report-matches', reportId],
        queryFn: () => reportsApi.matches(reportId),
    })

    return (
        <section className="mt-12">
            <h2 className="text-2xl font-bold text-brand-900">Possible matches</h2>
            <p className="mt-1 text-sm text-ink/60">Reports of the opposite type that look similar to yours.</p>

            {isPending && <p className="mt-6 text-ink/60">Searching...</p>}
            {isError && <p className="mt-6 text-red-600">Could not load matches.</p>}

            {data && data.length === 0 && (
                <p className="mt-6 rounded-2xl bg-white px-6 py-8 text-center text-ink/60 shadow-sm">
                    No matches yet. We will notify you when something similar is posted.
                </p>
            )}

            {data && data.length > 0 && (
                <div className="mt-6 grid gap-5 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 2xl:grid-cols-5">
                    {data.map(({ report, score }) => {
                        const cover = assetUrl(report.coverImageUrl)
                        return (
                            <Link
                                key={report.id}
                                to={`/reports/${report.id}`}
                                className="group overflow-hidden rounded-3xl border border-black/5 bg-white shadow-sm transition hover:-translate-y-1 hover:shadow-md"
                            >
                                <div className="relative h-40 bg-cream">
                                    {cover ? (
                                        <img src={cover} alt="" className="h-full w-full object-cover" />
                                    ) : (
                                        <span className="flex h-full items-center justify-center text-sm text-ink/40">
                                            No photo
                                        </span>
                                    )}
                                    <span className={`absolute right-3 top-3 rounded-full px-3 py-1 text-xs font-bold ${scoreStyle(score.total)}`}>
                                        {Math.round(score.total)}% match
                                    </span>
                                </div>
                                <div className="p-5">
                                    <h3 className="truncate text-lg font-semibold text-brand-900">{report.title}</h3>
                                    <p className="mt-1 text-sm text-ink/60">
                                        {report.city} · {new Date(report.eventDate).toLocaleDateString('en-GB')}
                                    </p>
                                </div>
                            </Link>
                        )
                    })}
                </div>
            )}
        </section>
    )
}