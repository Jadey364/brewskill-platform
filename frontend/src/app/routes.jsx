import { Navigate } from 'react-router-dom'
import NotFound from './NotFound.jsx'
import WorkspaceLayout from './workspace/WorkspaceLayout.jsx'
import DashboardPage from './workspace/DashboardPage.jsx'
import FeatureModulePage from '../features/shared/FeatureModulePage.jsx'
import LoginPage from '../features/auth/LoginPage.jsx'
import { modulePages } from '../features/moduleRegistry.js'

export const routes = [
  { path: '/', element: <Navigate to="/workspace/barista" replace /> },
  { path: '/login', element: <LoginPage /> },
  {
    path: '/workspace/:role',
    element: <WorkspaceLayout />,
    children: [
      { index: true, element: <DashboardPage /> },
      ...modulePages.map(({ page }) => ({ path: page.path, element: <FeatureModulePage pageKey={page.key} /> })),
    ],
  },
  { path: '*', element: <NotFound /> },
]
