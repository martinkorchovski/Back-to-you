import { useState } from 'react'
import { Link } from 'react-router'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { claimsApi } from '../api/claims'
import { ApiError } from '../api/client'
import type { Claim, ClaimStatus } from '../types/api'

type Scope = 'received' | 'sent'
type Action = 'accept' | 'reject' | 'complete'

const statusStyle: Record<ClaimStatus, string> = {
    PENDING: 'bg-sun-100 text-brand-900',
    ACCEPTED: 'bg-brand-100 text-brand-700',
    REJECTED: 'bg-red-50 text-red-600',
    COMPLETED: 'bg-brand-600 text-white',
}

function formatDateTime(value: string) {
    return new Date(value).toLocaleString('en-GB', {
        day: '2-digit',
        month: 'short',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit',
    })
}

function ClaimCard({
                       claim,
                       scope,
                       busy,
                       error,
                       onDecide,
                   }: {
    claim: Claim
    scope: Scope
    busy: boolean
    error: string | null
    onDecide: (action: Action) => void
}) {
    return (
        <div className="rounded-3xl border border-black/5 bg-white p-6 shadow-sm">
            <div className="flex flex-wrap items-start justify-between gap-3">
                <div>
                    <Link to={`/reports/${claim.reportId}`} className="text-lg font-semibold text-brand-900 hover:underline">
                        {claim.reportTitle}
                    </Link>
                    <p className="mt-0.5 text-sm text-ink/55">
                        {scope === 'received' ? `From ${claim.claimantFullName}` : 'Your claim'} ·{' '}
                        {formatDateTime(claim.createdAt)}
                    </p>
                </div>
                <span className={`rounded-full px-3 py-1 text-xs font-bold uppercase ${statusStyle[claim.status]}`}>
                    {claim.status}
                </span>
            </div>

            <div className="mt-4 grid gap-4 sm:grid-cols-2">
                <div className="rounded-2xl bg-cream p-4">
                    <p className="text-xs font-semibold uppercase tracking-wide text-ink/50">Message</p>
                    <p className="mt-1 whitespace-pre-line text-sm">{claim.message}</p>
                </div>
                <div className="rounded-2xl bg-cream p-4">
                    <p className="text-xs font-semibold uppercase tracking-wide text-ink/50">Private proof</p>
                    <p className="mt-1 whitespace-pre-line text-sm">{claim.privateProof}</p>
                </div>
            </div>

            {scope === 'received' && (claim.status === 'PENDING' || claim.status === 'ACCEPTED') && (
                <div className="mt-4 flex flex-wrap items-center gap-2">
                    {claim.status === 'PENDING' && (
                        <>
                            <button
                                onClick={() => onDecide('accept')}
                                disabled={busy}
                                className="rounded-full bg-brand-600 px-5 py-2 text-sm font-semibold text-white transition hover:bg-brand-700 disabled:opacity-60"
                            >
                                Accept
                            </button>
                            <button
                                onClick={() => onDecide('reject')}
                                disabled={busy}
                                className="rounded-full border border-red-200 px-5 py-2 text-sm font-semibold text-red-600 transition hover:bg-red-50 disabled:opacity-60"
                            >
                                Reject
                            </button>
                        </>
                    )}
                    {claim.status === 'ACCEPTED' && (
                        <>
                            <button
                                onClick={() => onDecide('complete')}
                                disabled={busy}
                                className="rounded-full bg-sun-500 px-5 py-2 text-sm font-semibold text-brand-900 transition hover:bg-sun-400 disabled:opacity-60"
                            >
                                Mark as returned
                            </button>
                            <span className="text-xs text-ink/55">
                                Press this after you hand the item back. The report will be closed.
                            </span>
                        </>
                    )}
                </div>
            )}

            {scope === 'sent' && claim.status === 'ACCEPTED' && (
                <p className="mt-4 rounded-xl bg-brand-50 px-4 py-3 text-sm text-brand-900">
                    Your claim was accepted. Arrange the handover with the finder.
                </p>
            )}

            {error && <p className="mt-3 rounded-xl bg-red-50 px-4 py-3 text-sm text-red-700">{error}</p>}
        </div>
    )
}

export default function ClaimsPage() {
    const queryClient = useQueryClient()
    const [scope, setScope] = useState<Scope>('received')

    const query = useQuery({
        queryKey: ['claims', scope],
        queryFn: scope === 'received' ? claimsApi.received : claimsApi.sent,
    })

    const mutation = useMutation({
        mutationFn: ({ id, action }: { id: number; action: Action }) => claimsApi.decide(id, action),
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['claims'] })
            queryClient.invalidateQueries({ queryKey: ['reports'] })
            queryClient.invalidateQueries({ queryKey: ['report'] })
        },
    })

    const tabClass = (active: boolean) =>
        `rounded-full px-5 py-2 text-sm font-semibold transition ${
            active ? 'bg-brand-600 text-white shadow-sm' : 'text-ink/60 hover:text-ink'
        }`

    const claims = query.data ?? []
    const failedId = mutation.isError ? mutation.variables?.id : undefined
    const failedMessage =
        mutation.error instanceof ApiError ? mutation.error.message : 'Something went wrong'

    return (
        <div>
            <div className="flex flex-wrap items-center justify-between gap-4">
                <h1 className="text-3xl font-bold text-brand-900">Claims</h1>
                <div className="flex gap-1 rounded-full bg-white p-1 shadow-sm ring-1 ring-black/5">
                    <button onClick={() => setScope('received')} className={tabClass(scope === 'received')}>
                        Received
                    </button>
                    <button onClick={() => setScope('sent')} className={tabClass(scope === 'sent')}>
                        Sent
                    </button>
                </div>
            </div>

            <p className="mt-2 text-sm text-ink/60">
                {scope === 'received'
                    ? 'People who claim the items you found.'
                    : 'Claims you sent for items other people found.'}
            </p>

            <div className="mt-6 space-y-4">
                {query.isPending && <p className="text-ink/60">Loading...</p>}
                {query.isError && <p className="text-red-600">Could not load claims.</p>}

                {query.data && claims.length === 0 && (
                    <div className="rounded-3xl bg-white px-6 py-12 text-center text-ink/60 shadow-sm">
                        {scope === 'received' ? 'No one has claimed your items yet.' : 'You have not sent any claims.'}
                    </div>
                )}

                {claims.map((claim) => (
                    <ClaimCard
                        key={claim.id}
                        claim={claim}
                        scope={scope}
                        busy={mutation.isPending && mutation.variables?.id === claim.id}
                        error={failedId === claim.id ? failedMessage : null}
                        onDecide={(action) => mutation.mutate({ id: claim.id, action })}
                    />
                ))}
            </div>
        </div>
    )
}