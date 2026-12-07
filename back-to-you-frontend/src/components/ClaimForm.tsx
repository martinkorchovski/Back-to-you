import { useState, type FormEvent } from 'react'
import { useMutation } from '@tanstack/react-query'
import { claimsApi } from '../api/claims'
import { ApiError } from '../api/client'

const inputClass = 'w-full rounded-xl border border-black/10 bg-white px-4 py-2.5 text-sm outline-none transition focus:border-brand-500 focus:ring-2 focus:ring-brand-200'

export default function ClaimForm({ reportId }: { reportId: number }) {
    const [open, setOpen] = useState(false)
    const [message, setMessage] = useState('')
    const [privateProof, setPrivateProof] = useState('')

    const mutation = useMutation({
        mutationFn: () => claimsApi.create(reportId, { message, privateProof }),
    })

    function onSubmit(e: FormEvent) {
        e.preventDefault()
        mutation.mutate()
    }

    if (mutation.isSuccess) {
        return (
            <div className="rounded-2xl bg-brand-50 px-5 py-4 text-sm text-brand-900">
                <p className="font-semibold">Your claim was sent.</p>
                <p className="mt-1 text-brand-900/70">The finder will review it and you will be notified of the decision.</p>
            </div>
        )
    }

    if (!open) {
        return (
            <button onClick={() => setOpen(true)} className="w-full rounded-full bg-sun-500 py-3 font-semibold text-brand-900 shadow-sm transition hover:bg-sun-400">
                This is mine, send a claim
            </button>
        )
    }

    const error = mutation.error instanceof ApiError ? mutation.error : null
    const fe = error?.fieldErrors ?? {}

    return (
        <form onSubmit={onSubmit} className="space-y-4 rounded-2xl bg-cream p-5">
            <label className="block">
                <span className="mb-1.5 block text-sm font-semibold text-brand-900">Message</span>
                <textarea
                    className={inputClass}
                    rows={3}
                    maxLength={1000}
                    required
                    value={message}
                    onChange={(e) => setMessage(e.target.value)}
                    placeholder="Hi, I think this is my item..."
                />
                {fe.message && <span className="mt-1 block text-xs text-red-600">{fe.message}</span>}
            </label>

            <label className="block">
                <span className="mb-1.5 block text-sm font-semibold text-brand-900">Private proof</span>
                <textarea
                    className={inputClass}
                    rows={3}
                    maxLength={1000}
                    required
                    value={privateProof}
                    onChange={(e) => setPrivateProof(e.target.value)}
                    placeholder="Something only the owner would know (a scratch, a sticker, contents...)"
                />
                <span className="mt-1 block text-xs text-ink/50">Only the finder can see this. It helps them verify that the item is yours.</span>
                {fe.privateProof && <span className="mt-1 block text-xs text-red-600">{fe.privateProof}</span>}
            </label>

            {error && !error.fieldErrors && (
                <p className="rounded-xl bg-red-50 px-4 py-3 text-sm text-red-700">{error.message}</p>
            )}

            <div className="flex gap-2">
                <button
                    type="submit"
                    disabled={mutation.isPending}
                    className="flex-1 rounded-full bg-brand-600 py-2.5 text-sm font-semibold text-white transition hover:bg-brand-700 disabled:opacity-60"
                >
                    {mutation.isPending ? 'Sending...' : 'Send claim'}
                </button>
                <button
                    type="button"
                    onClick={() => setOpen(false)}
                    className="rounded-full px-5 py-2.5 text-sm font-semibold text-ink/60 hover:bg-black/5"
                >
                    Cancel
                </button>
            </div>
        </form>
    )
}