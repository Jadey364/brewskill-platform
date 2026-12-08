import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import { act, fireEvent, render, screen } from '@testing-library/react'
import { createMemoryRouter, RouterProvider } from 'react-router-dom'
import { routes } from './routes.jsx'
import { authService } from '../features/auth/service.js'

vi.mock('../features/auth/service.js', () => ({ authService: { signIn: vi.fn(), currentUser: vi.fn(), googleConfig: vi.fn().mockResolvedValue({ enabled: false }) } }))

const identity = role => ({ userId: 1, username: 'example.user', fullName: 'Example User', status: 'ACTIVE', assignedRoles: [role], activeRoles: [role] })
const loginResult = { accessToken: 'test-access-token', tokenType: 'Bearer', expiresIn: 300 }

beforeEach(() => {
  vi.clearAllMocks()
  authService.signIn.mockResolvedValue(loginResult)
  authService.currentUser.mockResolvedValue(identity('BARISTA'))
})
afterEach(() => { vi.useRealTimers(); vi.unstubAllGlobals() })

window.matchMedia = query => ({
  matches: true,
  media: query,
  addEventListener() {},
  removeEventListener() {},
})

function renderRoute(path) {
  const router = createMemoryRouter(routes, { initialEntries: [path] })
  return { router, ...render(<RouterProvider router={router} />) }
}

function fillLogin() {
  fireEvent.change(screen.getByLabelText(/^Username or email/), { target: { value: 'example.user' } })
  fireEvent.change(screen.getByLabelText(/^Password/), { target: { value: 'Test password!' } })
  fireEvent.click(screen.getByRole('button', { name: 'Sign in' }))
}

async function authenticatedRoute(role, path) {
  authService.currentUser.mockResolvedValue(identity(role))
  const result = renderRoute('/login')
  fillLogin()
  await screen.findByLabelText('Account menu')
  await act(async () => { await result.router.navigate(path) })
  return result
}

it('redirects anonymous root and deep workspace links to login', async () => {
  renderRoute('/')
  expect(screen.getByRole('heading', { level: 1, name: 'Sign in to BrewSkill' })).toBeTruthy()
  expect(authService.currentUser).not.toHaveBeenCalled()
})

it('connects login and confirms the identity before loading workspace summaries', async () => {
  await authenticatedRoute('BARISTA', '/workspace/barista')
  expect(screen.getByRole('heading', { level: 1, name: 'Barista dashboard' })).toBeTruthy()
  expect(screen.getByText('Workspace data')).toBeTruthy()
  expect(screen.queryByText('Sample data')).toBeNull()
  expect(screen.queryByText('Design System')).toBeNull()
  expect(authService.signIn).toHaveBeenCalledWith('example.user', 'Test password!')
  expect(authService.currentUser).toHaveBeenCalledWith('test-access-token')
  expect(screen.queryByRole('combobox', { name: 'View as role' })).toBeNull()
})

it('shows role-specific Trainer assessment and analytics areas', async () => {
  await authenticatedRoute('TRAINER', '/workspace/trainer')
  expect(screen.getByRole('heading', { level: 1, name: 'Trainer dashboard' })).toBeTruthy()
  expect(screen.getByRole('link', { name: 'Pending Assessments' }).getAttribute('href')).toBe('/workspace/trainer/assessments/pending')
  expect(screen.getByRole('link', { name: 'Barista Progress' }).getAttribute('href')).toBe('/workspace/trainer/analytics/baristas')
})

it('denies obsolete Manager user management access', async () => {
  await authenticatedRoute('MANAGER', '/workspace/manager/users')
  expect(screen.getByRole('heading', { name: 'Access denied' })).toBeTruthy()
  expect(screen.queryByRole('link', { name: 'User Management' })).toBeNull()
})

it('requires an assigned active program before showing the evidence submission form', async () => {
  const fetch = vi.fn(async () => ({ ok: true, json: async () => ({ success: true, data: { items: [], page: 0, size: 25, totalElements: 0, totalPages: 0 } }) }))
  vi.stubGlobal('fetch', fetch)
  await authenticatedRoute('BARISTA', '/workspace/barista/practice/submit')
  expect(screen.getByRole('heading', { level: 1, name: 'Submit Practice Evidence' })).toBeTruthy()
  await screen.findByText('No active training programs available')
  expect(screen.queryByRole('button', { name: 'Submit Evidence' })).toBeNull()
  expect(fetch.mock.calls.some(([path]) => path.includes('/training/my-programs?') && path.includes('status=ACTIVE'))).toBe(true)
})

it('shows the barista practice evidence upload form with drafts', async () => {
  const program = { id: 1, name: 'Assigned program', description: '', status: 'ACTIVE', targetDate: '2026-12-20', competencyCount: 1, assignedTrainer: { id: 2, fullName: 'Trainer' }, assignment: { enrollmentId: 3, assignedAt: '2026-12-07T00:00:00Z' }, canSubmitEvidence: true }
  const list = { success: true, data: { items: [program], page: 0, size: 25, totalElements: 1, totalPages: 1 } }
  const detail = { success: true, data: { ...program, skills: [{ skillId: 1, groupId: 1, groupName: 'Group', name: 'Dosing', available: true }] } }
  let skillsBody = list
  vi.stubGlobal('fetch', vi.fn(async path => { skillsBody = path.includes('/training/my-programs/1') ? detail : list; return ({
    ok: true,
    status: 200,
    statusText: 'OK',
    headers: { get: () => 'application/json' },
    json: async () => skillsBody,
    text: async () => JSON.stringify(skillsBody),
    clone() { return this },
  }) }))
  try {
    await authenticatedRoute('BARISTA', '/workspace/barista/practice/submit')
    expect(screen.getByRole('heading', { level: 1, name: 'Submit Practice Evidence' })).toBeTruthy()
    await screen.findByRole('option', { name: 'Assigned program' })
    fireEvent.change(screen.getByLabelText('Training Program'), { target: { value: '1' } })
    await screen.findByRole('option', { name: 'Dosing' })
    expect(screen.getByLabelText(/^Competency Skill/)).toBeTruthy()
    const file = screen.getByLabelText(/^Image or video evidence/)
    expect(file.getAttribute('accept')).toBe('image/jpeg,video/mp4')
    expect(screen.getByLabelText(/^Notes/)).toBeTruthy()
    expect(screen.getByRole('button', { name: 'Save Draft' })).toBeTruthy()
    const submitButton = screen.getByRole('button', { name: 'Submit Evidence' })
    expect(submitButton.disabled).toBe(false)
    fireEvent.submit(submitButton.closest('form'))
    expect((await screen.findByRole('alert')).textContent)
      .toContain('Select an available competency linked to this program.')
  } finally {
    vi.unstubAllGlobals()
  }
})

it('shows unconfigured Google, offers Remember Me and preserves not-found behavior', () => {
  const { unmount } = renderRoute('/login')
  expect(screen.getByRole('button', { name: 'Continue with Google' }).disabled).toBe(true)
  expect(screen.getByRole('checkbox', { name: /remember/i }).checked).toBe(false)
  unmount()

  renderRoute('/ui')
  expect(screen.getByRole('heading', { level: 1, name: 'Page not found' })).toBeTruthy()
})

it('requires authentication for a protected deep link', () => {
  renderRoute('/workspace/manager/users')
  expect(screen.getByRole('heading', { name: 'Sign in to BrewSkill' })).toBeTruthy()
  expect(screen.queryByText('linh@example.test')).toBeNull()
})

it('rejects changing the workspace role or entering another role module', async () => {
  const { router } = await authenticatedRoute('BARISTA', '/workspace/manager/users')
  expect(screen.getByRole('heading', { name: 'Access denied' })).toBeTruthy()
  expect(screen.queryByText('linh@example.test')).toBeNull()
  await act(async () => { await router.navigate('/workspace/barista/users') })
  expect(screen.getByRole('heading', { name: 'Access denied' })).toBeTruthy()
})

it('gives ADMIN an isolated workspace without ordinary business navigation', async () => {
  const { router } = await authenticatedRoute('ADMIN', '/workspace/admin')
  expect(screen.getByRole('heading', { name: 'Administration workspace' })).toBeTruthy()
  expect(screen.queryByRole('link', { name: 'Training Programs' })).toBeNull()
  expect(screen.queryByRole('link', { name: 'Users' })).toBeNull()
  await act(async () => { await router.navigate('/workspace/admin/training/programs') })
  expect(screen.getByRole('heading', { name: 'Access denied' })).toBeTruthy()
})

it('shows validation errors without sending empty credentials', () => {
  renderRoute('/login')
  fireEvent.click(screen.getByRole('button', { name: 'Sign in' }))
  expect(screen.getByText('Username or email is required.')).toBeTruthy()
  expect(screen.getByText('Password is required.')).toBeTruthy()
  expect(authService.signIn).not.toHaveBeenCalled()
})

it('returns an authenticated administrator from a missing page to their own workspace', async () => {
  await authenticatedRoute('ADMIN', '/missing-page')
  fireEvent.click(screen.getByRole('link', { name: 'Return to workspace' }))
  expect(await screen.findByRole('heading', { name: 'Administration workspace' })).toBeTruthy()
  expect(authService.signIn).toHaveBeenCalledTimes(1)
})

it('reports an unavailable account without opening a workspace', async () => {
  authService.signIn.mockRejectedValue(new Error('Your account is locked or inactive.'))
  renderRoute('/login')
  fillLogin()
  expect((await screen.findByRole('alert')).textContent).toContain('locked or inactive')
  expect(screen.getByLabelText(/^Password/).value).toBe('')
  expect(authService.currentUser).not.toHaveBeenCalled()
})

it('disables duplicate submissions while sign-in is in progress and handles network failure', async () => {
  let rejectLogin
  authService.signIn.mockReturnValue(new Promise((resolve, reject) => { rejectLogin = reject }))
  renderRoute('/login')
  fillLogin()
  expect(screen.getByRole('button', { name: 'Signing in…' }).disabled).toBe(true)
  expect(screen.getByLabelText(/^Password/).disabled).toBe(true)
  await act(async () => { rejectLogin(new Error('The platform is not reachable.')) })
  expect(screen.getByRole('alert').textContent).toContain('not reachable')
  expect(authService.signIn).toHaveBeenCalledTimes(1)
})

it('clears memory sign-in and requires a new login after provider remount', async () => {
  const { unmount } = await authenticatedRoute('ADMIN', '/workspace/admin')
  fireEvent.click(screen.getByLabelText('Account menu')); fireEvent.click(screen.getByRole('button', { name: 'Sign Out' }))
  expect(await screen.findByRole('heading', { name: 'Sign in to BrewSkill' })).toBeTruthy()
  unmount()
  renderRoute('/workspace/admin')
  expect(screen.getByRole('heading', { name: 'Sign in to BrewSkill' })).toBeTruthy()
  expect(localStorage.length).toBe(0)
  expect(sessionStorage.length).toBe(0)
})

it('does not establish sign-in if current identity verification fails', async () => {
  authService.currentUser.mockRejectedValue(new Error('Authentication is required.'))
  renderRoute('/login')
  fillLogin()
  expect((await screen.findByRole('alert')).textContent).toContain('Authentication is required.')
  expect(screen.queryByLabelText('Account menu')).toBeNull()
})

it('expires the in-memory sign-in without performing an unfinished refresh', async () => {
  vi.useFakeTimers()
  authService.signIn.mockResolvedValue({ ...loginResult, expiresIn: 60 })
  renderRoute('/login')
  await act(async () => { fillLogin() })
  expect(screen.getByRole('heading', { name: 'Barista dashboard' })).toBeTruthy()
  await act(async () => { vi.advanceTimersByTime(60_000) })
  expect(screen.getByRole('heading', { name: 'Sign in to BrewSkill' })).toBeTruthy()
  expect(authService.signIn).toHaveBeenCalledTimes(1)
})
