import { act, fireEvent, render, screen, waitFor, within } from '@testing-library/react'
import { beforeEach, expect, it, vi } from 'vitest'
import { createMemoryRouter, RouterProvider } from 'react-router-dom'
import { routes } from '../../app/routes.jsx'
import { AuthContext } from '../auth/authContext.js'

// Exercise real route/role guards and API adapters with a confirmed test identity.
vi.mock('../auth/AuthProvider.jsx', () => ({ default: ({ children }) => children }))

const action = 'Review the basket setup with your trainer.'
const profile = {
  baristaId: 42, baristaName: 'API Barista', hasData: true, overallScore: 63, targetScore: 80,
  assessedSkillCount: 1, skillGapCount: 1, assessmentCount: 1, lastAssessedAt: '2026-12-08T07:00:00Z',
  groups: [{ groupId: 2, groupName: 'Espresso', score: 63, assessedSkillCount: 1 }],
  skills: [{ skillId: 3, groupId: 2, groupName: 'Espresso', skillName: 'Basket setup', score: 63, target: 80, gap: true, assessedAt: '2026-12-08T07:00:00Z' }],
  gaps: [{ skillId: 3, groupId: 2, groupName: 'Espresso', skillName: 'Basket setup', score: 63, target: 80, gap: 17 }], history: [],
}
const recommendations = {
  baristaId: 42, baristaName: 'API Barista', hasData: true, targetScore: 80,
  items: [{ skillId: 3, groupId: 2, groupName: 'Espresso', skillName: 'Basket setup', currentScore: 63,
    targetScore: 80, gap: 17, priority: 'MEDIUM', reason: 'The latest criterion result is below the target.', suggestedAction: action }],
}
let request

function response(path) {
  if (path.startsWith('/recommendations/')) return recommendations
  if (path.startsWith('/analytics/my-profile') || path.startsWith('/analytics/baristas/42')) return profile
  if (path === '/analytics/overview') return { baristaCount: 1, assessedBaristaCount: 1, averageScore: 63, skillGapCount: 1, targetScore: 80 }
  if (path.startsWith('/training') || path.startsWith('/analytics/baristas?')) {
    const size = Number(new URL(path, 'http://test.local').searchParams.get('size') ?? 50)
    return { items: [], page: 0, size, totalElements: 0, totalPages: 0, statistics: { total: 0, active: 0, drafts: 0, overdue: 0 } }
  }
  if (path === '/practice/pending' || path === '/certificates') return []
  throw new Error(`Unexpected request: ${path}`)
}

beforeEach(() => {
  request = vi.fn(async path => response(path))
  window.matchMedia = query => ({ matches: true, media: query, addEventListener() {}, removeEventListener() {} })
})

function show(role, path) {
  const user = { userId: 42, username: 'viewer', fullName: 'Workspace Viewer', status: 'ACTIVE',
    activeRoles: [role], assignedRoles: [role], defaultActiveRoles: [role] }
  const router = createMemoryRouter(routes, { initialEntries: [path] })
  render(<AuthContext.Provider value={{ user, request, restoring: false, clearSignIn: vi.fn() }}><RouterProvider router={router} /></AuthContext.Provider>)
  return router
}

const panel = () => within(screen.getByRole('heading', { name: 'Recommended training actions' }).closest('.card'))

it.each(['BARISTA', 'TRAINER'])('removes redundant sidebar and dashboard recommendation links for %s', async role => {
  show(role, `/workspace/${role.toLowerCase()}`)
  await screen.findByText('Workspace data')
  await waitFor(() => expect(screen.queryByText('Loading workspace summaries')).toBeNull())
  expect(screen.queryByRole('link', { name: /Recommended Training/i })).toBeNull()
  const analyticsLabel = role === 'BARISTA' ? 'Competency Overview' : 'Barista Progress'
  expect(screen.getByRole('link', { name: analyticsLabel })).toBeTruthy()
  expect(screen.getByRole('link', { name: `Open ${analyticsLabel}` })).toBeTruthy()
})

it.each([
  ['BARISTA', 'recommendations', '/workspace/barista/analytics'],
  ['BARISTA', 'recommendations/42', '/workspace/barista/analytics'],
  ['TRAINER', 'recommendations', '/workspace/trainer/analytics/baristas'],
  ['TRAINER', 'recommendations/42', '/workspace/trainer/analytics/baristas'],
])('preserves the %s legacy %s redirect', async (role, legacy, destination) => {
  const router = show(role, `/workspace/${role.toLowerCase()}/${legacy}`)
  await waitFor(() => expect(router.state.location.pathname).toBe(destination))
})

it.each(['MANAGER', 'ADMIN'])('preserves %s standalone-route denial', async role => {
  show(role, `/workspace/${role.toLowerCase()}/recommendations`)
  expect(await screen.findByRole('heading', { name: 'Access denied' })).toBeTruthy()
  expect(request.mock.calls.some(([path]) => path.startsWith('/recommendations/'))).toBe(false)
})

it.each(['BARISTA', 'TRAINER', 'MANAGER'])('keeps API-backed actions inside %s Analytics', async role => {
  show(role, role === 'BARISTA' ? '/workspace/barista/analytics' : `/workspace/${role.toLowerCase()}/analytics/baristas/42`)
  expect(await panel().findByText(action)).toBeTruthy()
  expect(panel().getByText(/Score 63.0 \/ target 80.0 · gap 17.0/)).toBeTruthy()
  const path = role === 'BARISTA' ? '/recommendations/my-recommendations' : '/recommendations/baristas/42'
  expect(request).toHaveBeenCalledWith(path, { cache: 'no-store' })
})

it('shows loading and the genuine no-assessment state while the API read resolves', async () => {
  let resolve
  const pending = new Promise(done => { resolve = done })
  request.mockImplementation(async path => path.startsWith('/recommendations/') ? pending : response(path))
  show('BARISTA', '/workspace/barista/analytics')
  expect(await panel().findByText('Loading recommendations')).toBeTruthy()
  await act(async () => { resolve({ ...recommendations, hasData: false, items: [] }) })
  expect(await panel().findByText('No assessment data available yet')).toBeTruthy()
  expect(panel().queryByText(action)).toBeNull()
})

it('keeps an independent recommendation error retryable and shows the no-gap state on recovery', async () => {
  let attempts = 0
  request.mockImplementation(async path => {
    if (!path.startsWith('/recommendations/')) return response(path)
    if (++attempts === 1) throw new Error('Recommendation service unavailable.')
    return { ...recommendations, items: [] }
  })
  show('BARISTA', '/workspace/barista/analytics')
  expect(await panel().findByText('Recommendations could not be loaded')).toBeTruthy()
  expect(panel().getByText('Recommendation service unavailable.')).toBeTruthy()
  fireEvent.click(panel().getByRole('button', { name: 'Retry' }))
  expect(await panel().findByText('No recommended action')).toBeTruthy()
  expect(attempts).toBe(2)
})
