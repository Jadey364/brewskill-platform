import { useAuth } from './useAuth.js'
import AdminWorkspacePage from './AdminWorkspacePage.jsx'
import DashboardPage from '../../app/workspace/DashboardPage.jsx'

export default function WorkspacePage() {
  const { user } = useAuth()
  return user.activeRoles.includes('ADMIN') ? <AdminWorkspacePage /> : <DashboardPage />
}
