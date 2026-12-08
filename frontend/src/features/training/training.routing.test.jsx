import { act, fireEvent, render, screen } from '@testing-library/react'
import { createMemoryRouter, RouterProvider } from 'react-router-dom'
import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import { routes } from '../../app/routes.jsx'
import { authService } from '../auth/service.js'
import { trainingReturnPath } from './trainingNavigation.js'

vi.mock('../auth/service.js', () => ({ authService: { signIn: vi.fn(), currentUser: vi.fn(), googleConfig: vi.fn().mockResolvedValue({ enabled: false }) } }))
const time = '2026-12-03T00:00:00Z'
const program = { id: 10, name: 'Reloaded Espresso', description: '', status: 'ACTIVE', version: 0, competencyCount: 1, assignedBaristaCount: 1, assignedTrainer: { id: 5, fullName: 'Trainer A' }, canEdit: true, targetDate: '2026-12-20', createdBy: { id: 6, fullName: 'Manager A' }, createdAt: time, updatedAt: time, canReassignTrainer: true, skills: [{ linkId: 1, skillId: 2, groupId: 3, groupName: 'Espresso', name: 'Dosing', referenced: false }], baristas: [{ enrollmentId: 1, userId: 21, fullName: 'Barista A', email: null, assignedAt: time, available: true, referenced: false }] }
let fetcher
beforeEach(() => {
  vi.clearAllMocks()
  authService.signIn.mockResolvedValue({ accessToken: 'test-access-token', tokenType: 'Bearer', expiresIn: 300 })
  fetcher = vi.fn(async () => ({ ok: true, status: 200, json: async () => ({ success: true, data: program }) }))
  vi.stubGlobal('fetch', fetcher)
  window.matchMedia = query => ({ matches: true, media: query, addEventListener() {}, removeEventListener() {} })
})
afterEach(() => vi.unstubAllGlobals())
function show(path, role) {
  authService.currentUser.mockResolvedValue({ userId: 5, username: 'test', fullName: 'Test', status: 'ACTIVE', assignedRoles: [role], activeRoles: [role] })
  const router = createMemoryRouter(routes, { initialEntries: [path] })
  render(<RouterProvider router={router} />)
  return router
}
async function login() {
  fireEvent.change(screen.getByLabelText(/^Username or email/), { target: { value: 'demo' } })
  fireEvent.change(screen.getByLabelText(/^Password/), { target: { value: 'password' } })
  fireEvent.click(screen.getByRole('button', { name: 'Sign in', exact: true }))
}
it('reload/direct-link reauthenticates then retrieves authoritative Details without a repeated success event', async () => {
  const router = show('/workspace/trainer/training/programs/10', 'TRAINER')
  expect(screen.getByRole('heading', { name: 'Sign in to BrewSkill' })).toBeTruthy()
  await login(); await screen.findByRole('heading', { name: 'Reloaded Espresso' })
  expect(router.state.location.pathname).toBe('/workspace/trainer/training/programs/10')
  expect(fetcher).toHaveBeenCalledWith('/api/training-programs/10', expect.objectContaining({ cache: 'no-store' }))
  expect(screen.queryByText('Training program created successfully.')).toBeNull()
})
it('never follows a training return path for a different signed-in role', async () => {
  const router = show('/workspace/trainer/training/programs/10', 'MANAGER')
  await login(); await screen.findByLabelText('Account menu')
  expect(router.state.location.pathname).toBe('/workspace/manager')
  expect(fetcher.mock.calls.some(([path]) => path === '/api/training-programs/10')).toBe(false)
})
it('denies Barista Create and Edit route entry before any management training request', async () => {
  const router = show('/login', 'BARISTA'); await login(); await screen.findByLabelText('Account menu')
  await act(async () => router.navigate('/workspace/barista/training/programs/new'))
  expect(screen.getByRole('heading', { name: 'Access denied' })).toBeTruthy(); expect(fetcher.mock.calls.some(([path]) => path.startsWith('/api/training-programs'))).toBe(false)
  await act(async () => router.navigate('/workspace/barista/training/programs/10/edit'))
  expect(screen.getByRole('heading', { name: 'Access denied' })).toBeTruthy(); expect(fetcher.mock.calls.some(([path]) => path.startsWith('/api/training-programs'))).toBe(false)
})
it('bounds the feature-local return path against external and malformed URLs', () => {
  expect(trainingReturnPath('/workspace/barista/training/assigned-programs/10', 'BARISTA')).toBe('/workspace/barista/training/assigned-programs/10')
  for (const path of ['https://example.com', '//example.com', '/workspace/admin/users', '/workspace/trainer/training/programs/../users', '/workspace/trainer/training/programs/10?redirect=evil']) expect(trainingReturnPath(path, 'TRAINER')).toBeNull()
})
