import { Link } from 'react-router'

const sections: { title: string; steps: string[] }[] = [
    {
        title: 'Getting started',
        steps: [
            'Click Register and create an account with your name, email and password.',
            'Log in with your email and password. You stay logged in until you press Logout.',
            'You can switch between light and dark mode with the sun/moon button in the top menu.',
        ],
    },
    {
        title: 'I lost something',
        steps: [
            'Click "+ New report" in the top menu and choose "I lost something".',
            'Enter a clear title and a description with details (colour, brand, marks), then pick a category.',
            'Enter the city, the place where you think you lost it and the date.',
            'Add up to 5 photos if you have them. Reports with photos are found faster.',
            'After publishing, open your report. The "Possible matches" section lists found items that look similar, with a match percentage.',
        ],
    },
    {
        title: 'I found something',
        steps: [
            'Click "+ New report" and choose "I found something".',
            'Describe the item and where you found it, but keep one detail to yourself so you can check the real owner.',
            'When someone sends a claim for your item, you will see a counter next to "Claims" in the top menu.',
        ],
    },
    {
        title: 'Searching reports',
        steps: [
            'Open Reports to see all active reports.',
            'Use the filters: keyword, type (lost or found), category, city and date range, then press Search.',
            'Switch to "My reports" to see only your own reports, including the resolved ones.',
        ],
    },
    {
        title: 'Match percentage',
        steps: [
            'The app compares your report with reports of the opposite type (lost with found).',
            'The score is based on the category, city and location, the date, and how similar the title and description are.',
            'A higher percentage means a better match. Always check the photos and details yourself before sending a claim.',
        ],
    },
    {
        title: 'Claiming a found item',
        steps: [
            'Open a "Found" report that you think is yours and press "This is mine, send a claim".',
            'Write a short message and a private proof, something only the real owner knows. Only the finder can see the proof.',
            'Follow your claim in Claims → Sent. You see whether it is pending, accepted or rejected.',
        ],
    },
    {
        title: 'Handling claims (for finders)',
        steps: [
            'Open Claims → Received to see who claimed your items, with their message and private proof.',
            'Press Accept if the proof matches, or Reject if it does not.',
            'After you hand the item back, press "Mark as returned". The report is closed and other pending claims are rejected.',
        ],
    },
    {
        title: 'Managing your reports',
        steps: [
            'Open your report and use Edit to change the details or the photos.',
            'Use "Mark as resolved" when the item is back, and Reopen if you need to activate it again.',
            'Delete removes the report and its photos permanently.',
        ],
    },
]

export default function HelpPage() {
    return (
        <div className="mx-auto max-w-3xl">
            <h1 className="text-3xl font-bold text-brand-900">How to use BackToYou</h1>
            <p className="mt-2 text-ink/65">
                BackToYou helps people get their belongings back. Post what you lost or found, check the suggested
                matches and use claims to return items safely.
            </p>

            <div className="mt-8 space-y-3">
                {sections.map((section, index) => (
                    <details
                        key={section.title}
                        open={index === 0}
                        className="group rounded-3xl border border-black/5 bg-white p-6 shadow-sm"
                    >
                        <summary className="flex cursor-pointer list-none items-center justify-between text-lg font-semibold text-brand-900">
                            {section.title}
                            <span className="ml-4 text-brand-600 transition group-open:rotate-45">+</span>
                        </summary>
                        <ol className="mt-4 list-decimal space-y-2 pl-5 text-ink/80">
                            {section.steps.map((step) => (
                                <li key={step}>{step}</li>
                            ))}
                        </ol>
                    </details>
                ))}
            </div>

            <div className="mt-10 rounded-3xl bg-sun-100 px-8 py-8 text-center">
                <p className="text-lg font-semibold text-brand-900">Ready to start?</p>
                <Link
                    to="/reports/new"
                    className="mt-4 inline-block rounded-full bg-brand-600 px-7 py-3 font-semibold text-white shadow-sm transition hover:bg-brand-700"
                >
                    Create a report
                </Link>
            </div>
        </div>
    )
}