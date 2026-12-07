import { featureModules } from '../../features/moduleRegistry.js'

export const roles = {
  barista: { id: 'BARISTA', label: 'Barista' },
  trainer: { id: 'TRAINER', label: 'Trainer' },
  manager: { id: 'MANAGER', label: 'Manager' },
  admin: { id: 'ADMIN', label: 'Administrator' },
}

// Workspace visibility complements server-side authorization for implemented APIs.
export function pageRoles(feature, page) {
  if (feature.id === 'users') return ['ADMIN']
  if (feature.id === 'practice') return ['BARISTA']
  if (feature.id === 'assessment') return ['TRAINER']
  if (feature.id === 'competency') return ['TRAINER', 'MANAGER']
  if (feature.id === 'analytics') return page.key === 'analytics-overview' ? ['BARISTA'] : ['TRAINER', 'MANAGER']
  if (feature.id === 'certification') return ['TRAINER', 'MANAGER']
  if (feature.id === 'training' && ['training-assigned-programs', 'training-assigned-detail'].includes(page.key)) return ['BARISTA']
  if (feature.id === 'training') return ['training-program-new', 'training-program-edit', 'training-assignments'].includes(page.key) ? ['TRAINER', 'MANAGER'] : ['BARISTA', 'TRAINER', 'MANAGER']
  if (feature.id === 'recommendation') return ['BARISTA', 'TRAINER']
  return []
}

const navigationByRole = {
  BARISTA: [['training', 'training-assigned-programs'], ['practice', 'assigned-tasks'], ['analytics', 'analytics-overview'], ['recommendation', 'recommendations']],
  TRAINER: [['competency', 'competency-groups'], ['training', 'training-programs'], ['assessment', 'pending-assessments'], ['analytics', 'analytics-people'], ['recommendation', 'recommendations'], ['certification', 'certifications']],
  MANAGER: [['competency', 'competency-groups'], ['training', 'training-programs'], ['analytics', 'analytics-people'], ['certification', 'certifications']],
  ADMIN: [['users', 'users-list']],
}

const icons = { users: 'info', competency: 'layers', training: 'cup', practice: 'box', assessment: 'check', analytics: 'panel', recommendation: 'layers', certification: 'award' }

export function workspaceNavigation(role) {
  const entries = featureModules.flatMap(feature => feature.pages.map(page => ({ feature, page })))
  const pageByKey = new Map(entries.map(item => [item.page.key, item]))
  return [
    { to: `/workspace/${role.toLowerCase()}`, label: 'Dashboard', icon: 'grid', end: true },
    ...(role === 'ADMIN' ? [{ to: '/workspace/admin/manager-requests', label: 'Manager Role Requests', icon: 'check', end: false }, { to: '/workspace/admin/audit-logs', label: 'Audit Logs', icon: 'info', end: false }] : []),
    ...(navigationByRole[role] ?? []).map(([moduleId, pageKey]) => {
      const entry = pageByKey.get(pageKey)
      if (!entry) {
        console.warn(`Navigation entry not found for pageKey: ${pageKey}`)
        return null
      }
      const { page } = entry
      return { to: `/workspace/${role.toLowerCase()}/${page.path}`, label: page.title, icon: icons[moduleId], end: false }
    }).filter(Boolean),
  ]
}