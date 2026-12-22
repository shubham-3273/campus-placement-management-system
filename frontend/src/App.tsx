import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { ProtectedRoute } from './components/ProtectedRoute';
import { AppLayout } from './components/AppLayout';
import { LoginPage } from './pages/auth/LoginPage';
import { RegisterPage } from './pages/auth/RegisterPage';
import { NotificationsPage } from './pages/NotificationsPage';
import { StudentDashboard } from './pages/student/StudentDashboard';
import { StudentProfilePage } from './pages/student/StudentProfilePage';
import { StudentJobsPage } from './pages/student/StudentJobsPage';
import { StudentApplicationsPage } from './pages/student/StudentApplicationsPage';
import { StudentSchedulePage } from './pages/student/StudentSchedulePage';
import { RecruiterDashboard } from './pages/recruiter/RecruiterDashboard';
import { RecruiterCompanyPage } from './pages/recruiter/RecruiterCompanyPage';
import { RecruiterJobsPage } from './pages/recruiter/RecruiterJobsPage';
import { TpoDashboard } from './pages/tpo/TpoDashboard';
import { TpoAnalyticsPage } from './pages/tpo/TpoAnalyticsPage';
import { TpoCompaniesPage } from './pages/tpo/TpoCompaniesPage';
import { TpoJobsPage } from './pages/tpo/TpoJobsPage';
import {
  TpoAnnouncementsPage, TpoApplicationsPage, TpoEligibilityPage, TpoRecruitmentPage, TpoStudentsPage,
} from './pages/tpo/TpoManagementPages';

const HomeRedirect: React.FC = () => {
  const { user, loading } = useAuth();
  if (loading) return null;
  if (!user) return <Navigate to="/login" replace />;
  const dest = user.role === 'STUDENT' ? '/student' : user.role === 'RECRUITER' ? '/recruiter' : '/tpo';
  return <Navigate to={dest} replace />;
};

export function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/" element={<HomeRedirect />} />

          {/* Shared authenticated shell */}
          <Route element={<ProtectedRoute><AppLayout /></ProtectedRoute>}>
            <Route path="/notifications" element={<NotificationsPage />} />

            {/* Student routes */}
            <Route path="/student" element={<ProtectedRoute roles={['STUDENT']}><StudentDashboard /></ProtectedRoute>} />
            <Route path="/student/profile" element={<ProtectedRoute roles={['STUDENT']}><StudentProfilePage /></ProtectedRoute>} />
            <Route path="/student/jobs" element={<ProtectedRoute roles={['STUDENT']}><StudentJobsPage /></ProtectedRoute>} />
            <Route path="/student/applications" element={<ProtectedRoute roles={['STUDENT']}><StudentApplicationsPage /></ProtectedRoute>} />
            <Route path="/student/schedule" element={<ProtectedRoute roles={['STUDENT']}><StudentSchedulePage /></ProtectedRoute>} />

            {/* Recruiter routes */}
            <Route path="/recruiter" element={<ProtectedRoute roles={['RECRUITER']}><RecruiterDashboard /></ProtectedRoute>} />
            <Route path="/recruiter/company" element={<ProtectedRoute roles={['RECRUITER']}><RecruiterCompanyPage /></ProtectedRoute>} />
            <Route path="/recruiter/jobs" element={<ProtectedRoute roles={['RECRUITER']}><RecruiterJobsPage /></ProtectedRoute>} />

            {/* TPO routes */}
            <Route path="/tpo" element={<ProtectedRoute roles={['TPO']}><TpoDashboard /></ProtectedRoute>} />
            <Route path="/tpo/analytics" element={<ProtectedRoute roles={['TPO']}><TpoAnalyticsPage /></ProtectedRoute>} />
            <Route path="/tpo/students" element={<ProtectedRoute roles={['TPO']}><TpoStudentsPage /></ProtectedRoute>} />
            <Route path="/tpo/companies" element={<ProtectedRoute roles={['TPO']}><TpoCompaniesPage /></ProtectedRoute>} />
            <Route path="/tpo/jobs" element={<ProtectedRoute roles={['TPO']}><TpoJobsPage /></ProtectedRoute>} />
            <Route path="/tpo/eligibility" element={<ProtectedRoute roles={['TPO']}><TpoEligibilityPage /></ProtectedRoute>} />
            <Route path="/tpo/applications" element={<ProtectedRoute roles={['TPO']}><TpoApplicationsPage /></ProtectedRoute>} />
            <Route path="/tpo/recruitment" element={<ProtectedRoute roles={['TPO']}><TpoRecruitmentPage /></ProtectedRoute>} />
            <Route path="/tpo/announcements" element={<ProtectedRoute roles={['TPO']}><TpoAnnouncementsPage /></ProtectedRoute>} />
          </Route>

          <Route path="*" element={<HomeRedirect />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}

export default App;
