import {Route, Routes} from 'react-router'
import Layout from './components/Layout'
import ProtectedRoute from './components/ProtectedRoute'
import HomePage from './pages/HomePage'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import ReportsPage from './pages/ReportsPage'
import NotFoundPage from './pages/NotFoundPage'
import CreateReportPage from './pages/CreateReportPage'
import ReportDetailPage from './pages/ReportDetailPage'
import EditReportPage from './pages/EditReportPage'
import ClaimsPage from './pages/ClaimsPage'
import HelpPage from './pages/HelpPage'

export default function App() {
    return (
        <Routes>
            <Route element={<Layout/>}>
                <Route path="/" element={<HomePage/>}/>
                <Route path="/login" element={<LoginPage/>}/>
                <Route path="/register" element={<RegisterPage/>}/>
                <Route path="/help" element={<HelpPage/>}/>

                <Route element={<ProtectedRoute/>}>
                    <Route path="/reports" element={<ReportsPage/>}/>
                    <Route path="/reports/new" element={<CreateReportPage/>}/>
                </Route>

                <Route path="*" element={<NotFoundPage/>}/>
                <Route path="/reports/new" element={<CreateReportPage/>}/>
                <Route path="/reports/:id" element={<ReportDetailPage/>}/>
                <Route path="/reports/:id/edit" element={<EditReportPage/>}/>
                <Route path="/claims" element={<ClaimsPage/>}/>
            </Route>
        </Routes>
    )
}