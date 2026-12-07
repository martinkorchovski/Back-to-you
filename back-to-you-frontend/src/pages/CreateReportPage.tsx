import { useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { reportsApi } from '../api/reports'
import { ApiError } from '../api/client'
import ReportForm, { type ReportFormValues } from '../components/ReportForm'

export default function CreateReportPage() {
    const navigate = useNavigate()
    const queryClient = useQueryClient()
    const [partialError, setPartialError] = useState<string | null>(null)

    const mutation = useMutation({
        mutationFn: async ({ values, files }: { values: ReportFormValues; files: File[] }) => {
            const report = await reportsApi.create({
                ...values,
                categoryId: Number(values.categoryId),
            })
            let failed = 0
            for (const file of files) {
                try {
                    await reportsApi.uploadImage(report.id, file)
                } catch {
                    failed++
                }
            }
            return { report, failed }
        },
        onSuccess: ({ report, failed }) => {
            queryClient.invalidateQueries({ queryKey: ['reports'] })
            if (failed > 0) {
                setPartialError(`The report was created, but ${failed} image(s) could not be uploaded.`)
            } else {
                navigate(`/reports/${report.id}`)
            }
        },
    })

    return (
        <div className="mx-auto max-w-2xl">
            <h1 className="text-3xl font-bold text-brand-900">New report</h1>
            <p className="mt-1 text-ink/60">Describe what you lost or found.</p>

            <ReportForm
                mode="create"
                submitting={mutation.isPending || mutation.isSuccess}
                error={mutation.error instanceof ApiError ? mutation.error : null}
                notice={
                    partialError && (
                        <p className="rounded-xl bg-sun-100 px-4 py-3 text-sm text-brand-900">
                            {partialError}{' '}
                            <Link to="/reports" className="font-semibold underline">Go to reports</Link>
                        </p>
                    )
                }
                onSubmit={(values, files) => mutation.mutate({ values, files })}
            />
        </div>
    )
}