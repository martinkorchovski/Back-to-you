import { keepPreviousData, useQuery } from '@tanstack/react-query'
import { useSearchParams } from 'react-router'
import { categoriesApi } from '../api/categories'
import { reportsApi } from '../api/reports'
import Pagination from '../components/Pagination'
import ReportCard from '../components/ReportCard'
import ReportFiltersForm, { type FilterValues } from '../components/ReportFiltersForm'

const PAGE_SIZE = 9

export default function ReportsPage() {
    const [searchParams, setSearchParams] = useSearchParams()

    const typeParam = searchParams.get('type')
    const values: FilterValues = {
        type: typeParam === 'LOST' || typeParam === 'FOUND' ? typeParam : '',
        categoryId: searchParams.get('categoryId') ?? '',
        city: searchParams.get('city') ?? '',
        keyword: searchParams.get('keyword') ?? '',
        dateFrom: searchParams.get('dateFrom') ?? '',
        dateTo: searchParams.get('dateTo') ?? '',
    }
    const page = Math.max(0, Number(searchParams.get('page')) || 0)

    const categoriesQuery = useQuery({
        queryKey: ['categories'],
        queryFn: categoriesApi.list,
        staleTime: 5 * 60 * 1000,
    })

    const reportsQuery = useQuery({
        queryKey: ['reports', values, page],
        queryFn: () => reportsApi.search({ ...values, page, size: PAGE_SIZE }),
        placeholderData: keepPreviousData,
    })

    function applyFilters(next: FilterValues) {
        const params = new URLSearchParams()
        Object.entries(next).forEach(([key, value]) => {
            if (value.trim()) {
                params.set(key, value.trim())
            }
        })
        setSearchParams(params)
    }

    function changePage(newPage: number) {
        const params = new URLSearchParams(searchParams)
        if (newPage > 0) {
            params.set('page', String(newPage))
        } else {
            params.delete('page')
        }
        setSearchParams(params)
        window.scrollTo({ top: 0, behavior: 'smooth' })
    }

    const categories = categoriesQuery.data ?? []
    const data = reportsQuery.data

    return (
        <div>
            <h1 className="text-2xl font-bold">Lost and found reports</h1>

            <div className="mt-4">
                <ReportFiltersForm
                    key={`${searchParams.toString()}|${categories.length}`}
                    values={values}
                    categories={categories}
                    onSubmit={applyFilters}
                    onClear={() => setSearchParams({})}
                />
            </div>

            <div className="mt-6">
                {reportsQuery.isPending && <p className="text-slate-500">Loading...</p>}

                {reportsQuery.isError && (
                    <p className="rounded-md bg-red-50 px-3 py-2 text-sm text-red-700">
                        {reportsQuery.error instanceof Error
                            ? reportsQuery.error.message
                            : 'Failed to load reports'}
                    </p>
                )}

                {data && data.content.length === 0 && (
                    <p className="text-slate-500">No reports found.</p>
                )}

                {data && data.content.length > 0 && (
                    <>
                        <p className="mb-3 text-sm text-slate-500">{data.totalElements} reports</p>
                        <div
                            className={`grid gap-4 sm:grid-cols-2 lg:grid-cols-3 ${
                                reportsQuery.isPlaceholderData ? 'opacity-60' : ''
                            }`}
                        >
                            {data.content.map((report) => (
                                <ReportCard key={report.id} report={report} />
                            ))}
                        </div>
                        <Pagination page={page} totalPages={data.totalPages} onChange={changePage} />
                    </>
                )}
            </div>
        </div>
    )
}