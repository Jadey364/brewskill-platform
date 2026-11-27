import { act, fireEvent, render, screen, waitFor, within } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { beforeEach, expect, it, vi } from 'vitest'
import { AuthContext } from '../auth/authContext.js'
import ModuleAccess from '../auth/ModuleAccess.jsx'
import UsersPage from './UsersPage.jsx'
import UserDetailsPage from './UserDetailsPage.jsx'

let request, rows
beforeEach(() => {
  rows = [{ id: 2, fullName: 'An Nguyen', email: null, username: 'an.user', role: 'BARISTA', status: 'ACTIVE', onboardingStatus: 'COMPLETED', createdAt: null, version: 0 }]
  request = vi.fn(async (path, options = {}) => {
    if (path === '/users/statistics') return { totalUsers: 57, activeUsers: 54, lockedUsers: 2 }
    if (path.startsWith('/users?')) return { items: structuredClone(rows), page: Number(new URLSearchParams(path.split('?')[1]).get('page')), size: 50, totalElements: 57, totalPages: 2 }
    if (path === '/users/2') return structuredClone(rows[0])
    if (/^\/users\/2\/(lock|unlock)$/.test(path) && options.method === 'POST') {
      rows[0].status = path.endsWith('/lock') ? 'LOCKED' : 'ACTIVE'; rows[0].version++
      return structuredClone(rows[0])
    }
    throw new Error('Unexpected test request')
  })
})
function show(role = 'ADMIN', path = '/workspace/admin/users') {
  return render(<MemoryRouter initialEntries={[path]}><AuthContext.Provider value={{ user: { userId: 1, activeRoles: [role] }, request }}><ModuleAccess roles={['ADMIN']}><UsersPage /></ModuleAccess></AuthContext.Provider></MemoryRouter>)
}
const button = name => screen.getByRole('button', { name })
async function ready() { await screen.findByRole('link', { name: 'View An Nguyen' }) }
function details(role = 'ADMIN') {
  return render(<MemoryRouter initialEntries={['/workspace/admin/users/2?role=BARISTA']}><AuthContext.Provider value={{ user: { userId: 1, activeRoles: [role] }, request }}><ModuleAccess roles={['ADMIN']}><Routes><Route path="/workspace/admin/users/:recordId" element={<UserDetailsPage />} /><Route path="/workspace/admin/users" element={<UsersPage />} /></Routes></ModuleAccess></AuthContext.Provider></MemoryRouter>)
}
it('renders API counts and nullable identity data without account editing controls', async () => {
  show(); expect(screen.getByRole('status').textContent).toContain('Loading user directory'); await ready()
  expect(screen.getByText('57')).toBeTruthy(); expect(screen.getByText('54')).toBeTruthy(); expect(screen.getByText('2')).toBeTruthy()
  expect(screen.getByText('Email not provided')).toBeTruthy()
  expect(screen.queryByRole('button', { name: /add user/i })).toBeNull()
  expect(screen.getByRole('link', { name: 'View An Nguyen' }).getAttribute('href')).toContain('/users/2')
})
it.each(['MANAGER', 'TRAINER', 'BARISTA'])('denies %s without issuing UC-08 requests', role => {
  show(role); expect(screen.getByRole('heading', { name: 'Access denied' })).toBeTruthy(); expect(request).not.toHaveBeenCalled()
})
it('applies combined search and filters, resets page and supports pagination/reset', async () => {
  show('ADMIN', '/workspace/admin/users?page=1'); await ready()
  fireEvent.change(screen.getByLabelText('Search users'), { target: { value: ' Nguyen ' } })
  fireEvent.change(screen.getByLabelText('Role'), { target: { value: 'BARISTA' } })
  fireEvent.change(screen.getByLabelText('Account status'), { target: { value: 'ACTIVE' } })
  fireEvent.click(button('Apply filters')); await ready()
  await waitFor(() => expect(request).toHaveBeenCalledWith('/users?page=0&size=50&search=Nguyen&role=BARISTA&status=ACTIVE', { cache: 'no-store' }))
  fireEvent.click(button('Next page'))
  await waitFor(() => expect(request).toHaveBeenCalledWith('/users?page=1&size=50&search=Nguyen&role=BARISTA&status=ACTIVE', { cache: 'no-store' }))
  await ready(); expect(button('Next page').disabled).toBe(true)
  fireEvent.click(button('Reset filters')); await ready()
  expect(screen.getByLabelText('Search users').value).toBe('')
  expect(screen.getByLabelText('Role').value).toBe('')
})
it('distinguishes empty directory from no matches and renders unassigned roles', async () => {
  rows = []; const view = show(); await screen.findByText('No registered users'); view.unmount()
  const filtered = show('ADMIN', '/workspace/admin/users?search=missing'); await screen.findByText('No matching users'); filtered.unmount()
  rows = [{ id: 3, fullName: 'New Account', role: null, status: 'ACTIVE' }]; show(); await screen.findByText('Not assigned')
})
it('shows load failure and retries without displaying fabricated counts', async () => {
  request.mockRejectedValueOnce(new Error('Service unavailable.')); show()
  expect((await screen.findByRole('alert')).textContent).toContain('Service unavailable.')
  expect(screen.queryByText('57')).toBeNull()
  fireEvent.click(button('Retry loading users')); await ready()
})
it('resets draft filters even before they have been applied', async () => {
  show(); await ready()
  fireEvent.change(screen.getByLabelText('Search users'), { target: { value: 'Unsubmitted draft' } })
  fireEvent.change(screen.getByLabelText('Role'), { target: { value: 'TRAINER' } })
  fireEvent.click(button('Reset filters')); await ready()
  expect(screen.getByLabelText('Search users').value).toBe('')
  expect(screen.getByLabelText('Role').value).toBe('')
})
it('ignores late directory responses after changing filters', async () => {
  let resolveFirst
  request.mockImplementationOnce(() => new Promise(resolve => { resolveFirst = resolve }))
  show(); fireEvent.click(button('Reset filters')); await ready()
  await act(async () => { resolveFirst({ items: [], totalElements: 0, totalPages: 0 }) })
  expect(screen.getByRole('link', { name: 'View An Nguyen' })).toBeTruthy()
})
it('shows safe read-only details and returns to the directory with filters', async () => {
  details(); await screen.findByRole('heading', { name: 'Account Information' })
  expect(screen.getAllByText('Not provided')).toHaveLength(1)
  expect(screen.getByText('Not recorded')).toBeTruthy()
  expect(screen.queryByText('Last Login')).toBeNull()
  expect(screen.queryByRole('textbox')).toBeNull()
  fireEvent.click(button('Back')); await ready()
  expect(screen.getByLabelText('Role').value).toBe('BARISTA')
})
it('handles detail failures with retry and denies non-Admin details', async () => {
  request.mockRejectedValueOnce(new Error('The user account was not found.'))
  const view = details(); expect((await screen.findByRole('alert')).textContent).toContain('not found')
  fireEvent.click(button('Retry loading account')); await screen.findByRole('heading', { name: 'Account Information' })
  view.unmount(); request.mockClear(); details('MANAGER')
  expect(screen.getByRole('heading', { name: 'Access denied' })).toBeTruthy(); expect(request).not.toHaveBeenCalled()
})
it('requires confirmation, cancels without a request, locks and unlocks with current versions', async () => {
  details(); await screen.findByRole('heading', { name: 'Account Actions' })
  fireEvent.click(button('Lock Account')); fireEvent.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Cancel' }))
  expect(request.mock.calls.some(([, options]) => options?.method === 'POST')).toBe(false)
  fireEvent.click(button('Lock Account')); fireEvent.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Lock Account' }))
  await screen.findByText(/Account locked successfully/); await screen.findByRole('button', { name: 'Unlock Account' })
  expect(request).toHaveBeenCalledWith('/users/2/lock', expect.objectContaining({ method: 'POST', body: '{"version":0}' }))
  fireEvent.click(button('Unlock Account')); expect(screen.getByRole('dialog').textContent).toContain('Manager approval requirements still apply')
  fireEvent.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Unlock Account' }))
  await screen.findByText(/Account unlocked successfully/); await screen.findByRole('button', { name: 'Lock Account' })
  expect(request).toHaveBeenCalledWith('/users/2/unlock', expect.objectContaining({ body: '{"version":1}' }))
})
it('disables self-lock and inactive account actions', async () => {
  rows[0].id = 1
  const own = details(); await screen.findByRole('heading', { name: 'Account Actions' }); expect(button('Lock Account').disabled).toBe(true); own.unmount()
  rows[0].id = 2; rows[0].status = 'INACTIVE'
  details(); await screen.findByRole('heading', { name: 'Account Actions' }); expect(button('Lock Account').disabled).toBe(true)
  expect(screen.getByText('Inactive accounts cannot be locked or unlocked here.')).toBeTruthy()
})
it('blocks duplicate submissions and closing while pending, then reports mutation failure', async () => {
  details(); await screen.findByRole('heading', { name: 'Account Actions' })
  let rejectWrite
  request.mockImplementationOnce(() => new Promise((resolve, reject) => { rejectWrite = reject }))
  fireEvent.click(button('Lock Account'))
  const dialog = within(screen.getByRole('dialog')); const confirm = dialog.getByRole('button', { name: 'Lock Account' })
  fireEvent.click(confirm); fireEvent.click(confirm)
  expect(confirm.disabled).toBe(true); expect(dialog.getByRole('button', { name: 'Cancel' }).disabled).toBe(true)
  fireEvent(screen.getByRole('dialog'), new Event('cancel', { bubbles: false, cancelable: true })); expect(screen.getByRole('dialog')).toBeTruthy()
  await act(async () => rejectWrite(new Error('Network unavailable.')))
  expect(screen.getByRole('alert').textContent).toContain('Network unavailable.')
  expect(request.mock.calls.filter(([, options]) => options?.method === 'POST')).toHaveLength(1)
})
it('requires reload after a conflict and preserves success when the refresh fails', async () => {
  details(); await screen.findByRole('heading', { name: 'Account Actions' })
  request.mockRejectedValueOnce(Object.assign(new Error('The account has changed.'), { status: 409 }))
  fireEvent.click(button('Lock Account')); fireEvent.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Lock Account' }))
  await screen.findByRole('alert')
  expect(within(screen.getByRole('dialog')).getByRole('button', { name: 'Lock Account' }).disabled).toBe(true)
  fireEvent.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Reload account' }))
  await screen.findByRole('heading', { name: 'Account Actions' })
  request.mockResolvedValueOnce({ ...rows[0], status: 'LOCKED', version: 1 }).mockRejectedValueOnce(new Error('Refresh unavailable.'))
  fireEvent.click(button('Lock Account')); fireEvent.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Lock Account' }))
  await screen.findByText(/Account locked successfully/)
  expect((await screen.findByRole('alert')).textContent).toContain('Refresh unavailable.')
  expect(screen.queryByRole('dialog')).toBeNull()
})
