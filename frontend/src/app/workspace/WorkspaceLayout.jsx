import { Outlet, useLocation, useParams } from 'react-router-dom'
import SharedUserMenu from '../../features/auth/SharedUserMenu.jsx'
import DashboardLayout from '../layouts/DashboardLayout.jsx'
import { roles, workspaceNavigation } from './navigation.js'
import './workspace.css'
import { useAuth } from '../../features/auth/useAuth.js'
import AccessDenied from '../../features/auth/AccessDenied.jsx'

export default function WorkspaceLayout() {
  const { pathname } = useLocation()
  const { role: requestedRole } = useParams()
  const { user } = useAuth()
  const roleSlug = requestedRole ?? user.activeRoles[0].toLowerCase()
  const role = roles[roleSlug]
  if (!role || !user.activeRoles.includes(role.id)) return <DashboardLayout><AccessDenied /></DashboardLayout>
  return <DashboardLayout
    navigation={workspaceNavigation(role.id)}
    sidebarLabel={`${role.label} workspace`}
    breadcrumbs={[{ label: role.label, to: `/workspace/${roleSlug}` }, { label: 'BrewSkill' }]}
    userMenu={<SharedUserMenu />}
    footer={<span>{role.id === 'ADMIN' ? 'Administration access' : pathname.includes('/training/') ? 'Training Programs' : pathname.includes('/practice/') ? 'Practice Evidence' : pathname.endsWith('/competencies/groups') ? 'Competency Models' : 'Business pages currently display foundation sample data.'} · Access is checked by the server.</span>}
  ><Outlet context={{ role: role.id, label: role.label }} /></DashboardLayout>
}
