import { featureModules } from '../../features/moduleRegistry.js'

export const roles = {
  barista: { id: 'BARISTA', label: 'Barista' },
  trainer: { id: 'TRAINER', label: 'Trainer' },
  manager: { id: 'MANAGER', label: 'Manager' },
}

const navigationByRole = {
  BARISTA: [['training', 'training-programs'], ['practice', 'assigned-tasks'], ['analytics', 'analytics-overview'], ['recommendation', 'recommendations'], ['certification', 'certifications'], ['users', 'profile']],
  TRAINER: [['competency', 'competency-groups'], ['training', 'training-programs'], ['assessment', 'pending-assessments'], ['analytics', 'analytics-people'], ['recommendation', 'recommendations'], ['certification', 'certifications'], ['certification', 'certification-eligible']],
  MANAGER: [['users', 'users-list'], ['competency', 'competency-groups'], ['training', 'training-programs'], ['analytics', 'analytics-people'], ['certification', 'certifications'], ['certification', 'certification-eligible']],
}

const icons = { users: 'info', competency: 'layers', training: 'cup', practice: 'box', assessment: 'check', analytics: 'panel', recommendation: 'layers', certification: 'box' }

export function workspaceNavigation(role) {
  const entries = featureModules.flatMap(feature => feature.pages.map(page => ({ feature, page })))
  const pageByKey = new Map(entries.map(item => [item.page.key, item]))
  return [
    { to: `/workspace/${role.toLowerCase()}`, label: 'Dashboard', icon: 'grid', end: true },
    ...(navigationByRole[role] ?? []).map(([moduleId, pageKey]) => {
      const { page } = pageByKey.get(pageKey)
      return { to: `/workspace/${role.toLowerCase()}/${page.path}`, label: page.title, icon: icons[moduleId], end: false }
    }),
  ]
}
