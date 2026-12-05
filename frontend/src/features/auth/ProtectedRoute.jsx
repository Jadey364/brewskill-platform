import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from './useAuth.js'
import { LoadingSpinner } from '../../components/ui/index.js'

import { trainingReturnPath } from '../training/trainingNavigation.js'

export default function ProtectedRoute() {
  const { user, onboarding, restoring } = useAuth()
  const location = useLocation()
  const returnTo = trainingReturnPath(location.pathname)
  if (restoring) return <LoadingSpinner label="Restoring your session" />
  return user ? <Outlet /> : <Navigate state={returnTo ? { trainingReturnTo: returnTo } : undefined} to={onboarding ? '/onboarding' : '/login'} replace />
}
