import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import { act, fireEvent, render, screen, waitFor } from '@testing-library/react'
import { createMemoryRouter, MemoryRouter, RouterProvider } from 'react-router-dom'
import { routes } from '../../app/routes.jsx'
import { authService } from './service.js'
import AuthProvider from './AuthProvider.jsx'
import { useAuth } from './useAuth.js'
import { ApiError } from '../../shared/api/httpClient.js'

vi.mock('./service.js', () => ({ authService: {
  signIn: vi.fn(), currentUser: vi.fn(), googleConfig: vi.fn(), refresh: vi.fn(), logout: vi.fn(),
  register: vi.fn(), recoveryRequest: vi.fn(), recoveryVerify: vi.fn(), recoveryReset: vi.fn(),
} }))

let current
const initial = { accessToken: 'initial-access', tokenType: 'Bearer', expiresIn: 300 }
const renewed = { ...initial, accessToken: 'renewed-access' }
const challenge = { challengeId: 'cc16babd-9c97-4bc0-a82b-80042718df06', resendAfterSeconds: 60, message: 'If this account is eligible, a code will arrive shortly.' }
function response(data, status = 200) { return { ok: status < 400, status, json: async () => status < 400 ? { success: true, data } : { success: false, code: 'UNAUTHORIZED', message: 'Please sign in again.' } } }

beforeEach(() => {
  vi.resetAllMocks()
  current = { userId: 7, username: 'account.user', fullName: 'Account User', assignedRoles: ['ADMIN'], activeRoles: ['ADMIN'], status: 'ACTIVE', onboardingStatus: 'COMPLETED', signInMethods: ['PASSWORD'], email: null }
  authService.refresh.mockRejectedValue(new ApiError('No session.', { status: 401 }))
  authService.signIn.mockResolvedValue(initial)
  authService.currentUser.mockImplementation(async () => current)
  authService.googleConfig.mockResolvedValue({ enabled: false })
  authService.logout.mockResolvedValue({})
  authService.recoveryRequest.mockResolvedValue(challenge)
  authService.recoveryVerify.mockResolvedValue({ authorization: 'restricted-reset-authorization', expiresIn: 300 })
  authService.recoveryReset.mockResolvedValue({})
  vi.stubGlobal('fetch', vi.fn(async () => response(current)))
})
afterEach(() => { localStorage.clear(); vi.unstubAllGlobals(); vi.useRealTimers() })
function renderRoute(path = '/login') { return render(<RouterProvider router={createMemoryRouter(routes, { initialEntries: [path] })} />) }

it('restores a valid session before evaluating protected profile routes without browser token storage', async () => {
  authService.refresh.mockResolvedValue(initial)
  renderRoute('/profile')
  expect(screen.getByRole('status').textContent).toContain('Restoring')
  expect(screen.queryByRole('heading', { name: 'Sign in to BrewSkill' })).toBeNull()
  await screen.findByRole('heading', { name: 'My Profile' })
  expect(authService.refresh).toHaveBeenCalledTimes(1)
  expect(authService.currentUser).toHaveBeenCalledWith('initial-access')
  expect(localStorage.length + sessionStorage.length).toBe(0)
})

it('offers password visibility and sends Remember Me only when selected', async () => {
  renderRoute()
  await screen.findByRole('heading', { name: 'Sign in to BrewSkill' })
  const password = screen.getByLabelText(/^Password/)
  fireEvent.change(screen.getByLabelText(/^Username or email/), { target: { value: 'account.user' } })
  fireEvent.change(password, { target: { value: 'Private-test-password' } })
  fireEvent.click(screen.getByRole('button', { name: 'Show password', exact: true }))
  expect(password.type).toBe('text')
  fireEvent.click(screen.getByRole('button', { name: 'Hide password', exact: true }))
  expect(password.type).toBe('password')
  fireEvent.click(screen.getByRole('checkbox', { name: 'Remember me' }))
  fireEvent.click(screen.getByRole('button', { name: 'Sign in', exact: true }))
  await screen.findByLabelText('Account menu')
  expect(authService.signIn).toHaveBeenCalledWith('account.user', 'Private-test-password', true)
  expect(localStorage.length).toBe(1)
  expect(JSON.parse(localStorage.getItem('brewskill.rememberedLogin'))).toEqual({ identifier: 'account.user', rememberMe: true })
  expect(sessionStorage.length).toBe(0)
})

it('keeps a recoverable server logout failure visible instead of claiming a successful logout', async () => {
  authService.refresh.mockResolvedValue(initial)
  authService.logout.mockRejectedValueOnce(new Error('offline'))
  renderRoute('/profile')
  await screen.findByRole('heading', { name: 'My Profile' })
  fireEvent.click(screen.getByLabelText('Account menu'))
  fireEvent.click(screen.getByRole('button', { name: 'Sign Out' }))
  expect(await screen.findByText(/Sign out could not be completed/)).toBeTruthy()
  expect(screen.getByLabelText('Account menu')).toBeTruthy()
  fireEvent.click(screen.getByRole('button', { name: 'Sign Out' }))
  await screen.findByRole('heading', { name: 'Sign in to BrewSkill' })
  expect(authService.logout).toHaveBeenCalledTimes(2)
})

function RequestProbe() {
  const { user, restoring, request, authNotice } = useAuth()
  return <div>{restoring ? 'restoring' : user ? 'signed in' : 'signed out'}
    {authNotice && <p>{authNotice}</p>}
    <button onClick={() => Promise.all([request('/one'), request('/two')]).catch(() => {})}>Parallel requests</button>
  </div>
}

it('uses one refresh for concurrent unauthorized requests and retries each request once', async () => {
  authService.refresh.mockResolvedValueOnce(initial).mockResolvedValue(renewed)
  const fetch = vi.fn(async (_url, options) => options.headers.Authorization === 'Bearer initial-access' ? response(null, 401) : response({ ok: true }))
  vi.stubGlobal('fetch', fetch)
  render(<MemoryRouter><AuthProvider><RequestProbe /></AuthProvider></MemoryRouter>)
  await screen.findByText('signed in')
  fireEvent.click(screen.getByRole('button', { name: 'Parallel requests' }))
  await waitFor(() => expect(fetch).toHaveBeenCalledTimes(4))
  expect(authService.refresh).toHaveBeenCalledTimes(2)
  expect(fetch.mock.calls.filter(([, options]) => options.headers.Authorization === 'Bearer renewed-access')).toHaveLength(2)
})

it('clears an expired session and stops retrying after refresh is rejected', async () => {
  authService.refresh.mockResolvedValueOnce(initial).mockRejectedValue(new ApiError('Expired.', { status: 401 }))
  const fetch = vi.fn(async () => response(null, 401))
  vi.stubGlobal('fetch', fetch)
  render(<MemoryRouter><AuthProvider><RequestProbe /></AuthProvider></MemoryRouter>)
  await screen.findByText('signed in')
  fireEvent.click(screen.getByRole('button', { name: 'Parallel requests' }))
  await screen.findByText('signed out')
  expect(screen.getByText('SESSION_EXPIRED')).toBeTruthy()
  expect(authService.refresh).toHaveBeenCalledTimes(2)
  expect(fetch).toHaveBeenCalledTimes(2)
})

it('refreshes automatically before access expiry', async () => {
  authService.refresh.mockResolvedValueOnce(initial).mockResolvedValue(renewed)
  vi.useFakeTimers()
  await act(async () => { render(<MemoryRouter><AuthProvider><RequestProbe /></AuthProvider></MemoryRouter>) })
  expect(screen.getByText('signed in')).toBeTruthy()
  await act(async () => { await vi.advanceTimersByTimeAsync(285000) })
  expect(authService.refresh).toHaveBeenCalledTimes(2)
  expect(authService.currentUser).toHaveBeenLastCalledWith('renewed-access')
  expect(screen.getByText('signed in')).toBeTruthy()
})

it('shows advisory password strength without changing the approved registration password policy', async () => {
  renderRoute('/register')
  const password = screen.getByLabelText(/^Password/)
  fireEvent.change(password, { target: { value: 'abcdefgh' } })
  expect(screen.getByText('Password strength: Weak')).toBeTruthy()
  fireEvent.change(password, { target: { value: 'Unique-coffee-phrase' } })
  expect(screen.getByText('Password strength: Strong')).toBeTruthy()
  expect(screen.getByRole('meter').getAttribute('value')).toBe('3')
})

it('prevents duplicate registration submissions while preserving optional email and a clear success state', async () => {
  let finish
  authService.register.mockImplementation(() => new Promise(resolve => { finish = resolve }))
  renderRoute('/register')
  for (const [label, value] of [[/^Full name/, 'New Account'], [/^Username/, 'new.account'], [/^Password/, 'Private-test-password'], [/^Confirm password/, 'Private-test-password']])
    fireEvent.change(screen.getByLabelText(label), { target: { value } })
  const button = screen.getByRole('button', { name: 'Create account' })
  fireEvent.click(button)
  fireEvent.submit(button.closest('form'))
  expect(authService.register).toHaveBeenCalledTimes(1)
  expect(screen.getByRole('button', { name: /Creating account/ }).disabled).toBe(true)
  expect(authService.register).toHaveBeenCalledWith(expect.objectContaining({ email: null }))
  await act(async () => { finish({}) })
  await screen.findByText('Account created. Sign in to choose your role.')
  expect(authService.signIn).not.toHaveBeenCalled()
})

it('completes recovery with a restricted in-memory authorization, confirmation and login redirect', async () => {
  renderRoute('/forgot-password')
  fireEvent.change(screen.getByLabelText(/^Recovery email/), { target: { value: 'recover@example.test' } })
  fireEvent.click(screen.getByRole('button', { name: 'Send recovery code' }))
  await screen.findByLabelText(/^Verification code/)
  expect(screen.getByRole('button', { name: /Resend code in/ }).disabled).toBe(true)
  fireEvent.change(screen.getByLabelText(/^Verification code/), { target: { value: '123456' } })
  fireEvent.click(screen.getByRole('button', { name: 'Verify code' }))
  await screen.findByLabelText(/^New password/)
  fireEvent.change(screen.getByLabelText(/^New password/), { target: { value: 'Unique-coffee-phrase' } })
  fireEvent.change(screen.getByLabelText(/^Confirm new password/), { target: { value: 'different' } })
  fireEvent.click(screen.getByRole('button', { name: 'Reset password' }))
  expect(screen.getByText('Passwords must match.')).toBeTruthy()
  expect(authService.recoveryReset).not.toHaveBeenCalled()
  fireEvent.change(screen.getByLabelText(/^Confirm new password/), { target: { value: 'Unique-coffee-phrase' } })
  fireEvent.click(screen.getByRole('button', { name: 'Reset password' }))
  await screen.findByText('Password reset. Sign in with your new password.')
  expect(authService.recoveryReset).toHaveBeenCalledWith('restricted-reset-authorization', 'Unique-coffee-phrase', 'Unique-coffee-phrase')
  expect(authService.signIn).not.toHaveBeenCalled()
  expect(localStorage.length + sessionStorage.length).toBe(0)
})

it('rejects invalid OTP locally and retains a recoverable server OTP error', async () => {
  authService.recoveryVerify.mockRejectedValueOnce(new Error('The code is incorrect, expired, or already used.'))
  renderRoute('/forgot-password')
  fireEvent.change(screen.getByLabelText(/^Recovery email/), { target: { value: 'recover@example.test' } })
  fireEvent.click(screen.getByRole('button', { name: 'Send recovery code' }))
  await screen.findByLabelText(/^Verification code/)
  fireEvent.click(screen.getByRole('button', { name: 'Verify code' }))
  expect(screen.getByText('Enter the 6-digit code from your email.')).toBeTruthy()
  expect(authService.recoveryVerify).not.toHaveBeenCalled()
  fireEvent.change(screen.getByLabelText(/^Verification code/), { target: { value: '123456' } })
  fireEvent.click(screen.getByRole('button', { name: 'Verify code' }))
  await screen.findByText('The code is incorrect, expired, or already used.')
  expect(screen.queryByLabelText(/^New password/)).toBeNull()
})
