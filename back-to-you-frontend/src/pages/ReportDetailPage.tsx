import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { reportsApi } from '../api/reports'
import { ApiError, assetUrl } from '../api/client'
import { useAuth } from '../context/useAuth'
import ClaimForm from '../components/ClaimForm'
import MatchesSection from '../components/MatchesSection'

function formatDate(value: string) {
    return new Date(value).toLocaleDateString('en-GB', {
        day: '2-digit',
        month: 'long',
        year: 'numeric',
    })
}

export default function ReportDetailPage() {
    const { id } = useParams()
    const reportId = Number(id)
    const { user } = useAuth()
    const [selected, setSelected] = useState(0)

    const reportQuery = useQuery({
        queryKey: ['report', reportId],
        queryFn: () => reportsApi.getById(reportId),
        enabled: Number.isFinite(reportId),
    })

    const imagesQuery = useQuery({
        queryKey: ['report-images', reportId],
        queryFn: () => reportsApi.images(reportId),
        enabled: Number.isFinite(reportId),
    })

    const navigate = useNavigate()
    const queryClient = useQueryClient()
    const [confirmDelete, setConfirmDelete] = useState(false)

    const statusMutation = useMutation({
        mutationFn: (status: 'ACTIVE' | 'RESOLVED') => reportsApi.changeStatus(reportId, status),
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['report', reportId] })
            queryClient.invalidateQueries({ queryKey: ['reports'] })
        },
    })

    const deleteMutation = useMutation({
        mutationFn: () => reportsApi.remove(reportId),
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['reports'] })
            navigate('/reports')
        },
    })

    const actionError = [statusMutation.error, deleteMutation.error].find((e) => e instanceof ApiError)

    if (reportQuery.isPending) {
        return <p className="text-ink/60">Loading...</p>
    }

    if (reportQuery.isError) {
        const notFound = reportQuery.error instanceof ApiError && reportQuery.error.status === 404
        return (
            <div className="rounded-3xl bg-white p-10 text-center shadow-sm">
                <h1 className="text-2xl font-bold text-brand-900">
                    {notFound ? 'Report not found' : 'Something went wrong'}
                </h1>
                <Link to="/reports" className="mt-4 inline-block font-semibold text-brand-600 hover:underline">
                    ← Back to reports
                </Link>
            </div>
        )
    }

    const report = reportQuery.data
    const images = imagesQuery.data ?? []
    const mainImage = assetUrl(images[selected]?.url ?? report.coverImageUrl)
    const isOwner = user?.id === report.userId
    const isLost = report.type === 'LOST'

    return (
        <div>
            <Link to="/reports" className="text-sm font-semibold text-brand-600 hover:underline">
                ← Back to reports
            </Link>

            <div className="mt-5 grid gap-8 lg:grid-cols-2">
                {/* Gallery */}
                <div className="flex flex-col">
                    <div className="relative min-h-[320px] flex-1 overflow-hidden rounded-3xl bg-white shadow-sm ring-1 ring-black/5">
                        {mainImage ? (
                            <img
                                src={mainImage}
                                alt={report.title}
                                className="absolute inset-0 h-full w-full object-contain p-4"
                            />
                        ) : (
                            <span className="absolute inset-0 flex items-center justify-center text-ink/40">
                                No photo
                            </span>
                        )}
                    </div>

                    {images.length > 1 && (
                        <div className="mt-3 flex flex-wrap gap-3">
                            {images.map((img, i) => (
                                <button
                                    key={img.id}
                                    onClick={() => setSelected(i)}
                                    className={`h-20 w-20 overflow-hidden rounded-2xl ring-2 transition ${
                                        i === selected ? 'ring-brand-600' : 'ring-transparent opacity-70 hover:opacity-100'
                                    }`}
                                >
                                    <img src={assetUrl(img.url) ?? ''} alt="" className="h-full w-full object-cover" />
                                </button>
                            ))}
                        </div>
                    )}
                </div>

                {/* Info */}
                <div className="rounded-3xl border border-black/5 bg-white p-8 shadow-sm">
                    <div className="flex flex-wrap items-center gap-2">
                        <span
                            className={`rounded-full px-3 py-1 text-xs font-bold uppercase tracking-wide ${
                                isLost ? 'bg-red-50 text-red-600' : 'bg-brand-100 text-brand-700'
                            }`}
                        >
                            {isLost ? 'Lost' : 'Found'}
                        </span>
                        <span className="rounded-full bg-cream px-3 py-1 text-xs font-semibold text-ink/70">
                            {report.category.name}
                        </span>
                        {report.status !== 'ACTIVE' && (
                            <span className="rounded-full bg-sun-100 px-3 py-1 text-xs font-semibold text-brand-900">
                                {report.status}
                            </span>
                        )}
                    </div>

                    <h1 className="mt-4 text-3xl font-bold text-brand-900">{report.title}</h1>

                    <dl className="mt-5 grid grid-cols-2 gap-4 text-sm">
                        <div>
                            <dt className="text-ink/50">City</dt>
                            <dd className="font-semibold">{report.city}</dd>
                        </div>
                        <div>
                            <dt className="text-ink/50">{isLost ? 'Lost on' : 'Found on'}</dt>
                            <dd className="font-semibold">{formatDate(report.eventDate)}</dd>
                        </div>
                        <div className="col-span-2">
                            <dt className="text-ink/50">Location</dt>
                            <dd className="font-semibold">{report.location}</dd>
                        </div>
                    </dl>

                    <h2 className="mt-6 text-lg font-semibold">Description</h2>
                    <p className="mt-1 whitespace-pre-line text-ink/75">{report.description}</p>

                    <div className="mt-8 flex items-center gap-3 border-t border-black/5 pt-5">
                        {report.userProfilePictureUrl ? (
                            <img
                                src={assetUrl(report.userProfilePictureUrl) ?? ''}
                                alt=""
                                className="h-11 w-11 rounded-full object-cover"
                            />
                        ) : (
                            <span className="flex h-11 w-11 items-center justify-center rounded-full bg-brand-600 font-bold uppercase text-white">
                                {report.userFullName.charAt(0)}
                            </span>
                        )}
                        <div>
                            <p className="font-semibold">{report.userFullName}</p>
                            <p className="text-xs text-ink/50">Posted {formatDate(report.createdAt)}</p>
                        </div>
                    </div>

                    {!isOwner && report.type === 'FOUND' && report.status === 'ACTIVE' && (
                        <div className="mt-5">
                            <ClaimForm reportId={report.id} />
                        </div>
                    )}

                    {isOwner && (
                        <div className="mt-5 space-y-3">
                            <div className="flex flex-wrap items-center gap-2">
                                <Link
                                    to={`/reports/${report.id}/edit`}
                                    className="rounded-full bg-brand-600 px-5 py-2 text-sm font-semibold text-white shadow-sm transition hover:bg-brand-700"
                                >
                                    Edit
                                </Link>

                                {report.status !== 'REMOVED' && (
                                    <button
                                        onClick={() =>
                                            statusMutation.mutate(report.status === 'RESOLVED' ? 'ACTIVE' : 'RESOLVED')
                                        }
                                        disabled={statusMutation.isPending}
                                        className="rounded-full border border-brand-600/30 px-5 py-2 text-sm font-semibold text-brand-700 transition hover:bg-brand-50 disabled:opacity-60"
                                    >
                                        {report.status === 'RESOLVED' ? 'Reopen' : 'Mark as resolved'}
                                    </button>
                                )}

                                {!confirmDelete ? (
                                    <button
                                        onClick={() => setConfirmDelete(true)}
                                        className="rounded-full border border-red-200 px-5 py-2 text-sm font-semibold text-red-600 transition hover:bg-red-50"
                                    >
                                        Delete
                                    </button>
                                ) : (
                                    <span className="flex items-center gap-2 rounded-full bg-red-50 py-1 pl-4 pr-1 text-sm text-red-700">
                                        Delete permanently?
                                        <button
                                            onClick={() => deleteMutation.mutate()}
                                            disabled={deleteMutation.isPending}
                                            className="rounded-full bg-red-600 px-4 py-1.5 font-semibold text-white hover:bg-red-700 disabled:opacity-60"
                                        >
                                            Yes, delete
                                        </button>
                                        <button
                                            onClick={() => setConfirmDelete(false)}
                                            className="rounded-full px-3 py-1.5 font-semibold hover:bg-red-100"
                                        >
                                            Cancel
                                        </button>
                                    </span>
                                )}
                            </div>

                            {actionError && (
                                <p className="rounded-xl bg-red-50 px-4 py-3 text-sm text-red-700">
                                    {actionError.message}
                                </p>
                            )}
                        </div>
                    )}
                </div>
            </div>

            {isOwner && report.status === 'ACTIVE' && <MatchesSection reportId={report.id} />}
        </div>
    )
}