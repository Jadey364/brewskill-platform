import { featureModules } from '../../features/moduleRegistry.js'

export const roles = {
  barista: { id: 'BARISTA', label: 'Barista' },
  trainer: { id: 'TRAINER', label: 'Trainer' },
  manager: { id: 'MANAGER', label: 'Manager' },
  admin: { id: 'ADMIN', label: 'Administrator' },
}

// Preview-page visibility only; business APIs remain denied until their UCs exist.
export function pageRoles(feature, page) {
  if (feature.id === 'users') return ['MANAGER']
  if (feature.id === 'practice') return ['BARISTA']
  if (feature.id === 'assessment') return ['TRAINER']
  if (feature.id === 'competency') return ['TRAINER', 'MANAGER']
  if (feature.id === 'analytics') return page.key === 'analytics-overview' ? ['BARISTA'] : ['TRAINER', 'MANAGER']
  if (feature.id === 'certification') return ['certifications', 'certification-detail'].includes(page.key) ? ['BARISTA', 'TRAINER', 'MANAGER'] : ['TRAINER', 'MANAGER']
  if (feature.id === 'training') return ['training-program-new', 'training-program-edit', 'training-assignments'].includes(page.key) ? ['TRAINER', 'MANAGER'] : ['BARISTA', 'TRAINER', 'MANAGER']
  if (feature.id === 'recommendation') return ['BARISTA', 'TRAINER']
  return []
}

const navigationByRole = {
  BARISTA: [['training', 'training-programs'], ['practice', 'assigned-tasks'], ['analytics', 'analytics-overview'], ['recommendation', 'recommendations'], ['certification', 'certifications']],
  TRAINER: [['competency', 'competency-groups'], ['training', 'training-programs'], ['assessment', 'pending-assessments'], ['analytics', 'analytics-people'], ['recommendation', 'recommendations'], ['certification', 'certifications'], ['certification', 'certification-eligible']],
  MANAGER: [['users', 'users-list'], ['competency', 'competency-groups'], ['training', 'training-programs'], ['analytics', 'analytics-people'], ['certification', 'certifications'], ['certification', 'certification-eligible']],
}

const icons = { users: 'info', competency: 'layers', training: 'cup', practice: 'box', assessment: 'check', analytics: 'panel', recommendation: 'layers', certification: 'box' }

export function workspaceNavigation(role) {
  const entries = featureModules.flatMap(feature => feature.pages.map(page => ({ feature, page })))
  const pageByKey = new Map(entries.map(item => [item.page.key, item]))
  return [
    { to: `/workspace/${role.toLowerCase()}`, label: 'Dashboard', icon: 'grid', end: true },
    ...(role === 'ADMIN' ? [{ to: '/workspace/admin/manager-requests', label: 'Manager Role Requests', icon: 'check', end: false }] : []),
    ...(navigationByRole[role] ?? []).map(([moduleId, pageKey]) => {
      const { page } = pageByKey.get(pageKey)
      return { to: `/workspace/${role.toLowerCase()}/${page.path}`, label: page.title, icon: icons[moduleId], end: false }
    }),
  ]
}
