import { ApiError } from '../../shared/api/httpClient.js'
import { createCompetencyService } from '../competency/service.js'

export function safeId(value) {
  if (!Number.isSafeInteger(value) || value <= 0) throw new ApiError('The server returned an unsafe record identifier.', { code: 'INVALID_RESPONSE' })
  return value
}
function invalidResponse() { return new ApiError('The server returned an invalid program response.', { code: 'INVALID_RESPONSE' }) }
function option(value) {
  if (!value || typeof value.fullName !== 'string' || value.email != null && typeof value.email !== 'string') throw invalidResponse()
  safeId(value.id); return { id: value.id, fullName: value.fullName, email: value.email ?? null }
}
function page(value, project = option) {
  if (!value || !Array.isArray(value.items)) throw invalidResponse()
  for (const key of ['page', 'size', 'totalElements', 'totalPages']) {
    if (!Number.isSafeInteger(value[key]) || value[key] < 0) throw new ApiError('The server returned invalid pagination.', { code: 'INVALID_RESPONSE' })
  }
  if (value.size < 1 || value.size > 100 || value.page * value.size > 2147483647 || value.totalPages !== Math.ceil(value.totalElements / value.size) || value.items.length > value.size) throw invalidResponse()
  return { ...value, items: value.items.map(project) }
}

export function programId(value) {
  if (typeof value === 'string' && !/^[0-9]+$/.test(value)) throw invalidResponse()
  return safeId(typeof value === 'string' ? Number(value) : value)
}
function text(value) { if (typeof value !== 'string') throw invalidResponse(); return value }
function count(value) { if (!Number.isSafeInteger(value) || value < 0) throw invalidResponse(); return value }
function flag(value) { if (typeof value !== 'boolean') throw invalidResponse(); return value }
function date(value) { if (!/^[0-9]{4}-[0-9]{2}-[0-9]{2}$/.test(text(value))) throw invalidResponse(); return value }
function instant(value) { if (!Number.isFinite(Date.parse(text(value)))) throw invalidResponse(); return value }
function person(value) { if (!value) throw invalidResponse(); return { id: safeId(value.id), fullName: text(value.fullName) } }
function core(value) {
  if (!value || value.status !== 'ACTIVE') throw invalidResponse()
  return { id: safeId(value.id), name: text(value.name), description: text(value.description), targetDate: date(value.targetDate), status: value.status, competencyCount: count(value.competencyCount), assignedTrainer: person(value.assignedTrainer) }
}
function summary(value) { return { ...core(value), version: count(value.version), assignedBaristaCount: count(value.assignedBaristaCount), canEdit: flag(value.canEdit) } }
function requiredSkill(value) { if (!value) throw invalidResponse(); return { skillId: safeId(value.skillId), groupId: safeId(value.groupId), groupName: text(value.groupName), name: text(value.name) } }
function mySummary(value) {
  if (!value?.assignment || ['baristas', 'createdBy', 'canEdit', 'canReassignTrainer', 'version', 'referenced', 'assignedBaristaCount'].some(key => key in value)) throw invalidResponse()
  return { ...core(value), assignment: { enrollmentId: safeId(value.assignment.enrollmentId), assignedAt: instant(value.assignment.assignedAt) } }
}
function detail(value) {
  const base = summary(value)
  if (base.competencyCount < 1 || base.assignedBaristaCount < 1 || !Array.isArray(value.skills) || !Array.isArray(value.baristas) || value.skills.length !== base.competencyCount || value.baristas.length !== base.assignedBaristaCount) throw invalidResponse()
  return { ...base, createdBy: person(value.createdBy), createdAt: instant(value.createdAt), updatedAt: instant(value.updatedAt), canReassignTrainer: flag(value.canReassignTrainer),
    skills: value.skills.map(link => ({ ...requiredSkill(link), linkId: safeId(link.linkId), referenced: flag(link.referenced) })),
    baristas: value.baristas.map(row => ({ ...option({ id: row.userId, fullName: row.fullName, email: row.email }), userId: safeId(row.userId), enrollmentId: safeId(row.enrollmentId), assignedAt: instant(row.assignedAt), available: flag(row.available), referenced: flag(row.referenced) })) }
}
function myDetail(value) {
  const base = mySummary(value)
  if (!Array.isArray(value.skills) || value.skills.length !== base.competencyCount || value.skills.some(skill => 'referenced' in skill)) throw invalidResponse()
  return { ...base, skills: value.skills.map(requiredSkill) }
}
function notice(value) {
  if (!value) throw invalidResponse()
  return { id: safeId(value.id), programId: safeId(value.programId), programName: text(value.programName), targetDate: date(value.targetDate), enrollmentActivationVersion: count(value.enrollmentActivationVersion), assignedAt: instant(value.assignedAt), assignmentActive: flag(value.assignmentActive) }
}
export function createTrainingService(request) {
  const competency = createCompetencyService(request)
  return {
    list: async query => page(await request(`/training-programs?${new URLSearchParams(query)}`, { cache: 'no-store' }), summary),
    details: async id => detail(await request(`/training-programs/${programId(id)}`, { cache: 'no-store' })),
    myPrograms: async query => page(await request(`/training/my-programs?${new URLSearchParams(query)}`, { cache: 'no-store' }), mySummary),
    myDetails: async id => myDetail(await request(`/training/my-programs/${programId(id)}`, { cache: 'no-store' })),
    notices: async query => page(await request(`/training/assignment-notices?${new URLSearchParams(query)}`, { cache: 'no-store' }), notice),
    dictionary: async () => {
      const groups = await competency.listGroups()
      if (!Array.isArray(groups)) throw invalidResponse()
      return Promise.all(groups.map(async group => {
        safeId(group.id)
        const skills = await competency.listSkills(group.id)
        if (!Array.isArray(skills)) throw invalidResponse()
        skills.forEach(skill => { safeId(skill.id); safeId(skill.groupId) })
        return { ...group, skills }
      }))
    },
    options: async (role, query) => {
      if (!['baristas', 'trainers'].includes(role)) throw new TypeError('Use an approved assignment selector.')
      return page(await request(`/training-programs/assignment-options/${role}?${new URLSearchParams(query)}`, { cache: 'no-store' }))
    },
    update: async (id, input) => {
      input.skillIds.forEach(safeId); input.baristaIds.forEach(safeId)
      if (input.assignedTrainerId != null) safeId(input.assignedTrainerId)
      count(input.version)
      return detail(await request(`/training-programs/${programId(id)}`, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(input) }))
    },
    create: async input => {
      input.skillIds.forEach(safeId); input.baristaIds.forEach(safeId)
      if (input.assignedTrainerId != null) safeId(input.assignedTrainerId)
      return detail(await request('/training-programs', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(input) }))
    },
  }
}
