import {Link} from 'react-router'
import {assetUrl} from '../api/client'
import {useAuth} from '../context/useAuth'
import type {Report} from '../types/api'
import {formatDate} from '../utils/format'

export default function ReportCard({report}: { report: Report }) {
    const {user} = useAuth()
    const cover = assetUrl(report.coverImageUrl)
    const isLost = report.type === 'LOST'
    const isOwn = user?.id === report.userId

    return (
        <Link to={`/reports/${report.id}`}
              className="group block overflow-hidden rounded-3xl border border-black/5 bg-white shadow-sm transition hover:-translate-y-1 hover:shadow-md"
        >
            <div className="relative aspect-video bg-cream">
                {cover ? (
                    <img src={cover} alt={report.title} loading="lazy" className="h-full w-full object-cover"/>
                ) : (
                    <div className="flex h-full items-center justify-center text-sm text-ink/40">No image</div>
                )}
                <span
                    className={`absolute left-3 top-3 rounded-full px-3 py-1 text-xs font-bold uppercase tracking-wide ${
                        isLost ? 'bg-red-50 text-red-600' : 'bg-brand-100 text-brand-700'
                    }`}
                >
                    {isLost ? 'Lost' : 'Found'}
                </span>
                {report.imageCount > 1 && (
                    <span className="absolute right-3 top-3 rounded-full bg-black/60 px-2.5 py-1 text-xs text-white">
                        {report.imageCount} photos
                    </span>
                )}
                {report.status === 'RESOLVED' && (
                    <span
                        className="absolute bottom-3 left-3 rounded-full bg-sun-100 px-3 py-1 text-xs font-semibold text-brand-900">
                        Resolved
                    </span>
                )}
            </div>

            <div className="p-5">
                <h3 className="truncate text-lg font-semibold text-brand-900">{report.title}</h3>
                <p className="mt-1 line-clamp-2 text-sm text-ink/65">{report.description}</p>
                <div className="mt-4 flex items-center justify-between text-xs text-ink/55">
                    <span>{report.city}</span>
                    <span>{formatDate(report.eventDate)}</span>
                </div>
                <div className="mt-2 flex items-center justify-between">
                    <span className="text-xs text-ink/40">{report.category.name}</span>
                    {isOwn && (
                        <span className="rounded-full bg-brand-600 px-2.5 py-0.5 text-xs font-semibold text-white">
                            Yours
                        </span>
                    )}
                </div>
            </div>
        </Link>
    )
}