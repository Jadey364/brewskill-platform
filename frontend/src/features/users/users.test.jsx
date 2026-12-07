import { act, fireEvent, render, screen, waitFor, within } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { beforeEach, expect, it, vi } from 'vitest'
import { AuthContext } from '../auth/authContext.js'
import ModuleAccess from '../auth/ModuleAccess.jsx'
import UsersPage from './UsersPage.jsx'
import UserDetailsPage from './UserDetailsPage.jsx'

let request, rows
beforeEach(() => {
  rows = [{ id: 2, fullName: 'An Nguyen', email: null, username: 'an.user', role: 'BARISTA', status: 'ACTIVE', onboardingStatus: 'COMPLETED', createdAt: null, signInMethods: ['PASSWORD'], lastLoginAt: null, version: 0 }]
  request = vi.fn(async (path, options = {}) => {
    if (path.startsWith('/users/audit-logs?')) return { items: [], totalElements: 0, totalPages: 0 }
    if (path === '/users/statistics') return { totalUsers: 57, activeUsers: 54, lockedUsers: 2, inactiveUsers: 1, usersByRole: { ADMIN: 1, BARISTA: 56 } }
    if (path.startsWith('/users?')) return { items: structuredClone(rows), page: Number(new URLSearchParams(path.split('?')[1]).get('page')), size: 50, totalElements: 57, totalPages: 2 }
    if (path === '/users/2') return structuredClone(rows[0])
    if (/^\/users\/2\/(lock|unlock|deactivate|reactivate|role)$/.test(path) && options.method === 'POST') {
      const action = path.split('/').at(-1)
      if (action === 'role') rows[0].role = JSON.parse(options.body).role
      else rows[0].status = action === 'lock' ? 'LOCKED' : action === 'deactivate' ? 'INACTIVE' : 'ACTIVE'
      rows[0].version++
      return structuredClone(rows[0])
    }
    throw new Error('Unexpected test request')
  })
})
function show(role = 'ADMIN', path = '/workspace/admin/users') {
  return render(<MemoryRouter initialEntries={[path]}><AuthContext.Provider value={{ user: { userId: 1, activeRoles: [role] }, request }}><ModuleAccess roles={['ADMIN']}><UsersPage /></ModuleAccess></AuthContext.Provider></MemoryRouter>)
}
function nextRequest(matches, handler) {
  const base = request.getMockImplementation(); let pending = true
  request.mockImplementation((path, options) => {
    if (pending && matches(path, options)) { pending = false; return handler(path, options) }
    return base(path, options)
  })
}
const nextMutation = handler => nextRequest((path, options) => options?.method === 'POST', handler)
const button = name => screen.getByRole('button', { name })
async function ready() { await screen.findByRole('link', { name: 'View An Nguyen (@an.user)' }) }
function details(role = 'ADMIN') {
  return render(<MemoryRouter initialEntries={['/workspace/admin/users/2?role=BARISTA']}><AuthContext.Provider value={{ user: { userId: 1, activeRoles: [role] }, request }}><ModuleAccess roles={['ADMIN']}><Routes><Route path="/workspace/admin/users/:recordId" element={<UserDetailsPage />} /><Route path="/workspace/admin/users" element={<UsersPage />} /></Routes></ModuleAccess></AuthContext.Provider></MemoryRouter>)
}
it('renders API counts and nullable identity data without account editing controls', async () => {
  show(); expect(screen.getByRole('status').textContent).toContain('Loading user directory'); await ready()
  expect(screen.getByText('57')).toBeTruthy(); expect(screen.getByText('54')).toBeTruthy(); expect(screen.getByText('2')).toBeTruthy()
  expect(screen.queryByText('Email not provided')).toBeNull()
  expect(screen.getByText('@an.user')).toBeTruthy()
  expect(screen.queryByRole('button', { name: /add user/i })).toBeNull()
  expect(screen.getByRole('link', { name: 'View An Nguyen (@an.user)' }).getAttribute('href')).toContain('/users/2')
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
  expect(screen.getByRole('link', { name: 'View An Nguyen (@an.user)' })).toBeTruthy()
})
it('shows safe read-only details and returns to the directory with filters', async () => {
  details(); await screen.findByRole('heading', { name: 'Account Information' })
  expect(screen.getAllByText('Not provided')).toHaveLength(1)
  expect(screen.getAllByText('Not recorded').length).toBeGreaterThan(0)
  expect(screen.queryByText('Last Login')).toBeNull()
  expect(screen.queryByLabelText('Full name')).toBeNull()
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
  fireEvent.click(button('Lock Account')); fireEvent.change(screen.getByLabelText(/Administrative reason/), { target: { value: 'Access review' } }); fireEvent.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Lock Account' }))
  await screen.findByText(/Account locked successfully/); await screen.findByRole('button', { name: 'Unlock Account' })
  expect(request).toHaveBeenCalledWith('/users/2/lock', expect.objectContaining({ method: 'POST', body: '{"version":0,"reason":"Access review"}' }))
  fireEvent.click(button('Unlock Account')); expect(screen.getByRole('dialog').textContent).toContain('Manager approval requirements still apply')
  fireEvent.change(screen.getByLabelText(/Administrative reason/), { target: { value: 'Access review' } }); fireEvent.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Unlock Account' }))
  await screen.findByText(/Account unlocked successfully/); await screen.findByRole('button', { name: 'Lock Account' })
  expect(request).toHaveBeenCalledWith('/users/2/unlock', expect.objectContaining({ body: '{"version":1,"reason":"Access review"}' }))
})
it('disables self-lock and inactive account actions', async () => {
  rows[0].id = 1
  const own = details(); await screen.findByRole('heading', { name: 'Account Actions' }); expect(button('Lock Account').disabled).toBe(true); own.unmount()
  rows[0].id = 2; rows[0].status = 'INACTIVE'
  details(); await screen.findByRole('heading', { name: 'Account Actions' }); expect(button('Lock Account').disabled).toBe(true)
  expect(button('Reactivate Account').disabled).toBe(false)
})
it('blocks duplicate submissions and closing while pending, then reports mutation failure', async () => {
  details(); await screen.findByRole('heading', { name: 'Account Actions' })
  let rejectWrite
  nextMutation(() => new Promise((resolve, reject) => { rejectWrite = reject }))
  fireEvent.click(button('Lock Account'))
  const dialog = within(screen.getByRole('dialog')); const confirm = dialog.getByRole('button', { name: 'Lock Account' })
  fireEvent.change(screen.getByLabelText(/Administrative reason/), { target: { value: 'Access review' } })
  fireEvent.click(confirm); fireEvent.click(confirm)
  expect(confirm.disabled).toBe(true); expect(dialog.getByRole('button', { name: 'Cancel' }).disabled).toBe(true)
  fireEvent(screen.getByRole('dialog'), new Event('cancel', { bubbles: false, cancelable: true })); expect(screen.getByRole('dialog')).toBeTruthy()
  await act(async () => rejectWrite(new Error('Network unavailable.')))
  expect((await screen.findByRole('alert')).textContent).toContain('Network unavailable.')
  expect(request.mock.calls.filter(([, options]) => options?.method === 'POST')).toHaveLength(1)
})
it('requires reload after a conflict and preserves success when the refresh fails', async () => {
  details(); await screen.findByRole('heading', { name: 'Account Actions' })
  nextMutation(() => Promise.reject(Object.assign(new Error('The account has changed.'), { status: 409 })))
  fireEvent.click(button('Lock Account')); fireEvent.change(screen.getByLabelText(/Administrative reason/), { target: { value: 'Access review' } }); fireEvent.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Lock Account' }))
  await screen.findByRole('alert')
  expect(within(screen.getByRole('dialog')).getByRole('button', { name: 'Lock Account' }).disabled).toBe(true)
  fireEvent.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Reload account' }))
  await screen.findByRole('heading', { name: 'Account Actions' })
  nextMutation(() => Promise.resolve({ ...rows[0], status: 'LOCKED', version: 1 })); nextRequest(path => path === '/users/2', () => Promise.reject(new Error('Refresh unavailable.')))
  fireEvent.click(button('Lock Account')); fireEvent.change(screen.getByLabelText(/Administrative reason/), { target: { value: 'Access review' } }); fireEvent.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Lock Account' }))
  await screen.findByText(/Account locked successfully/)
  expect((await screen.findByRole('alert')).textContent).toContain('Refresh unavailable.')
  expect(screen.queryByRole('dialog')).toBeNull()
})

it('sends allowlisted sorting and preserves it in pagination and reset', async () => {
  show(); await ready()
  fireEvent.change(screen.getByLabelText('Sort users'), { target: { value: 'fullName:desc' } })
  fireEvent.click(button('Apply filters')); await ready()
  await waitFor(() => expect(request).toHaveBeenCalledWith(expect.stringContaining('sort=fullName%3Adesc'), expect.anything()))
  fireEvent.click(button('Next page')); await ready()
  expect(screen.getByLabelText('Sort users').value).toBe('fullName:desc')
  fireEvent.click(button('Reset filters')); await ready()
  expect(screen.getByLabelText('Sort users').value).toBe('id:asc')
})
it('requires a reason before account deactivation and supports reactivation', async () => {
  details(); await screen.findByRole('heading', { name: 'Account Actions' })
  fireEvent.click(button('Deactivate Account'))
  const dialog = within(screen.getByRole('dialog'))
  expect(dialog.getByRole('button', { name: 'Deactivate Account' }).disabled).toBe(true)
  fireEvent.change(screen.getByLabelText(/Administrative reason/), { target: { value: 'Access review' } })
  fireEvent.click(dialog.getByRole('button', { name: 'Deactivate Account' }))
  await screen.findByText(/Account deactivated successfully/); await screen.findByRole('button', { name: 'Reactivate Account' })
  expect(button('Lock Account').disabled).toBe(true)
  fireEvent.click(button('Reactivate Account'))
  fireEvent.change(screen.getByLabelText(/Administrative reason/), { target: { value: 'Access review' } })
  fireEvent.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Reactivate Account' }))
  await screen.findByText(/Account reactivated successfully/)
})
it('changes to a permitted role with an explicit reason and current version', async () => {
  details(); await screen.findByRole('heading', { name: 'Account Actions' })
  fireEvent.click(button('Change Role'))
  expect(screen.getByLabelText('New role').value).toBe('TRAINER')
  expect(within(screen.getByLabelText('New role')).queryByText('ADMIN')).toBeNull()
  expect(within(screen.getByLabelText('New role')).queryByText('MANAGER')).toBeNull()
  fireEvent.change(screen.getByLabelText(/Administrative reason/), { target: { value: 'Trainer appointment' } })
  fireEvent.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Change Role' }))
  await screen.findByText(/Role changed successfully/)
  expect(request).toHaveBeenCalledWith('/users/2/role', expect.objectContaining({ body: '{"version":0,"reason":"Trainer appointment","role":"TRAINER"}' }))
})
it('protects ADMIN targets in the UI and displays known login/authentication information', async () => {
  rows[0].role = 'ADMIN'; rows[0].signInMethods = ['PASSWORD', 'GOOGLE']; rows[0].lastLoginAt = '2026-12-07T01:00:00Z'
  details(); await screen.findByRole('heading', { name: 'Account Actions' })
  expect(button('Lock Account').disabled).toBe(true); expect(button('Deactivate Account').disabled).toBe(true); expect(button('Change Role').disabled).toBe(true)
  expect(screen.getByText('PASSWORD, GOOGLE')).toBeTruthy()
  await screen.findByText('No recorded administrative activity')
})
