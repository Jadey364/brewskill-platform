import AccessDenied from './AccessDenied.jsx'
import { useAuth } from './useAuth.js'

export default function ModuleAccess({ roles, children }) {
  const { user } = useAuth()
  return user.activeRoles.some(role => roles.includes(role)) ? children : <AccessDenied />
}
