import { expect, it, vi } from 'vitest'
import { createTrainingService } from './service.js'

it('treats malformed success data as an ambiguous invalid response without retry', async () => {
  const request = vi.fn(async () => ({ id: 1 }))
  await expect(createTrainingService(request).create({ assignedTrainerId: 1, skillIds: [2], baristaIds: [3] })).rejects.toMatchObject({ code: 'INVALID_RESPONSE' })
  expect(request).toHaveBeenCalledTimes(1)
})

it('uses only approved selectors and rejects unsafe server identifiers', async () => {
  const request = vi.fn(async () => ({ items: [{ id: Number.MAX_SAFE_INTEGER + 1, fullName: 'Unsafe', email: null }], page: 0, size: 50, totalElements: 1, totalPages: 1 }))
  const service = createTrainingService(request)
  await expect(service.options('baristas', { page: 0, size: 50, search: 'Name %' })).rejects.toMatchObject({ code: 'INVALID_RESPONSE' })
  expect(request.mock.calls[0][0]).toBe('/training-programs/assignment-options/baristas?page=0&size=50&search=Name+%25')
  await expect(service.options('users', {})).rejects.toThrow('approved assignment selector')
})
it('never sends a create request with unsafe numeric references', async () => {
  const request = vi.fn()
  await expect(createTrainingService(request).create({ assignedTrainerId: 1, skillIds: [Number.MAX_SAFE_INTEGER + 1], baristaIds: [2] })).rejects.toMatchObject({ code: 'INVALID_RESPONSE' })
  expect(request).not.toHaveBeenCalled()
})
it('reuses actual dictionary reads and rejects unsafe competency IDs', async () => {
  const request = vi.fn(async path => path === '/competency/groups' ? [{ id: 1, name: 'Espresso' }] : [{ id: Number.MAX_SAFE_INTEGER + 1, groupId: 1 }])
  await expect(createTrainingService(request).dictionary()).rejects.toMatchObject({ code: 'INVALID_RESPONSE' })
  expect(request.mock.calls.map(([path]) => path)).toEqual(['/competency/groups', '/competency/groups/1/skills'])
})


const readCore = { id: 10, name: 'Espresso', description: '', targetDate: '2026-12-20', status: 'ACTIVE', competencyCount: 1, assignedTrainer: { id: 5, fullName: 'Trainer A' } }
const assigned = { ...readCore, assignment: { enrollmentId: 21, assignedAt: '2026-12-03T00:00:00Z' } }
const pageOf = items => ({ items, page: 0, size: 50, totalElements: items.length, totalPages: items.length ? 1 : 0 })

it('preserves username through selector, management detail and progress projections', async () => {
  const request = vi.fn(), service = createTrainingService(request)
  request.mockResolvedValueOnce(pageOf([{ id: 21, fullName: 'Same Name', username: 'barista.one', email: null }]))
  expect((await service.options('baristas', {})).items[0].username).toBe('barista.one')
  const time = '2026-12-07T00:00:00Z'
  request.mockResolvedValueOnce({ ...readCore, version: 0, assignedBaristaCount: 1, createdAt: time, updatedAt: time, canEdit: true, canReassignTrainer: true, createdBy: { id: 3, fullName: 'Same Name', username: 'manager.one' }, assignedTrainer: { id: 5, fullName: 'Same Name', username: 'trainer.one' }, skills: [{ linkId: 1, skillId: 2, groupId: 3, groupName: 'Group', name: 'Dosing', referenced: false }], baristas: [{ enrollmentId: 4, userId: 21, fullName: 'Same Name', username: 'barista.one', email: null, assignedAt: time, available: true, referenced: false }] })
  const detail = await service.details(10)
  expect(detail.createdBy.username).toBe('manager.one')
  expect(detail.assignedTrainer.username).toBe('trainer.one')
  expect(detail.baristas[0].username).toBe('barista.one')
  request.mockResolvedValueOnce({ programId: 10, totalBaristas: 1, completedBaristas: 0, inProgressBaristas: 0, notStartedBaristas: 1, overallPercentage: 0, available: true, baristas: [{ userId: 21, fullName: 'Same Name', username: 'barista.one', assessedSkills: 0, pendingSkills: 0, remainingSkills: 1, percentage: 0, skills: [] }] })
  expect((await service.progress(10)).baristas[0].username).toBe('barista.one')
})
it('rejects a malformed added username without weakening existing ID validation', async () => {
  const request = vi.fn(async () => pageOf([{ id: 21, fullName: 'Same Name', username: { secret: 'invalid' }, email: null }]))
  await expect(createTrainingService(request).options('baristas', {})).rejects.toMatchObject({ code: 'INVALID_RESPONSE' })
})
it('applies the complete ProgramView contract to successful create responses without retry', async () => {
  const valid = { ...readCore, version: 0, assignedBaristaCount: 1, canEdit: true, canReassignTrainer: false,
    createdBy: { id: 5, fullName: 'Trainer A' }, createdAt: '2026-12-03T00:00:00Z', updatedAt: '2026-12-03T00:00:00Z',
    skills: [{ linkId: 1, skillId: 2, groupId: 3, groupName: 'Group', name: 'Dosing', referenced: false }],
    baristas: [{ enrollmentId: 4, userId: 6, fullName: 'Barista', email: null, assignedAt: '2026-12-03T00:00:00Z', available: true, referenced: false }] }
  const input = { assignedTrainerId: 5, skillIds: [2], baristaIds: [6] }
  const request = vi.fn(async () => valid), service = createTrainingService(request)
  expect((await service.create(input)).id).toBe(10)
  expect((await service.details(10)).id).toBe(10)
  for (const malformed of [{ ...valid, status: 'UNKNOWN' }, { ...valid, createdAt: null }, { ...valid, canEdit: 'true' }, { ...valid, skills: [], competencyCount: 0 }, { ...valid, baristas: [], assignedBaristaCount: 0 }]) {
    request.mockResolvedValueOnce(malformed)
    const before = request.mock.calls.length
    await expect(service.create(input)).rejects.toMatchObject({ code: 'INVALID_RESPONSE' })
    expect(request).toHaveBeenCalledTimes(before + 1)
  }
})
it('issues scoped management list reads with encoded search and no caller identity', async () => {
  const request = vi.fn(async () => pageOf([{ ...readCore, version: 0, assignedBaristaCount: 1, canEdit: true }]))
  const result = await createTrainingService(request).list({ page: 0, size: 50, search: '100%_!' })
  expect(result.items[0].id).toBe(10); expect(request).toHaveBeenCalledWith('/training-programs?page=0&size=50&search=100%25_%21', { cache: 'no-store' })
})
it('uses separate self-only contracts and rejects management data in Barista reads', async () => {
  const request = vi.fn(async () => pageOf([assigned])), service = createTrainingService(request)
  expect((await service.myPrograms({ page: 0, size: 50 })).items[0].assignment.enrollmentId).toBe(21)
  expect(request.mock.calls[0][0]).toBe('/training/my-programs?page=0&size=50')
  request.mockResolvedValueOnce(pageOf([{ ...assigned, baristas: [{ fullName: 'Private peer' }] }]))
  await expect(service.myPrograms({})).rejects.toMatchObject({ code: 'INVALID_RESPONSE' })
})
it('rejects unsafe resource paths before sending reads', async () => {
  const request = vi.fn(), service = createTrainingService(request)
  for (const id of [Number.MAX_SAFE_INTEGER + 1, '9007199254740993', '../users', '1e2', '0', null]) {
    await expect(service.details(id)).rejects.toMatchObject({ code: 'INVALID_RESPONSE' })
    await expect(service.myDetails(id)).rejects.toMatchObject({ code: 'INVALID_RESPONSE' })
  }
  expect(request).not.toHaveBeenCalled()
})
it('rejects unsafe own enrollment or nested competency identifiers', async () => {
  const request = vi.fn(async () => ({ ...assigned, skills: [{ skillId: Number.MAX_SAFE_INTEGER + 1, groupId: 3, groupName: 'Group', name: 'Dosing' }] }))
  await expect(createTrainingService(request).myDetails(10)).rejects.toMatchObject({ code: 'INVALID_RESPONSE' })
  request.mockResolvedValueOnce(pageOf([{ ...assigned, assignment: { ...assigned.assignment, enrollmentId: Number.MAX_SAFE_INTEGER + 1 } }]))
  await expect(createTrainingService(request).myPrograms({})).rejects.toMatchObject({ code: 'INVALID_RESPONSE' })
})
it('validates counted read pages and never retries malformed responses', async () => {
  const request = vi.fn(async () => ({ items: [], page: 0, size: 0, totalElements: 0, totalPages: 0 })), service = createTrainingService(request)
  await expect(service.list({})).rejects.toMatchObject({ code: 'INVALID_RESPONSE' }); expect(request).toHaveBeenCalledTimes(1)
  request.mockResolvedValueOnce({ items: [], page: 0, size: 50, totalElements: 100, totalPages: 1 })
  await expect(service.list({})).rejects.toMatchObject({ code: 'INVALID_RESPONSE' })
})
it('keeps immutable notice time and current activation status from recipient API', async () => {
  const n = { id: 1, programId: 10, programName: 'Espresso', targetDate: '2026-12-20', enrollmentActivationVersion: 0, assignedAt: '2026-12-01T00:00:00Z', assignmentActive: false }
  const request = vi.fn(async () => pageOf([n]))
  expect((await createTrainingService(request).notices({ page: 0, size: 50 })).items[0]).toEqual({ ...n, eventType: 'ASSIGNED' })
  expect(request.mock.calls[0][0]).toBe('/training/assignment-notices?page=0&size=50')
  request.mockResolvedValueOnce(pageOf([{ ...n, assignmentActive: 'true' }]))
  await expect(createTrainingService(request).notices({})).rejects.toMatchObject({ code: 'INVALID_RESPONSE' })
})
