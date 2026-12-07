import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import { act, fireEvent, render, screen } from '@testing-library/react'
import { createMemoryRouter, RouterProvider } from 'react-router-dom'
import { routes } from '../../app/routes.jsx'
import { authService } from './service.js'
vi.mock('./service.js', () => ({ authService: { signIn: vi.fn(), currentUser: vi.fn(), googleConfig: vi.fn() } }))
let current, fetchMock, failSave, failLoad
const result = { accessToken: 'initial-token', tokenType: 'Bearer', expiresIn: 300 }
const identity = role => ({ userId: 42, username: 'profile.user', fullName: 'Original Name', email: 'profile@example.test', status: 'ACTIVE', assignedRoles: [role], activeRoles: [role], defaultActiveRoles: [role], onboardingStatus: 'COMPLETED', signInMethods: ['PASSWORD'], createdAt: '2026-11-25T10:00:00Z', avatarUrl: null })
function response(data, status = 200) { return { ok: status >= 200 && status < 300, status, json: async () => status < 400 ? { success: true, data } : { success: false, code: 'REQUEST_FAILED', message: data }, blob: async () => new Blob(['synthetic image'], { type: 'image/png' }) } }
beforeEach(() => {
 vi.resetAllMocks();current = identity('ADMIN');failSave = false;failLoad = false
 authService.signIn.mockResolvedValue(result);authService.currentUser.mockImplementation(async () => current);authService.googleConfig.mockResolvedValue({ enabled: false })
 fetchMock = vi.fn(async (url, options) => {
  if (url === '/api/auth/me' && (!options.method || options.method === 'GET')) { if (failLoad) throw new Error('offline');return response(current) }
  if (url === '/api/auth/me' && options.method === 'PATCH') {
   if (failSave) return response('Your profile could not be saved. Please try again.', 503)
   current = { ...current, ...JSON.parse(options.body) };return response({ ...result, accessToken: 'updated-token', user: current })
  }
  if (url === '/api/auth/me/password') return response({ message: 'Password changed. Please sign in again.' })
  if (url === '/api/auth/me/avatar' && options.method === 'PUT') { current = { ...current, avatarUrl: '/api/auth/me/avatar' };return response({ ...result, accessToken: 'avatar-token', user: current }) }
  if (url === '/api/auth/me/avatar' && options.method === 'DELETE') { current = { ...current, avatarUrl: null };return response({ ...result, accessToken: 'removed-avatar-token', user: current }) }
  if (url === '/api/auth/me/avatar') return response({})
  throw new Error('Unexpected test request')
 })
 vi.stubGlobal('fetch', fetchMock)
 vi.stubGlobal('URL', class extends URL { static createObjectURL = vi.fn(() => 'blob:test-avatar'); static revokeObjectURL = vi.fn() })
})
afterEach(() => vi.unstubAllGlobals())
function renderRoute(path = '/login') { const router = createMemoryRouter(routes, { initialEntries: [path] });return { router, ...render(<RouterProvider router={router} />) } }
async function signIn() {
 const view = renderRoute();fireEvent.change(screen.getByLabelText(/^Username or email/), { target: { value: 'profile.user' } });fireEvent.change(screen.getByLabelText(/^Password/), { target: { value: 'test-password' } });fireEvent.click(screen.getByRole('button', { name: 'Sign in', exact: true }));await screen.findByLabelText('Account menu');return view
}
async function openProfile() { const view = await signIn();fireEvent.click(screen.getByLabelText('Account menu'));fireEvent.click(screen.getByRole('link', { name: 'My Profile' }));await screen.findByRole('heading', { name: 'Personal Information' });return view }
it.each(['BARISTA', 'TRAINER', 'MANAGER', 'ADMIN'])('opens one real shared Profile for %s', async role => {
 current = identity(role);const { router } = await openProfile()
 expect(router.state.location.pathname).toBe('/profile');expect(screen.getByRole('heading', { name: 'My Profile' })).toBeTruthy();expect(screen.getByText('@profile.user')).toBeTruthy();expect(screen.getByText('Member since November 2026')).toBeTruthy();expect(fetchMock).toHaveBeenCalledWith('/api/auth/me', expect.objectContaining({ headers: expect.objectContaining({ Authorization: 'Bearer initial-token' }) }))
 expect(screen.queryByRole('combobox')).toBeNull();expect(screen.queryByLabelText('Full Name')).toBeNull()
})
it('rejects anonymous profile access', () => { renderRoute('/profile');expect(screen.getByRole('heading', { name: 'Sign in to BrewSkill' })).toBeTruthy() })
it('updates only permitted fields and synchronizes the header without a reload', async () => {
 await openProfile();fireEvent.click(screen.getByRole('button', { name: 'Edit Profile' }));fireEvent.change(screen.getByLabelText(/^Full Name/), { target: { value: 'Võ Nguyễn Ngọc Bích' } });fireEvent.click(screen.getByRole('button', { name: 'Save Changes' }))
 expect(await screen.findByText('Your profile has been updated.')).toBeTruthy();expect(screen.getByLabelText('Account menu').textContent).toContain('Võ Nguyễn Ngọc Bích');expect(screen.getAllByText('profile@example.test').length).toBeGreaterThan(0)
 const request = fetchMock.mock.calls.find(([, options]) => options.method === 'PATCH');expect(JSON.parse(request[1].body)).toEqual({ fullName: 'Võ Nguyễn Ngọc Bích' })
})
it('Cancel discards drafts without sending an update', async () => {
 await openProfile();fireEvent.click(screen.getByRole('button', { name: 'Edit Profile' }));fireEvent.change(screen.getByLabelText(/^Full Name/), { target: { value: 'Unsaved' } });fireEvent.click(screen.getByRole('button', { name: 'Cancel' }));expect(fetchMock.mock.calls.some(([, options]) => options.method === 'PATCH')).toBe(false);fireEvent.click(screen.getByRole('button', { name: 'Edit Profile' }));expect(screen.getByLabelText(/^Full Name/).value).toBe('Original Name')
})
it('keeps unsaved input after a save failure and validates required name', async () => {
 await openProfile();fireEvent.click(screen.getByRole('button', { name: 'Edit Profile' }));fireEvent.change(screen.getByLabelText(/^Full Name/), { target: { value: '' } });fireEvent.click(screen.getByRole('button', { name: 'Save Changes' }));expect(screen.getByText('Enter your full name (up to 200 characters).')).toBeTruthy()
 fireEvent.change(screen.getByLabelText(/^Full Name/), { target: { value: 'Retained Draft' } });failSave = true;fireEvent.click(screen.getByRole('button', { name: 'Save Changes' }));expect(await screen.findByText('Your profile could not be saved. Please try again.')).toBeTruthy();expect(screen.getByLabelText(/^Full Name/).value).toBe('Retained Draft');expect(screen.queryByText('Your profile has been updated.')).toBeNull()
})
it('shows a recoverable profile-loading error and does not claim success', async () => {
 failLoad = true;await openProfile();expect((await screen.findByRole('alert')).textContent).toContain('not reachable');expect(screen.queryByText('Your profile has been updated.')).toBeNull()
})
it('shows actual Google-only credential information without a password form or fabricated date', async () => {
 current = { ...current, username: null, signInMethods: ['GOOGLE'], createdAt: null };await openProfile();expect(screen.getByText('Google manages your sign-in credential. This account has no local password to change.')).toBeTruthy();expect(screen.queryByLabelText(/^Current Password/)).toBeNull();expect(screen.getByText('Member since Not recorded')).toBeTruthy()
})
it('validates password confirmation then clears sign-in after a successful password change', async () => {
 await openProfile();fireEvent.change(screen.getByLabelText(/^Current Password/), { target: { value: 'old-password' } });fireEvent.change(screen.getByLabelText(/^New Password/), { target: { value: 'new-password' } });fireEvent.change(screen.getByLabelText(/^Confirm New Password/), { target: { value: 'different' } });fireEvent.click(screen.getByRole('button', { name: 'Change Password' }));expect(screen.getByText('Passwords must match.')).toBeTruthy()
 fireEvent.change(screen.getByLabelText(/^Confirm New Password/), { target: { value: 'new-password' } });fireEvent.click(screen.getByRole('button', { name: 'Change Password' }));expect(await screen.findByText('Password changed. Please sign in with your new password.')).toBeTruthy();expect(screen.queryByLabelText('Account menu')).toBeNull()
})
it('validates avatar input then uploads and removes through authorized transport', async () => {
 await openProfile();fireEvent.click(screen.getByRole('button', { name: 'Upload Avatar' }));expect(await screen.findByText('Choose a JPEG, PNG or WebP image up to 2 MB.')).toBeTruthy()
 const file = new File(['synthetic'], 'avatar.png', { type: 'image/png' });fireEvent.change(screen.getByLabelText('Choose avatar image'), { target: { files: [file] } });fireEvent.click(screen.getByRole('button', { name: 'Upload Avatar' }));expect(await screen.findByText('Your avatar has been updated.')).toBeTruthy();expect(fetchMock.mock.calls.some(([, options]) => options.method === 'PUT' && options.body === file)).toBe(true)
 fireEvent.click(screen.getByRole('button', { name: 'Remove Uploaded Avatar' }));expect(await screen.findByText('Your uploaded avatar has been removed.')).toBeTruthy()
})
it('falls back to initials when a provider image fails', async () => {
 current = { ...current, avatarUrl: 'https://lh3.googleusercontent.com/synthetic' };await openProfile();for (const image of screen.getAllByAltText("Original Name's avatar")) fireEvent.error(image);expect(screen.getAllByLabelText('Original Name initials').length).toBeGreaterThan(0)
})
it('dismisses the shared account disclosure on Escape and outside click', async () => {
 await signIn();const summary = screen.getByLabelText('Account menu')
 // Commit the routed menu's effects before dispatching document-level interactions.
 await act(async () => { fireEvent.click(summary) })
 expect(summary.closest('details').open).toBe(true)
 fireEvent.keyDown(document, { key: 'Escape' });expect(summary.closest('details').open).toBe(false)
 fireEvent.click(summary);fireEvent.pointerDown(document.body);expect(summary.closest('details').open).toBe(false)
})
it('signs out from the one shared user menu', async () => {
 await signIn();fireEvent.click(screen.getByLabelText('Account menu'));fireEvent.click(screen.getByRole('button', { name: 'Sign Out' }));expect(await screen.findByRole('heading', { name: 'Sign in to BrewSkill' })).toBeTruthy();expect(localStorage.length + sessionStorage.length).toBe(0)
})

it('does not restore an old profile session when a save finishes after Sign Out', async () => {
 await openProfile()
 const original = fetchMock.getMockImplementation();let finishSave
 fetchMock.mockImplementation((url, options) => options.method === 'PATCH' ? new Promise(resolve => { finishSave = resolve }) : original(url, options))
 fireEvent.click(screen.getByRole('button', { name: 'Edit Profile' }));fireEvent.change(screen.getByLabelText(/^Full Name/), { target: { value: 'Late Update' } });fireEvent.click(screen.getByRole('button', { name: 'Save Changes' }))
 fireEvent.click(screen.getByLabelText('Account menu'));fireEvent.click(screen.getByRole('button', { name: 'Sign Out' }));await screen.findByRole('heading', { name: 'Sign in to BrewSkill' })
 await act(async () => { finishSave(response({ ...result, accessToken: 'late-token', user: { ...current, fullName: 'Late Update' } })) })
 expect(screen.queryByLabelText('Account menu')).toBeNull();expect(screen.getByRole('heading', { name: 'Sign in to BrewSkill' })).toBeTruthy()
})
