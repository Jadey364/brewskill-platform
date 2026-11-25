import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from './useAuth.js'

export default function ProtectedRoute() {
  const { user, onboarding } = useAuth()
  return user ? <Outlet /> : <Navigate to={onboarding ? '/onboarding' : '/login'} replace />
}
