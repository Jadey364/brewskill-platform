import { Navigate, Outlet } from 'react-router-dom'
import NotFound from './NotFound.jsx'
import WorkspaceLayout from './workspace/WorkspaceLayout.jsx'
import WorkspacePage from '../features/auth/WorkspacePage.jsx'
import AuthProvider from '../features/auth/AuthProvider.jsx'
import ProtectedRoute from '../features/auth/ProtectedRoute.jsx'
import ModuleAccess from '../features/auth/ModuleAccess.jsx'
import { pageRoles } from './workspace/navigation.js'
import FeatureModulePage from '../features/shared/FeatureModulePage.jsx'
import LoginPage from '../features/auth/LoginPage.jsx'
import RegistrationPage from '../features/auth/RegistrationPage.jsx'
import ForgotPasswordPage from '../features/auth/ForgotPasswordPage.jsx'
import OnboardingPage from '../features/auth/OnboardingPage.jsx'
import GoogleCompletePage from '../features/auth/GoogleCompletePage.jsx'
import ProfilePage from '../features/auth/ProfilePage.jsx'
import ManagerRequestsPage from '../features/auth/ManagerRequestsPage.jsx'
import CompetencyModelsPage from '../features/competency/CompetencyModelsPage.jsx'
import AuditLogsPage from '../features/users/AuditLogsPage.jsx'
import UsersPage from '../features/users/UsersPage.jsx'
import UserDetailsPage from '../features/users/UserDetailsPage.jsx'
import CertificationsPage from '../features/certification/CertificationsPage.jsx'
import TrainingProgramsEntryPage from '../features/training/TrainingProgramsEntryPage.jsx'
import PracticePage from '../features/practice/PracticePage.jsx'
import AssessmentPage from '../features/assessment/AssessmentPage.jsx'
import AnalyticsEntryPage from "../features/analytics/AnalyticsEntryPage.jsx";
import RecommendationsEntryPage from "../features/recommendation/RecommendationsEntryPage.jsx";
import { modulePages } from '../features/moduleRegistry.js'

export const routes = [{ element: <AuthProvider><Outlet /></AuthProvider>, children: [
  { path: '/', element: <Navigate to="/login" replace /> },
  { path: '/login', element: <LoginPage /> },
  { path: '/register', element: <RegistrationPage /> },
  { path: '/forgot-password', element: <ForgotPasswordPage /> },
  { path: '/onboarding', element: <OnboardingPage /> },
  { path: '/auth/google/complete', element: <GoogleCompletePage /> },
  { element: <ProtectedRoute />, children: [{ path: '/profile', element: <WorkspaceLayout />, children: [{ index: true, element: <ProfilePage /> }] }, {
    path: '/workspace/:role',
    element: <WorkspaceLayout />,
    children: [
      { index: true, element: <WorkspacePage /> },
      { path: 'profile', element: <Navigate to="/profile" replace /> },
      { path: 'audit-logs', element: <ModuleAccess roles={['ADMIN']}><AuditLogsPage /></ModuleAccess> },
      { path: 'manager-requests', element: <ModuleAccess roles={['ADMIN']}><ManagerRequestsPage /></ModuleAccess> },
      ...modulePages.map(({ feature, page }) => ({ path: page.path, element: <ModuleAccess roles={pageRoles(feature, page)}>{feature.id === 'training' ? <TrainingProgramsEntryPage pageKey={page.key} /> : feature.id === 'users' ? page.kind === 'detail' ? <UserDetailsPage /> : <UsersPage /> : feature.id === 'competency' ? <CompetencyModelsPage /> : feature.id === 'certification' ? <CertificationsPage /> : feature.id === 'practice' ? <PracticePage /> : feature.id === 'assessment' ? <AssessmentPage /> : feature.id === 'analytics' ? <AnalyticsEntryPage pageKey={page.key} /> : feature.id === 'recommendation' ? <RecommendationsEntryPage /> : <FeatureModulePage pageKey={page.key} />}</ModuleAccess> })),
    ],
  }] },
  { path: '*', element: <NotFound /> },
] }]
