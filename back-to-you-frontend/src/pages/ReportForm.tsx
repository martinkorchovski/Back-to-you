import { useEffect, useMemo, useState, type FormEvent, type ReactNode } from 'react'
import { useQuery } from '@tanstack/react-query'
import { categoriesApi } from '../api/categories'
import { ApiError, assetUrl } from '../api/client'
import type { ReportImage, ReportType } from '../types/api'

const MAX_IMAGES = 5
const MAX_SIZE = 5 * 1024 * 1024
const ALLOWED = ['image/jpeg', 'image/png', 'image/webp']

const inputClass =
    'w-full rounded-xl border border-black/10 bg-white px-4 py-2.5 text-sm outline-none transition focus:border-brand-500 focus:ring-2 focus:ring-brand-200'

export interface ReportFormValues {
    type: ReportType
    title: string
    description: string
    categoryId: string
    city: string
    location: string
    eventDate: string
}

interface Props {
    mode: 'create' | 'edit'
    initial?: Partial<ReportFormValues>
    existingImages?: ReportImage[]
    submitting: boolean
    error: ApiError | null
    notice?: ReactNode
    onSubmit: (values: ReportFormValues, newFiles: File[], removedImageIds: number[]) => void
}

function Field({ label, error, children }: { label: string; error?: string; children: ReactNode }) {
    return (
        <label className="block">
            <span className="mb-1.5 block text-sm font-semibold text-brand-900">{label}</span>
            {children}
            {error && <span className="mt-1 block text-xs text-red-600">{error}</span>}
        </label>
    )
}

export default function ReportForm({ mode, initial, existingImages = [], submitting, error, notice, onSubmit }: Props) {
    const today = new Date().toISOString().slice(0, 10)

    const [type, setType] = useState<ReportType>(initial?.type ?? 'LOST')
    const [title, setTitle] = useState(initial?.title ?? '')
    const [description, setDescription] = useState(initial?.description ?? '')
    const [categoryId, setCategoryId] = useState(initial?.categoryId ?? '')
    const [city, setCity] = useState(initial?.city ?? '')
    const [location, setLocation] = useState(initial?.location ?? '')
    const [eventDate, setEventDate] = useState(initial?.eventDate ?? today)
    const [files, setFiles] = useState<File[]>([])
    const [removedIds, setRemovedIds] = useState<number[]>([])
    const [imageError, setImageError] = useState<string | null>(null)

    const { data: categories } = useQuery({ queryKey: ['categories'], queryFn: categoriesApi.list })

    const previews = useMemo(() => files.map((f) => URL.createObjectURL(f)), [files])
    useEffect(() => {
        return () => previews.forEach((url) => URL.revokeObjectURL(url))
    }, [previews])

    const keptImages = existingImages.filter((img) => !removedIds.includes(img.id))
    const totalImages = keptImages.length + files.length

    function onPickFiles(list: FileList | null) {
        setImageError(null)
        if (!list) return
        const next = [...files]
        for (const file of Array.from(list)) {
            if (!ALLOWED.includes(file.type)) {
                setImageError('Only JPEG, PNG and WebP images are allowed.')
                continue
            }
            if (file.size > MAX_SIZE) {
                setImageError('Each image can be at most 5 MB.')
                continue
            }
            if (keptImages.length + next.length >= MAX_IMAGES) {
                setImageError(`A report can have at most ${MAX_IMAGES} images.`)
                break
            }
            next.push(file)
        }
        setFiles(next)
    }

    function handleSubmit(e: FormEvent) {
        e.preventDefault()
        onSubmit({ type, title, description, categoryId, city, location, eventDate }, files, removedIds)
    }

    const fe = error?.fieldErrors ?? {}

    return (
        <form onSubmit={handleSubmit} className="mt-8 space-y-5 rounded-3xl border border-black/5 bg-white p-7 shadow-sm">
            {mode === 'create' ? (
                <div className="grid grid-cols-2 gap-2 rounded-2xl bg-cream p-1">
                    {(['LOST', 'FOUND'] as const).map((t) => (
                        <button
                            key={t}
                            type="button"
                            onClick={() => setType(t)}
                            className={`rounded-xl py-2.5 text-sm font-semibold transition ${
                                type === t
                                    ? t === 'LOST'
                                        ? 'bg-brand-600 text-white shadow-sm'
                                        : 'bg-sun-500 text-brand-900 shadow-sm'
                                    : 'text-ink/60 hover:text-ink'
                            }`}
                        >
                            {t === 'LOST' ? 'I lost something' : 'I found something'}
                        </button>
                    ))}
                </div>
            ) : (
                <p className="text-sm text-ink/60">
                    Type:{' '}
                    <span className="font-semibold text-brand-900">{type === 'LOST' ? 'Lost' : 'Found'}</span>{' '}
                    (cannot be changed)
                </p>
            )}

            <Field label="Title" error={fe.title}>
                <input className={inputClass} value={title} maxLength={150} required
                       onChange={(e) => setTitle(e.target.value)} placeholder="Black leather wallet" />
            </Field>

            <Field label="Description" error={fe.description}>
                <textarea className={inputClass} rows={4} value={description} maxLength={2000} required
                          onChange={(e) => setDescription(e.target.value)}
                          placeholder="Colour, brand, distinctive marks..." />
            </Field>

            <div className="grid gap-5 sm:grid-cols-2">
                <Field label="Category" error={fe.categoryId}>
                    <select className={inputClass} value={categoryId} required
                            onChange={(e) => setCategoryId(e.target.value)}>
                        <option value="">Select...</option>
                        {categories?.map((c) => (
                            <option key={c.id} value={c.id}>{c.name}</option>
                        ))}
                    </select>
                </Field>
                <Field label="Date" error={fe.eventDate}>
                    <input type="date" className={inputClass} value={eventDate} max={today} required
                           onChange={(e) => setEventDate(e.target.value)} />
                </Field>
                <Field label="City" error={fe.city}>
                    <input className={inputClass} value={city} required
                           onChange={(e) => setCity(e.target.value)} placeholder="Skopje" />
                </Field>
                <Field label="Location" error={fe.location}>
                    <input className={inputClass} value={location} required
                           onChange={(e) => setLocation(e.target.value)} placeholder="Near the main bus station" />
                </Field>
            </div>

            <div>
                <span className="mb-1.5 block text-sm font-semibold text-brand-900">
                    Photos <span className="font-normal text-ink/50">(up to {MAX_IMAGES})</span>
                </span>
                <div className="flex flex-wrap gap-3">
                    {keptImages.map((img) => (
                        <div key={img.id} className="relative h-24 w-24 overflow-hidden rounded-2xl ring-1 ring-black/10">
                            <img src={assetUrl(img.url) ?? ''} alt="" className="h-full w-full object-cover" />
                            <button
                                type="button"
                                onClick={() => setRemovedIds([...removedIds, img.id])}
                                className="absolute right-1 top-1 flex h-6 w-6 items-center justify-center rounded-full bg-black/60 text-xs text-white hover:bg-black/80"
                                aria-label="Remove image"
                            >
                                ✕
                            </button>
                        </div>
                    ))}
                    {previews.map((src, i) => (
                        <div key={src} className="relative h-24 w-24 overflow-hidden rounded-2xl ring-2 ring-brand-500">
                            <img src={src} alt="" className="h-full w-full object-cover" />
                            <button
                                type="button"
                                onClick={() => setFiles(files.filter((_, idx) => idx !== i))}
                                className="absolute right-1 top-1 flex h-6 w-6 items-center justify-center rounded-full bg-black/60 text-xs text-white hover:bg-black/80"
                                aria-label="Remove image"
                            >
                                ✕
                            </button>
                        </div>
                    ))}
                    {totalImages < MAX_IMAGES && (
                        <label className="flex h-24 w-24 cursor-pointer flex-col items-center justify-center rounded-2xl border-2 border-dashed border-brand-200 text-brand-600 transition hover:bg-brand-50">
                            <span className="text-2xl leading-none">+</span>
                            <span className="text-xs">Add</span>
                            <input
                                type="file"
                                accept="image/jpeg,image/png,image/webp"
                                multiple
                                className="hidden"
                                onChange={(e) => {
                                    onPickFiles(e.target.files)
                                    e.target.value = ''
                                }}
                            />
                        </label>
                    )}
                </div>
                {imageError && <p className="mt-2 text-xs text-red-600">{imageError}</p>}
            </div>

            {error && !error.fieldErrors && (
                <p className="rounded-xl bg-red-50 px-4 py-3 text-sm text-red-700">{error.message}</p>
            )}
            {notice}

            <button
                type="submit"
                disabled={submitting}
                className="w-full rounded-full bg-brand-600 py-3 font-semibold text-white shadow-sm transition hover:bg-brand-700 disabled:opacity-60"
            >
                {submitting ? 'Saving...' : mode === 'create' ? 'Publish report' : 'Save changes'}
            </button>
        </form>
    )
}