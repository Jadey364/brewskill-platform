import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import { act, fireEvent, render, screen } from '@testing-library/react'
import { createMemoryRouter, RouterProvider } from 'react-router-dom'
import { routes } from '../../app/routes.jsx'
import { authService } from './service.js'
import { ApiError } from '../../shared/api/httpClient.js'

vi.mock('./service.js', () => ({ authService: {
  signIn: vi.fn(), currentUser: vi.fn(), googleConfig: vi.fn(), refresh: vi.fn(),
  logout: vi.fn(), exchangeGoogle: vi.fn(),
} }))

const key = 'brewskill.rememberedLogin'
const password = 'Private-test-password'
const access = { accessToken: 'memory-only-access', tokenType: 'Bearer', expiresIn: 300 }
const identity = { userId: 7, username: 'canonical.username', fullName: 'Test User',
  assignedRoles: ['ADMIN'], activeRoles: ['ADMIN'], status: 'ACTIVE', onboardingStatus: 'COMPLETED' }
const previous = { identifier: 'previous.user', rememberMe: true }

beforeEach(() => {
  vi.resetAllMocks()
  localStorage.clear()
  sessionStorage.clear()
  authService.refresh.mockRejectedValue(new ApiError('No session.', { status: 401 }))
  authService.signIn.mockResolvedValue(access)
  authService.currentUser.mockResolvedValue(identity)
  authService.googleConfig.mockResolvedValue({ enabled: true })
  authService.logout.mockResolvedValue({})
})
afterEach(() => { vi.restoreAllMocks(); localStorage.clear(); sessionStorage.clear(); vi.useRealTimers() })

function saved() { return JSON.parse(localStorage.getItem(key)) }
function seed(value = previous) { localStorage.setItem(key, JSON.stringify(value)) }
async function loginPage(path = '/login') {
  const router = createMemoryRouter(routes, { initialEntries: [path] })
  const view = render(<RouterProvider router={router} />)
  await screen.findByRole('heading', { name: 'Sign in to BrewSkill' })
  return { ...view, router }
}
function expectForm(identifier, checked) {
  expect(screen.getByLabelText(/^Username or email/).value).toBe(identifier)
  expect(screen.getByRole('checkbox', { name: 'Remember me' }).checked).toBe(checked)
  expect(screen.getByLabelText(/^Password/).value).toBe('')
  expect(screen.queryByLabelText('Account menu')).toBeNull()
}
async function signIn(identifier, remember = true) {
  fireEvent.change(screen.getByLabelText(/^Username or email/), { target: { value: identifier } })
  fireEvent.change(screen.getByLabelText(/^Password/), { target: { value: password } })
  const checkbox = screen.getByRole('checkbox', { name: 'Remember me' })
  if (checkbox.checked !== remember) fireEvent.click(checkbox)
  fireEvent.click(screen.getByRole('button', { name: 'Sign in', exact: true }))
  await screen.findByLabelText('Account menu')
}
async function signOut() {
  fireEvent.click(screen.getByLabelText('Account menu'))
  fireEvent.click(screen.getByRole('button', { name: 'Sign Out' }))
  await screen.findByRole('heading', { name: 'Sign in to BrewSkill' })
}

it.each(['new.user', 'verified@example.test'])('remembers successful %s, preserves it after server logout and restores an empty password', async identifier => {
  await loginPage()
  await signIn(` ${identifier} `)
  expect(authService.signIn).toHaveBeenCalledWith(identifier, password, true)
  expect(saved()).toEqual({ identifier, rememberMe: true })
  expect(localStorage.length).toBe(1)
  expect(sessionStorage.length).toBe(0)
  await signOut()
  expect(authService.logout).toHaveBeenCalledTimes(1)
  expectForm(identifier, true)
  expect(saved()).toEqual({ identifier, rememberMe: true })
  expect(authService.signIn).toHaveBeenCalledTimes(1)
})

it('restores only the identifier/preference when Login is remounted, without a session or password', async () => {
  const view = await loginPage()
  await signIn('reload.user')
  await signOut()
  fireEvent.change(screen.getByLabelText(/^Password/), { target: { value: 'unsent-secret' } })
  view.unmount()
  await loginPage()
  expectForm('reload.user', true)
  expect(authService.refresh).toHaveBeenCalledTimes(2)
  expect(authService.signIn).toHaveBeenCalledTimes(1)
})

it('immediately forgets the identifier when unchecked, even before submission and after remount', async () => {
  seed()
  const view = await loginPage()
  expectForm(previous.identifier, true)
  fireEvent.click(screen.getByRole('checkbox', { name: 'Remember me' }))
  expect(saved()).toBeNull()
  expect(screen.getByLabelText(/^Username or email/).value).toBe(previous.identifier)
  view.unmount()
  await loginPage()
  expectForm('', false)
})

it('does not remember an ordinary login or keep its identifier after logout/remount', async () => {
  seed()
  const view = await loginPage()
  await signIn('normal.user', false)
  expect(authService.signIn).toHaveBeenCalledWith('normal.user', password)
  expect(saved()).toBeNull()
  await signOut()
  expectForm('', false)
  view.unmount()
  await loginPage()
  expectForm('', false)
})

it('does not overwrite a remembered successful identifier when another login fails', async () => {
  seed()
  authService.signIn.mockRejectedValue(new ApiError('Invalid credentials.', { status: 401 }))
  const view = await loginPage()
  fireEvent.change(screen.getByLabelText(/^Username or email/), { target: { value: 'wrong.user' } })
  fireEvent.change(screen.getByLabelText(/^Password/), { target: { value: password } })
  fireEvent.click(screen.getByRole('button', { name: 'Sign in', exact: true }))
  await screen.findByText('Invalid credentials.')
  expect(saved()).toEqual(previous)
  expect(screen.getByLabelText(/^Password/).value).toBe('')
  view.unmount()
  await loginPage()
  expectForm(previous.identifier, true)
})

it('does not save typing, checkbox selection or a failed first login', async () => {
  authService.signIn.mockRejectedValue(new ApiError('Invalid credentials.', { status: 401 }))
  await loginPage()
  fireEvent.change(screen.getByLabelText(/^Username or email/), { target: { value: 'unsuccessful.user' } })
  fireEvent.change(screen.getByLabelText(/^Password/), { target: { value: password } })
  fireEvent.click(screen.getByRole('checkbox', { name: 'Remember me' }))
  expect(saved()).toBeNull()
  fireEvent.click(screen.getByRole('button', { name: 'Sign in', exact: true }))
  await screen.findByText('Invalid credentials.')
  expect(saved()).toBeNull()
  expect(screen.getByLabelText(/^Password/).value).toBe('')
})

it('replaces the old preference only after a different account successfully authenticates', async () => {
  seed()
  await loginPage()
  await signIn('replacement@example.test')
  expect(saved()).toEqual({ identifier: 'replacement@example.test', rememberMe: true })
  await signOut()
  expectForm('replacement@example.test', true)
})

it('does not save a preference before current identity validation succeeds', async () => {
  seed()
  authService.currentUser.mockResolvedValue({ ...identity, status: 'LOCKED' })
  await loginPage()
  fireEvent.change(screen.getByLabelText(/^Username or email/), { target: { value: 'unvalidated.user' } })
  fireEvent.change(screen.getByLabelText(/^Password/), { target: { value: password } })
  fireEvent.click(screen.getByRole('button', { name: 'Sign in', exact: true }))
  await screen.findByText('Sign-in could not be completed. Please try again.')
  expect(saved()).toEqual(previous)
  expect(screen.queryByLabelText('Account menu')).toBeNull()
})

it('restores only the identifier after an active session expires and refresh is rejected', async () => {
  seed()
  authService.signIn.mockResolvedValue({ ...access, expiresIn: 16 })
  await loginPage()
  await signIn('expiring.user')
  await act(async () => { await new Promise(resolve => setTimeout(resolve, 1100)) })
  await screen.findByText('Your session has expired. Please sign in again.')
  expectForm('expiring.user', true)
  expect(authService.refresh).toHaveBeenCalledTimes(2)
  expect(authService.signIn).toHaveBeenCalledTimes(1)
})

it('does not establish protected authentication from a stored identifier when startup refresh fails', async () => {
  seed()
  await loginPage('/profile')
  expectForm(previous.identifier, true)
  expect(authService.signIn).not.toHaveBeenCalled()
  expect(authService.currentUser).not.toHaveBeenCalled()
})

it('keeps the remembered identifier while Google exchange uses the existing authentication path', async () => {
  seed()
  authService.exchangeGoogle.mockResolvedValue(access)
  render(<RouterProvider router={createMemoryRouter(routes, { initialEntries: ['/auth/google/complete'] })} />)
  await screen.findByLabelText('Account menu')
  expect(authService.exchangeGoogle).toHaveBeenCalledTimes(1)
  expect(authService.signIn).not.toHaveBeenCalled()
  expect(saved()).toEqual(previous)
  await signOut()
  expectForm(previous.identifier, true)
})

it.each(['not-json', JSON.stringify({ identifier: 'ignored.user', rememberMe: false }),
  JSON.stringify({ identifier: 'x'.repeat(255), rememberMe: true }),
  JSON.stringify({ identifier: 42, rememberMe: true })])('ignores malformed or invalid stored preferences (%#)', async value => {
  localStorage.setItem(key, value)
  await loginPage()
  expectForm('', false)
  expect(authService.signIn).not.toHaveBeenCalled()
})

it('keeps authentication and logout usable when browser storage is blocked', async () => {
  for (const method of ['getItem', 'setItem', 'removeItem']) {
    vi.spyOn(Storage.prototype, method).mockImplementation(() => { throw new DOMException('Blocked', 'SecurityError') })
  }
  await loginPage()
  expectForm('', false)
  await signIn('private.browser')
  await signOut()
  expectForm('', false)
  expect(authService.logout).toHaveBeenCalledTimes(1)
})
