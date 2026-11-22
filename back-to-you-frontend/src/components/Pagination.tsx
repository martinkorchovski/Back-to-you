interface PaginationProps {
    page: number
    totalPages: number
    onChange: (page: number) => void
}

const buttonClass =
    'rounded-md border border-slate-300 bg-white px-3 py-1.5 text-sm font-medium hover:bg-slate-100 disabled:cursor-not-allowed disabled:opacity-50'

export default function Pagination({ page, totalPages, onChange }: PaginationProps) {
    if (totalPages <= 1) {
        return null
    }

    return (
        <div className="mt-6 flex items-center justify-center gap-4">
            <button className={buttonClass} disabled={page === 0} onClick={() => onChange(page - 1)}>
                Previous
            </button>
            <span className="text-sm text-slate-600">
        Page {page + 1} of {totalPages}
      </span>
            <button
                className={buttonClass}
                disabled={page >= totalPages - 1}
                onClick={() => onChange(page + 1)}
            >
                Next
            </button>
        </div>
    )
}