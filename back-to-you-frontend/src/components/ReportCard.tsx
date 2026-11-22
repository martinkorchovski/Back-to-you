import { Link } from 'react-router'
import { assetUrl } from '../api/client'
import type { Report } from '../types/api'
import { formatDate } from '../utils/format'

export default function ReportCard({ report }: { report: Report }) {
    const cover = assetUrl(report.coverImageUrl)
    const isLost = report.type === 'LOST'

    return (
        <Link
            to={`/reports/${report.id}`}
            className="block overflow-hidden rounded-lg border border-slate-200 bg-white shadow-sm transition hover:shadow-md"
        >
            <div className="relative aspect-video bg-slate-100">
                {cover ? (
                    <img
                        src={cover}
                        alt={report.title}
                        loading="lazy"
                        className="h-full w-full object-cover"
                    />
                ) : (
                    <div className="flex h-full items-center justify-center text-sm text-slate-400">
                        No image
                    </div>
                )}
                <span
                    className={`absolute left-2 top-2 rounded-full px-2 py-0.5 text-xs font-semibold ${
                        isLost ? 'bg-red-100 text-red-700' : 'bg-green-100 text-green-700'
                    }`}
                >
          {isLost ? 'Lost' : 'Found'}
        </span>
                {report.imageCount > 1 && (
                    <span className="absolute right-2 top-2 rounded-full bg-black/60 px-2 py-0.5 text-xs text-white">
            {report.imageCount} photos
          </span>
                )}
            </div>

            <div className="p-4">
                <h3 className="truncate font-semibold">{report.title}</h3>
                <p className="mt-1 line-clamp-2 text-sm text-slate-600">{report.description}</p>
                <div className="mt-3 flex items-center justify-between text-xs text-slate-500">
                    <span>{report.city}</span>
                    <span>{formatDate(report.eventDate)}</span>
                </div>
                <p className="mt-1 text-xs text-slate-400">{report.category.name}</p>
            </div>
        </Link>
    )
}