import type { SyntheticEvent } from 'react'
import type { Category } from '../types/api'

export interface FilterValues {
    type: string
    categoryId: string
    city: string
    keyword: string
    dateFrom: string
    dateTo: string
}

interface ReportFiltersFormProps {
    values: FilterValues
    categories: Category[]
    onSubmit: (values: FilterValues) => void
    onClear: () => void
}

const inputClass = 'mt-1 w-full rounded-md border border-slate-300 bg-white px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-indigo-500'
const labelClass = 'block text-sm font-medium text-slate-700'

export default function ReportFiltersForm({
                                              values,
                                              categories,
                                              onSubmit,
                                              onClear,
                                          }: ReportFiltersFormProps) {
    function handleSubmit(event: SyntheticEvent<HTMLFormElement>) {
        event.preventDefault()
        const data = new FormData(event.currentTarget)
        const read = (name: string) => String(data.get(name) ?? '')

        onSubmit({
            type: read('type'),
            categoryId: read('categoryId'),
            city: read('city'),
            keyword: read('keyword'),
            dateFrom: read('dateFrom'),
            dateTo: read('dateTo'),
        })
    }

    return (
        <form
            onSubmit={handleSubmit}
            className="grid gap-4 rounded-lg border border-slate-200 bg-white p-4 sm:grid-cols-2 lg:grid-cols-3"
        >
            <div>
                <label htmlFor="keyword" className={labelClass}>
                    Search
                </label>
                <input
                    id="keyword"
                    name="keyword"
                    defaultValue={values.keyword}
                    placeholder="wallet, keys, phone..."
                    className={inputClass}
                />
            </div>

            <div>
                <label htmlFor="type" className={labelClass}>
                    Type
                </label>
                <select id="type" name="type" defaultValue={values.type} className={inputClass}>
                    <option value="">All</option>
                    <option value="LOST">Lost</option>
                    <option value="FOUND">Found</option>
                </select>
            </div>

            <div>
                <label htmlFor="categoryId" className={labelClass}>
                    Category
                </label>
                <select
                    id="categoryId"
                    name="categoryId"
                    defaultValue={values.categoryId}
                    className={inputClass}
                >
                    <option value="">All</option>
                    {categories.map((category) => (
                        <option key={category.id} value={category.id}>
                            {category.name}
                        </option>
                    ))}
                </select>
            </div>

            <div>
                <label htmlFor="city" className={labelClass}>
                    City
                </label>
                <input
                    id="city"
                    name="city"
                    defaultValue={values.city}
                    placeholder="Skopje"
                    className={inputClass}
                />
            </div>

            <div>
                <label htmlFor="dateFrom" className={labelClass}>
                    Date from
                </label>
                <input
                    id="dateFrom"
                    name="dateFrom"
                    type="date"
                    defaultValue={values.dateFrom}
                    className={inputClass}
                />
            </div>

            <div>
                <label htmlFor="dateTo" className={labelClass}>
                    Date to
                </label>
                <input
                    id="dateTo"
                    name="dateTo"
                    type="date"
                    defaultValue={values.dateTo}
                    className={inputClass}
                />
            </div>

            <div className="flex gap-2 sm:col-span-2 lg:col-span-3">
                <button
                    type="submit"
                    className="rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700"
                >
                    Search
                </button>
                <button
                    type="button"
                    onClick={onClear}
                    className="rounded-md border border-slate-300 px-4 py-2 text-sm font-medium hover:bg-slate-100"
                >
                    Clear
                </button>
            </div>
        </form>
    )
}