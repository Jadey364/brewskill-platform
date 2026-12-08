import { Link, Outlet, useLocation, useParams } from 'react-router-dom'
import { Icon } from '../../components/ui/index.js'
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
  const navigation = workspaceNavigation(role.id)
  const currentPage = pathname === '/profile' ? 'My Profile' : navigation.slice(1).find(item => pathname === item.to || pathname.startsWith(`${item.to}/`))?.label ?? 'Overview'
  return <DashboardLayout
    navigation={navigation}
    sidebarLabel={`${role.label} workspace`}
    sidebarFooter={<div className="sidebar-footer-content"><Link to="/profile"><Icon name="profile" />My profile</Link><span>The Art of Mastery</span></div>}
    breadcrumbs={[{ label: role.label, to: `/workspace/${roleSlug}` }, { label: currentPage }]}
    userMenu={<SharedUserMenu />}
    footer={<span>BrewSkill · The Art of Mastery · Train. Practice. Assess.</span>}
  ><Outlet context={{ role: role.id, label: role.label }} /></DashboardLayout>
}
