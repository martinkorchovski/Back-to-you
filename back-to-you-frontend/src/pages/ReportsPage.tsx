import { keepPreviousData, useQuery } from '@tanstack/react-query'
import { Link, useSearchParams } from 'react-router'
import { categoriesApi } from '../api/categories'
import { reportsApi } from '../api/reports'
import { useAuth } from '../context/useAuth'
import Pagination from '../components/Pagination'
import ReportCard from '../components/ReportCard'
import ReportFiltersForm, { type FilterValues } from '../components/ReportFiltersForm'

const PAGE_SIZE = 9

export default function ReportsPage() {
    const { user } = useAuth()
    const [searchParams, setSearchParams] = useSearchParams()

    const scope = searchParams.get('scope') === 'mine' && user ? 'mine' : 'all'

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
        queryKey: ['reports', scope, values, page],
        queryFn: () =>
            reportsApi.search({
                ...values,
                userId: scope === 'mine' ? user?.id : undefined,
                page,
                size: PAGE_SIZE,
            }),
        placeholderData: keepPreviousData,
    })

    function switchScope(next: 'all' | 'mine') {
        setSearchParams(next === 'mine' ? { scope: 'mine' } : {})
    }

    function applyFilters(next: FilterValues) {
        const params = new URLSearchParams()
        if (scope === 'mine') {
            params.set('scope', 'mine')
        }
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

    const tabClass = (active: boolean) =>
        `rounded-full px-5 py-2 text-sm font-semibold transition ${
            active ? 'bg-brand-600 text-white shadow-sm' : 'text-ink/60 hover:text-ink'
        }`

    return (
        <div>
            <div className="flex flex-wrap items-center justify-between gap-4">
                <h1 className="text-3xl font-bold text-brand-900">Lost and found reports</h1>

                <div className="flex gap-1 rounded-full bg-white p-1 shadow-sm ring-1 ring-black/5">
                    <button onClick={() => switchScope('all')} className={tabClass(scope === 'all')}>
                        All reports
                    </button>
                    <button onClick={() => switchScope('mine')} className={tabClass(scope === 'mine')}>
                        My reports
                    </button>
                </div>
            </div>

            <div className="mt-6">
                <ReportFiltersForm
                    key={`${searchParams.toString()}|${categories.length}`}
                    values={values}
                    categories={categories}
                    onSubmit={applyFilters}
                    onClear={() => setSearchParams(scope === 'mine' ? { scope: 'mine' } : {})}
                />
            </div>

            <div className="mt-6">
                {reportsQuery.isPending && <p className="text-ink/60">Loading...</p>}

                {reportsQuery.isError && (
                    <p className="rounded-xl bg-red-50 px-4 py-3 text-sm text-red-700">
                        {reportsQuery.error instanceof Error ? reportsQuery.error.message : 'Failed to load reports'}
                    </p>
                )}

                {data && data.content.length === 0 && (
                    <div className="rounded-3xl bg-white px-6 py-12 text-center shadow-sm">
                        {scope === 'mine' ? (
                            <>
                                <p className="text-ink/60">You have not posted any reports yet.</p>
                                <Link
                                    to="/reports/new"
                                    className="mt-4 inline-block rounded-full bg-brand-600 px-6 py-2.5 text-sm font-semibold text-white hover:bg-brand-700"
                                >
                                    Create your first report
                                </Link>
                            </>
                        ) : (
                            <p className="text-ink/60">No reports found.</p>
                        )}
                    </div>
                )}

                {data && data.content.length > 0 && (
                    <>
                        <p className="mb-3 text-sm text-ink/55">
                            {data.totalElements} {data.totalElements === 1 ? 'report' : 'reports'}
                        </p>
                        <div
                            className={`grid gap-5 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 2xl:grid-cols-5 ${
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