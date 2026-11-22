import { Navigate, Outlet, useNavigate, useParams } from 'react-router-dom'
import { Button, Select } from '../../components/ui/index.js'
import DashboardLayout from '../layouts/DashboardLayout.jsx'
import { roles, workspaceNavigation } from './navigation.js'
import './workspace.css'

export default function WorkspaceLayout() {
  const { role: roleSlug } = useParams()
  const navigate = useNavigate()
  const role = roles[roleSlug]
  if (!role) return <Navigate to="/workspace/barista" replace />
  return <DashboardLayout
    navigation={workspaceNavigation(role.id)}
    sidebarLabel={`${role.label} workspace`}
    breadcrumbs={[{ label: role.label, to: `/workspace/${roleSlug}` }, { label: 'BrewSkill' }]}
    userMenu={<div className="workspace-user-menu"><span className="workspace-role-label">Viewing as</span><Select aria-label="View as role" value={roleSlug} onChange={event => navigate(`/workspace/${event.target.value}`)}>{Object.entries(roles).map(([slug, item]) => <option key={slug} value={slug}>{item.label}</option>)}</Select><Button to="/login" variant="secondary">Sign in</Button></div>}
    footer={<span>Role selection is for display only; access control is not implemented.</span>}
  ><Outlet context={{ role: role.id, label: role.label }} /></DashboardLayout>
}
