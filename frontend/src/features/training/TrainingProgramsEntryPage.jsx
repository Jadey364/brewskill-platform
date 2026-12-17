import { Navigate, useParams } from 'react-router-dom'
import { useAuth } from '../auth/useAuth.js'
import TrainingProgramsPage from './TrainingProgramsPage.jsx'
import TrainingProgramDetailsPage from './TrainingProgramDetailsPage.jsx'

import MyTrainingProgramsPage from './MyTrainingProgramsPage.jsx'
import MyTrainingProgramDetailsPage from './MyTrainingProgramDetailsPage.jsx'
import TrainingDeferredPage from './TrainingDeferredPage.jsx'
import TrainingProgramCreatePage from './TrainingProgramCreatePage.jsx'
import TrainingProgramEditPage from './TrainingProgramEditPage.jsx'

export default function TrainingProgramsEntryPage({ pageKey = 'training-programs' }) {
  const { user } = useAuth(), { recordId } = useParams()
  if (pageKey === 'training-program-edit') return <TrainingProgramEditPage />
  if (pageKey === 'training-program-new') return <TrainingProgramCreatePage />
  if (pageKey === 'training-assigned-programs') return <MyTrainingProgramsPage />
  if (pageKey === 'training-assigned-detail') return <MyTrainingProgramDetailsPage />
  if (!['training-programs', 'training-program-detail', 'training-assignments'].includes(pageKey)) return <TrainingDeferredPage />
  const details = pageKey === 'training-program-detail'
  if (user.activeRoles[0] === 'BARISTA') return <Navigate replace to={`/workspace/barista/training/assigned-programs${details ? `/${encodeURIComponent(recordId)}` : ''}`} />
  if (pageKey === 'training-assignments') return <Navigate replace to={`/workspace/${user.activeRoles[0].toLowerCase()}/training/programs`} />
  return details ? <TrainingProgramDetailsPage /> : <TrainingProgramsPage />
}
