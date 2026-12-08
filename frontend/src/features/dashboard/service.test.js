import { expect, it, vi } from 'vitest'
import { createDashboardService } from './service.js'

const overview = { baristaCount: 12, assessedBaristaCount: 11, averageScore: 77.25, skillGapCount: 8, targetScore: 80 }
const programs = { items: [], page: 0, size: 3, totalElements: 7, totalPages: 3, statistics: { total: 7, active: 3, drafts: 1, overdue: 1 } }
const emptyProfile = { baristaId: 2, baristaName: 'BrewSkill member', hasData: false, overallScore: null, targetScore: 80,
  assessedSkillCount: 0, skillGapCount: 0, assessmentCount: 0, lastAssessedAt: null, groups: [], skills: [], gaps: [], history: [] }

it('shows actual manager summaries without requesting the Admin-only user directory', async () => {
  const request = vi.fn(async path => path.startsWith('/training-programs?') ? programs : path === '/analytics/overview' ? overview : [{ id: 1 }, { id: 2 }])
  const result = await createDashboardService(request).load('MANAGER')
  expect(result.metrics.map(metric => metric.value)).toEqual([12, 3, 8, 2])
  expect(result.errors).toEqual([])
  expect(request.mock.calls.some(([path]) => path.startsWith('/users'))).toBe(false)
})

it('uses the Barista self projections and preserves an authentic empty assessment state', async () => {
  const request = vi.fn(async path => path.startsWith('/training/my-programs?') ? { ...programs, totalElements: 2, totalPages: 1 } : emptyProfile)
  const result = await createDashboardService(request).load('BARISTA')
  expect(result.metrics.map(metric => metric.value)).toEqual(['—', 2, 0, 0])
  expect(result.metrics[0].detail).toBe('No completed assessments')
  expect(request.mock.calls.every(([path]) => path.startsWith('/training/my-programs?') || path.startsWith('/analytics/my-profile?'))).toBe(true)
})

it('keeps successful summaries when an independent read fails instead of inventing zero', async () => {
  const request = vi.fn(async path => {
    if (path === '/analytics/overview') throw new Error('Unavailable')
    return path.startsWith('/training-programs?') ? programs : []
  })
  const result = await createDashboardService(request).load('MANAGER')
  expect(result.errors).toEqual(['scores'])
  expect(result.metrics.map(metric => metric.value)).toEqual(['—', 3, '—', 0])
  expect(result.metrics[0].detail).toBe('Summary unavailable')
})

it('uses scoped Trainer reads and rejects malformed queue summaries', async () => {
  const request = vi.fn(async path => path.startsWith('/training-programs?') ? programs : path === '/analytics/overview' ? overview : { message: 'Invalid queue' })
  const result = await createDashboardService(request).load('TRAINER')
  expect(result.metrics.map(metric => metric.value)).toEqual([12, '77.3%', 8, '—'])
  expect(result.errors).toEqual(['pending'])
  expect(request.mock.calls.some(([path]) => path === '/certificates' || path.startsWith('/users'))).toBe(false)
})
