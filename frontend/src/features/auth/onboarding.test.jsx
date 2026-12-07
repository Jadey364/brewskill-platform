import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import { act, fireEvent, render, screen } from '@testing-library/react'
import { createMemoryRouter, RouterProvider } from 'react-router-dom'
import { routes } from '../../app/routes.jsx'
import { authService } from './service.js'
vi.mock('./service.js', () => ({ authService: { signIn: vi.fn(), currentUser: vi.fn(), googleConfig: vi.fn(), selectRoles: vi.fn(), onboarding: vi.fn(), exchangeGoogle: vi.fn() } }))
const restricted = { onboardingToken: 'A'.repeat(43), onboardingStatus: 'NOT_SELECTED', expiresIn: 300 }
const identity = roles => ({ userId: 1, username: 'example.user', fullName: 'Example User', status: 'ACTIVE', assignedRoles: roles, activeRoles: roles })
const access = { accessToken: 'test-access', tokenType: 'Bearer', expiresIn: 300 }
beforeEach(() => {
 vi.resetAllMocks();authService.googleConfig.mockResolvedValue({ enabled: true });authService.signIn.mockResolvedValue(restricted)
 authService.selectRoles.mockResolvedValue(access);authService.currentUser.mockResolvedValue(identity(['BARISTA']))
})
afterEach(() => vi.unstubAllGlobals())
function renderRoute(path = '/login') { const router = createMemoryRouter(routes, { initialEntries: [path] });return { router, ...render(<RouterProvider router={router} />) } }
async function login() {
 const result = renderRoute()
 fireEvent.change(screen.getByLabelText(/^Username or email/), { target: { value: 'example.user' } })
 fireEvent.change(screen.getByLabelText(/^Password/), { target: { value: 'abcdefgh' } })
 fireEvent.click(screen.getByRole('button', { name: 'Sign in' }))
 await screen.findByRole('heading', { level: 1, name: /Choose Your Role|Manager Approval Pending|Administration workspace/ })
 return result
}
it('requires restricted sign-in for onboarding deep links', () => { renderRoute('/onboarding');expect(screen.getByRole('heading', { name: 'Sign in to BrewSkill' })).toBeTruthy() })
it('enters one-time selection without calling business identity and excludes public ADMIN', async () => {
 await login();expect(authService.currentUser).not.toHaveBeenCalled();expect(screen.queryByRole('radio', { name: 'Admin' })).toBeNull()
 fireEvent.click(screen.getByRole('button', { name: 'Save role and continue' }));expect(screen.getByRole('alert').textContent).toContain('Choose exactly one role.')
 expect(localStorage.length + sessionStorage.length).toBe(0)
})
it('allows only one radio selection and never exposes a public Admin choice', async () => {
 await login();const barista = screen.getByRole('radio', { name: 'Barista' });const trainer = screen.getByRole('radio', { name: 'Trainer' });const manager = screen.getByRole('radio', { name: 'Manager' })
 fireEvent.click(barista);fireEvent.click(trainer);expect(barista.checked).toBe(false);expect(trainer.checked).toBe(true)
 fireEvent.click(manager);expect(barista.checked || trainer.checked).toBe(false);expect(manager.checked).toBe(true)
 expect(screen.queryByRole('checkbox')).toBeNull();expect(screen.queryByRole('radio', { name: 'Admin' })).toBeNull()
})
it('saves one role and shows a passive username role label without switching links', async () => {
 const { router } = await login();fireEvent.click(screen.getByRole('radio', { name: 'Barista' }))
 fireEvent.click(screen.getByRole('button', { name: 'Save role and continue' }));await screen.findByRole('heading', { name: 'Barista dashboard' })
 expect(authService.selectRoles).toHaveBeenCalledWith(restricted.onboardingToken, ['BARISTA'])
 expect(screen.getByLabelText('Account menu')).toBeTruthy();expect(screen.queryByRole('link', { name: 'Trainer', exact: true })).toBeNull()
 expect(screen.queryByRole('combobox')).toBeNull()
 await act(async () => { await router.navigate('/workspace/trainer') });expect(screen.getByRole('heading', { name: 'Access denied' })).toBeTruthy()
})
it('rejects an invalid server identity containing multiple roles before opening a workspace', async () => {
 authService.signIn.mockResolvedValue(access);authService.currentUser.mockResolvedValue(identity(['BARISTA', 'TRAINER']))
 renderRoute();fireEvent.change(screen.getByLabelText(/^Username or email/), { target: { value: 'example.user' } });fireEvent.change(screen.getByLabelText(/^Password/), { target: { value: 'abcdefgh' } });fireEvent.click(screen.getByRole('button', { name: 'Sign in' }))
 expect((await screen.findByRole('alert')).textContent).toContain('Sign-in could not be completed. Please try again.');expect(screen.queryByRole('heading', { name: 'Barista dashboard' })).toBeNull()
})
it('shows pending Manager status without creating business authentication', async () => {
 authService.selectRoles.mockResolvedValue({ ...restricted, onboardingToken: 'B'.repeat(43), onboardingStatus: 'PENDING_APPROVAL', approval: { id: 1, status: 'PENDING' } })
 const { router } = await login();fireEvent.click(screen.getByRole('radio', { name: 'Manager' }));fireEvent.click(screen.getByRole('button', { name: 'Request Manager access' }))
 expect(await screen.findByRole('heading', { name: 'Manager Approval Pending' })).toBeTruthy();expect(authService.currentUser).not.toHaveBeenCalled()
 await act(async () => { await router.navigate('/workspace/manager') });expect(screen.getByRole('heading', { name: 'Manager Approval Pending' })).toBeTruthy()
})
it('shows rejection feedback and lets a fresh identity choose again', async () => {
 authService.signIn.mockResolvedValue({ ...restricted, approval: { status: 'REJECTED', reason: 'Please select a training role.' } })
 await login();expect(screen.getByText('Please select a training role.')).toBeTruthy();expect(screen.getByRole('radio', { name: 'Trainer' })).toBeTruthy()
})
it('handles stale challenges without showing a business workspace', async () => {
 authService.selectRoles.mockRejectedValue(new Error('Your sign-in context has expired. Please sign in again.'))
 await login();fireEvent.click(screen.getByRole('radio', { name: 'Barista' }));fireEvent.click(screen.getByRole('button', { name: 'Save role and continue' }))
 expect((await screen.findByRole('alert')).textContent).toContain('expired');expect(screen.queryByRole('heading', { name: 'Barista dashboard' })).toBeNull()
})
it('completes the Google handoff into the same onboarding page', async () => {
 authService.exchangeGoogle.mockResolvedValue(restricted);renderRoute('/auth/google/complete')
 expect(await screen.findByRole('heading', { name: 'Choose Your Role' })).toBeTruthy();expect(authService.exchangeGoogle).toHaveBeenCalledTimes(1)
})
it('handles Google handoff errors without storing or exposing tokens', async () => {
 authService.exchangeGoogle.mockRejectedValue(new Error('Please sign in again.'));renderRoute('/auth/google/complete')
 expect((await screen.findByRole('alert')).textContent).toContain('Please sign in again.');expect(localStorage.length + sessionStorage.length).toBe(0)
})
it('allows ADMIN to review requests and displays the persisted outcome', async () => {
 authService.signIn.mockResolvedValue(access);authService.currentUser.mockResolvedValue(identity(['ADMIN']))
 const fetch = vi.fn().mockResolvedValueOnce({ ok: true, json: async () => ({ success: true, data: [{ id: 3, fullName: 'Candidate', email: 'candidate@example.test', status: 'PENDING', createdAt: '2026-11-24T00:00:00Z' }] }) })
  .mockResolvedValueOnce({ ok: true, json: async () => ({ success: true, data: { status: 'APPROVED' } }) })
  .mockResolvedValueOnce({ ok: true, json: async () => ({ success: true, data: [] }) })
 vi.stubGlobal('fetch', fetch);await login();fireEvent.click(screen.getByRole('link', { name: 'Review Manager requests' }))
 fireEvent.click(await screen.findByRole('button', { name: 'Approve Candidate' }));fireEvent.change(screen.getByLabelText(/Decision reason/), { target: { value: 'Business approval' } });fireEvent.click(screen.getByRole('button', { name: 'Confirm decision' }));expect(await screen.findByText('Request approved. The user must sign in again.')).toBeTruthy()
 expect(fetch.mock.calls[1][0]).toBe('/api/auth/manager-requests/3/approve');expect(fetch.mock.calls[1][1].headers.Authorization).toBe('Bearer test-access')
})
