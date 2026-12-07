import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { reportsApi } from '../api/reports'
import { ApiError } from '../api/client'
import { useAuth } from '../context/useAuth'
import ReportForm, { type ReportFormValues } from '../components/ReportForm'

export default function EditReportPage() {
    const { id } = useParams()
    const reportId = Number(id)
    const navigate = useNavigate()
    const queryClient = useQueryClient()
    const { user } = useAuth()
    const [partialError, setPartialError] = useState<string | null>(null)

    const reportQuery = useQuery({
        queryKey: ['report', reportId],
        queryFn: () => reportsApi.getById(reportId),
    })
    const imagesQuery = useQuery({
        queryKey: ['report-images', reportId],
        queryFn: () => reportsApi.images(reportId),
    })

    const mutation = useMutation({
        mutationFn: async ({
                               values,
                               files,
                               removedIds,
                           }: {
            values: ReportFormValues
            files: File[]
            removedIds: number[]
        }) => {
            await reportsApi.update(reportId, {
                title: values.title,
                description: values.description,
                categoryId: Number(values.categoryId),
                city: values.city,
                location: values.location,
                eventDate: values.eventDate,
            })

            let failed = 0
            for (const imageId of removedIds) {
                try {
                    await reportsApi.deleteImage(reportId, imageId)
                } catch {
                    failed++
                }
            }
            for (const file of files) {
                try {
                    await reportsApi.uploadImage(reportId, file)
                } catch {
                    failed++
                }
            }
            return failed
        },
        onSuccess: (failed) => {
            queryClient.invalidateQueries({ queryKey: ['report', reportId] })
            queryClient.invalidateQueries({ queryKey: ['report-images', reportId] })
            queryClient.invalidateQueries({ queryKey: ['reports'] })
            if (failed > 0) {
                setPartialError(`Changes were saved, but ${failed} image operation(s) failed.`)
            } else {
                navigate(`/reports/${reportId}`)
            }
        },
    })

    if (reportQuery.isPending || imagesQuery.isPending) {
        return <p className="text-ink/60">Loading...</p>
    }
    if (reportQuery.isError) {
        return (
            <div className="rounded-3xl bg-white p-10 text-center shadow-sm">
                <h1 className="text-2xl font-bold text-brand-900">Report not found</h1>
                <Link to="/reports" className="mt-4 inline-block font-semibold text-brand-600 hover:underline">
                    ← Back to reports
                </Link>
            </div>
        )
    }

    const report = reportQuery.data
    if (user?.id !== report.userId) {
        return (
            <div className="rounded-3xl bg-white p-10 text-center shadow-sm">
                <h1 className="text-2xl font-bold text-brand-900">You can only edit your own reports</h1>
                <Link to={`/reports/${report.id}`} className="mt-4 inline-block font-semibold text-brand-600 hover:underline">
                    ← Back to the report
                </Link>
            </div>
        )
    }

    return (
        <div className="mx-auto max-w-2xl">
            <Link to={`/reports/${report.id}`} className="text-sm font-semibold text-brand-600 hover:underline">
                ← Back to the report
            </Link>
            <h1 className="mt-3 text-3xl font-bold text-brand-900">Edit report</h1>

            <ReportForm
                mode="edit"
                initial={{
                    type: report.type,
                    title: report.title,
                    description: report.description,
                    categoryId: String(report.category.id),
                    city: report.city,
                    location: report.location,
                    eventDate: report.eventDate,
                }}
                existingImages={imagesQuery.data ?? []}
                submitting={mutation.isPending}
                error={mutation.error instanceof ApiError ? mutation.error : null}
                notice={
                    partialError && (
                        <p className="rounded-xl bg-sun-100 px-4 py-3 text-sm text-brand-900">
                            {partialError}{' '}
                            <Link to={`/reports/${report.id}`} className="font-semibold underline">View report</Link>
                        </p>
                    )
                }
                onSubmit={(values, files, removedIds) => mutation.mutate({ values, files, removedIds })}
            />
        </div>
    )
}