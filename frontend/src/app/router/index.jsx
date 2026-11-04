import { createBrowserRouter } from 'react-router-dom'
import App from '../App.jsx'
import NotFound from '../NotFound.jsx'
import DesignSystemPage from '../preview/DesignSystemPage.jsx'
import DashboardPreview from '../preview/DashboardPreview.jsx'

export const router = createBrowserRouter([
  { path: '/', element: <App /> },
  { path: '/ui', element: <DesignSystemPage /> },
  { path: '/ui/dashboard', element: <DashboardPreview /> },
  { path: '*', element: <NotFound /> },
])
