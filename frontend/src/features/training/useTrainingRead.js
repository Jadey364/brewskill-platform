import { useMemo } from 'react'
import { useAuth } from '../auth/useAuth.js'
import { createTrainingService } from './service.js'

export { useServiceRead as useTrainingRead } from '../../shared/hooks/useServiceRead.js'

export function useTrainingService() {
  const { request } = useAuth()
  return useMemo(() => createTrainingService(request), [request])
}
