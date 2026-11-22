import { Link } from 'react-router'

export default function HomePage() {
    return (
        <div>
            <h1 className="text-3xl font-bold">Lost something? Found something?</h1>
            <p className="mt-2 text-slate-600">
                BackToYou helps people get their belongings back.
            </p>
            <Link
                to="/reports"
                className="mt-6 inline-block rounded-md bg-indigo-600 px-4 py-2 font-medium text-white hover:bg-indigo-700"
            >
                Browse reports
            </Link>
        </div>
    )
}