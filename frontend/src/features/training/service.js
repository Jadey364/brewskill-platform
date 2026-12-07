import { ApiError } from '../../shared/api/httpClient.js'
import { createCompetencyService } from '../competency/service.js'

export function safeId(value) {
  if (!Number.isSafeInteger(value) || value <= 0) throw new ApiError('The server returned an unsafe record identifier.', { code: 'INVALID_RESPONSE' })
  return value
}
function invalidResponse() { return new ApiError('The server returned an invalid program response.', { code: 'INVALID_RESPONSE' }) }
function option(value) {
  if (!value || typeof value.fullName !== 'string' || value.email != null && typeof value.email !== 'string') throw invalidResponse()
  safeId(value.id); return { id: value.id, fullName: value.fullName, ...identification(value), email: value.email ?? null, ...(value.activeProgramCount == null ? {} : { activeProgramCount: count(value.activeProgramCount) }) }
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
function identification(value) { return value.username == null ? {} : { username: text(value.username) } }
function person(value) { if (!value) throw invalidResponse(); return { id: safeId(value.id), fullName: text(value.fullName), ...identification(value) } }
function percentage(value) {
  if (value == null) return null
  if (typeof value !== 'number' || !Number.isFinite(value) || value < 0 || value > 100) throw invalidResponse()
  return value
}
function core(value) {
  if (!value || !['DRAFT','ACTIVE','COMPLETED','CANCELLED','ARCHIVED'].includes(value.status)) throw invalidResponse()
  return { id: safeId(value.id), name: text(value.name), description: text(value.description), targetDate: value.status === 'DRAFT' && value.targetDate == null ? null : date(value.targetDate), startDate: value.startDate == null ? null : date(value.startDate), actualCompletionDate: value.actualCompletionDate == null ? null : date(value.actualCompletionDate), deadline: deadline(value.deadline), status: value.status, competencyCount: count(value.competencyCount), assignedTrainer: person(value.assignedTrainer) }
}
function deadline(value) {
  if (value == null) return null
  if (!['OVERDUE','DUE_SOON','ON_SCHEDULE','UNSCHEDULED'].includes(value.status) || value.remainingDays !== null && !Number.isSafeInteger(value.remainingDays)) throw invalidResponse()
  return { status: value.status, remainingDays: value.remainingDays }
}
function summary(value) { return { ...core(value), version: count(value.version), assignedBaristaCount: count(value.assignedBaristaCount), canEdit: flag(value.canEdit) } }
function requiredSkill(value) { if (!value) throw invalidResponse(); return { skillId: safeId(value.skillId), groupId: safeId(value.groupId), groupName: text(value.groupName), name: text(value.name), available: flag(value.available ?? true) } }
function mySummary(value) {
  if (!value?.assignment || ['baristas', 'createdBy', 'canEdit', 'canReassignTrainer', 'version', 'referenced', 'assignedBaristaCount'].some(key => key in value)) throw invalidResponse()
  return { ...core(value), progressPercentage: percentage(value.progressPercentage), assessedSkills: count(value.assessedSkills ?? 0), progressAvailable: flag(value.progressAvailable ?? false), materialCount: count(value.materialCount ?? 0), canSubmitEvidence: flag(value.canSubmitEvidence ?? false), assignment: { enrollmentId: safeId(value.assignment.enrollmentId), assignedAt: instant(value.assignment.assignedAt) } }
}
function detail(value) {
  const base = summary(value)
  if (base.status !== 'DRAFT' && (base.competencyCount < 1 || base.assignedBaristaCount < 1) || !Array.isArray(value.skills) || !Array.isArray(value.baristas) || value.skills.length !== base.competencyCount || value.baristas.length !== base.assignedBaristaCount) throw invalidResponse()
  return { ...base, createdBy: person(value.createdBy), createdAt: instant(value.createdAt), updatedAt: instant(value.updatedAt), canReassignTrainer: flag(value.canReassignTrainer),
    skills: value.skills.map(link => ({ ...requiredSkill(link), linkId: safeId(link.linkId), referenced: flag(link.referenced) })),
    baristas: value.baristas.map(row => ({ ...option({ id: row.userId, fullName: row.fullName, email: row.email, username: row.username }), userId: safeId(row.userId), enrollmentId: safeId(row.enrollmentId), assignedAt: instant(row.assignedAt), available: flag(row.available), referenced: flag(row.referenced) })) }
}
function myDetail(value) {
  const base = mySummary(value)
  if (!Array.isArray(value.skills) || value.skills.length !== base.competencyCount || value.skills.some(skill => 'referenced' in skill)) throw invalidResponse()
  return { ...base, canSubmitEvidence: flag(value.canSubmitEvidence ?? false), skills: value.skills.map(requiredSkill) }
}
function notice(value) {
  if (!value || !['ASSIGNED','PUBLISHED','DEADLINE_UPDATED','COMPLETED','CANCELLED','TRAINER_REASSIGNED'].includes(value.eventType ?? 'ASSIGNED')) throw invalidResponse()
  return { id: safeId(value.id), programId: safeId(value.programId), programName: text(value.programName), targetDate: date(value.targetDate), enrollmentActivationVersion: count(value.enrollmentActivationVersion), assignedAt: instant(value.assignedAt), assignmentActive: flag(value.assignmentActive), eventType: text(value.eventType ?? 'ASSIGNED') }
}
function listPage(value, project) {
  const result = page(value, project)
  if (value.statistics != null) result.statistics = Object.fromEntries(['total','active','drafts','overdue'].map(key => [key, count(value.statistics[key])]))
  return result
}
function material(value) {
  if (!value || !['THEORY_NOTE','REFERENCE_LINK','PDF_DOCUMENT'].includes(value.category)) throw invalidResponse()
  return { id: safeId(value.id), title: text(value.title), category: value.category, content: text(value.content), referenceUrl: value.referenceUrl == null ? null : text(value.referenceUrl), programSkillId: value.programSkillId == null ? null : safeId(value.programSkillId), documentName: value.documentName == null ? null : text(value.documentName), documentAvailable: flag(value.documentAvailable), updatedAt: instant(value.updatedAt), programVersion: value.programVersion == null ? null : count(value.programVersion) }
}
function progress(value) {
  if (!value || !Array.isArray(value.baristas)) throw invalidResponse()
  return { programId: safeId(value.programId), totalBaristas: count(value.totalBaristas), completedBaristas: count(value.completedBaristas), inProgressBaristas: count(value.inProgressBaristas), notStartedBaristas: count(value.notStartedBaristas), overallPercentage: percentage(value.overallPercentage), available: flag(value.available), baristas: value.baristas.map(row => ({ userId: safeId(row.userId), fullName: text(row.fullName), ...identification(row), assessedSkills: count(row.assessedSkills), pendingSkills: count(row.pendingSkills), remainingSkills: count(row.remainingSkills), percentage: percentage(row.percentage), skills: row.skills.map(skill => ({ skillId: safeId(skill.skillId), programSkillId: safeId(skill.programSkillId), name: text(skill.name), status: text(skill.status), assessed: flag(skill.assessed) })) })) }
}
export function createTrainingService(request) {
  const competency = createCompetencyService(request)
  const json = (method, input) => ({ method, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(input) })
  const endpoint = id => `/training-programs/${programId(id)}`
  return {
    list: async query => listPage(await request(`/training-programs?${new URLSearchParams(query)}`, { cache: 'no-store' }), summary),
    transition: async (id, input) => detail(await request(`${endpoint(id)}/lifecycle`, json('POST', input))),
    extendDeadline: async (id, input) => detail(await request(`${endpoint(id)}/deadline`, json('POST', input))),
    duplicate: async (id, input) => detail(await request(`${endpoint(id)}/duplicate`, json('POST', input))),
    materials: async id => {
      const rows = await request(`${endpoint(id)}/materials`, { cache: 'no-store' })
      if (!Array.isArray(rows)) throw invalidResponse()
      return rows.map(material)
    },
    saveMaterial: async (id, materialId, input) => material(await request(`${endpoint(id)}/materials${materialId ? `/${programId(materialId)}` : ''}`, json(materialId ? 'PUT' : 'POST', input))),
    removeMaterial: (id, materialId, version) => request(`${endpoint(id)}/materials/${programId(materialId)}?version=${count(version)}`, { method: 'DELETE' }),
    uploadDocument: async (id, materialId, version, file) => material(await request(`${endpoint(id)}/materials/${programId(materialId)}/document?${new URLSearchParams({ version: count(version), filename: file.name })}`, { method: 'PUT', headers: { 'Content-Type': 'application/pdf' }, body: file })),
    downloadDocument: (id, materialId) => request(`${endpoint(id)}/materials/${programId(materialId)}/document`, { responseType: 'blob', cache: 'no-store' }),
    progress: async id => progress(await request(`${endpoint(id)}/progress`, { cache: 'no-store' })),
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
