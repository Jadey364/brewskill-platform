import { act, fireEvent, render, screen, waitFor, within } from '@testing-library/react'
import { MemoryRouter, Routes, Route } from 'react-router-dom'
import { beforeEach, expect, it, vi } from 'vitest'
import { AuthContext } from '../auth/authContext.js'
import TrainingProgramCreatePage from './TrainingProgramCreatePage.jsx'
import TrainingProgramDetailsPage from './TrainingProgramDetailsPage.jsx'
import TrainingProgramsPage from './TrainingProgramsPage.jsx'
import { ApiError } from '../../shared/api/httpClient.js'

let request, baristas, groups, post, roles, lastCreated
beforeEach(() => {
  roles = 'TRAINER'; lastCreated = null
  groups = [{ id: 1, name: 'Espresso Preparation' }, { id: 2, name: 'Milk Skills' }]
  baristas = [{ id: 21, fullName: 'Barista A', email: null }, { id: 22, fullName: 'Barista B', email: 'barista@example.com' }]
  post = vi.fn(async input => ({ id: 100, name: 'API Saved Espresso', description: '', status: 'ACTIVE', version: 0, canEdit: true, canReassignTrainer: roles === 'MANAGER', createdAt: '2026-12-03T00:00:00Z', updatedAt: '2026-12-03T00:00:00Z', targetDate: input.targetDate, createdBy: { id: roles === 'MANAGER' ? 6 : 5, fullName: 'Creator' }, assignedTrainer: { id: input.assignedTrainerId, fullName: 'Trainer A' }, competencyCount: input.skillIds.length, assignedBaristaCount: input.baristaIds.length, skills: input.skillIds.map((skillId, index) => ({ linkId: index + 1, skillId, groupId: 1, groupName: 'Espresso', name: 'Dosing', referenced: false })), baristas: input.baristaIds.map((userId, index) => ({ enrollmentId: index + 1, userId, fullName: 'Barista A', email: null, assignedAt: '2026-12-03T00:00:00Z', available: true, referenced: false })) }))
  request = vi.fn(async (path, options = {}) => {
    if (path === '/competency/groups') return structuredClone(groups)
    if (path === '/competency/groups/1/skills') return [{ id: 10, groupId: 1, name: 'Dosing' }, { id: 11, groupId: 1, name: 'Grinding' }]
    if (path === '/competency/groups/2/skills') return [{ id: 12, groupId: 2, name: 'Microfoam' }]
    if (path === '/training-programs' && options.method === 'POST') { lastCreated = await post(JSON.parse(options.body)); return lastCreated }
    if (path === '/training-programs/100') return structuredClone(lastCreated)
    if (path.startsWith('/training-programs?')) return { items: [], page: 0, size: 50, totalElements: 0, totalPages: 0 }
    if (path.startsWith('/training-programs/assignment-options/')) {
      const url = new URL('http://test' + path), page = Number(url.searchParams.get('page')), size = Number(url.searchParams.get('size'))
      const rows = (url.pathname.endsWith('trainers') ? [{ id: 5, fullName: 'Trainer A', email: null }] : baristas).filter(item => `${item.fullName} ${item.email ?? ''}`.toLowerCase().includes((url.searchParams.get('search') ?? '').toLowerCase()))
      return { items: rows.slice(page * size, (page + 1) * size), page, size, totalElements: rows.length, totalPages: Math.ceil(rows.length / size) }
    }
    throw new Error('Unexpected test request')
  })
})
function show(role = 'TRAINER') {
  roles = role
  return render(<MemoryRouter initialEntries={[`/workspace/${role.toLowerCase()}/training/programs/new`]}><AuthContext.Provider value={{ user: { userId: role === 'MANAGER' ? 6 : 5, fullName: role === 'MANAGER' ? 'Manager A' : 'Trainer A', activeRoles: [role] }, request }}><Routes><Route path="/workspace/:role/training/programs/new" element={<TrainingProgramCreatePage />} /><Route path="/workspace/:role/training/programs/:recordId" element={<TrainingProgramDetailsPage />} /><Route path="/workspace/:role/training/programs" element={<TrainingProgramsPage />} /></Routes></AuthContext.Provider></MemoryRouter>)
}
const button = name => screen.getByRole('button', { name })
const fill = (label, value) => fireEvent.change(screen.getByLabelText(label), { target: { value } })
async function ready() { await screen.findByLabelText('Dosing') }
async function selectBarista(name = 'Barista A') {
  fireEvent.click(button('Assign Baristas'))
  const dialog = await screen.findByRole('dialog', { name: 'Assign Baristas' })
  fireEvent.click(await within(dialog).findByLabelText(name))
  fireEvent.click(within(dialog).getByRole('button', { name: 'Confirm selection' }))
}
async function validForm() { fill(/^Start Date/, '1999-12-31'); fill(/^Program Name/, 'Draft Espresso'); fill(/^Target Completion Date/, '2000-01-01'); fireEvent.click(screen.getByLabelText('Dosing')); await selectBarista() }

it.each(['BARISTA', 'ADMIN'])('denies %s without fetching management data', role => {
  show(role); expect(screen.getByRole('heading', { name: 'Access denied' })).toBeTruthy(); expect(request).not.toHaveBeenCalled()
})
it('renders Trainer self-assignment and grouped searchable stable-ID competencies', async () => {
  show(); await ready()
  expect(screen.getByLabelText(/^Responsible Trainer/).value).toBe('Trainer A')
  expect(screen.queryByLabelText('Search Trainers')).toBeNull()
  fireEvent.click(screen.getByLabelText('Dosing')); fill('Search competencies', 'Milk')
  expect(screen.queryByLabelText('Dosing')).toBeNull(); fireEvent.click(screen.getByLabelText('Microfoam'))
  expect(screen.getByText('2 competencies selected')).toBeTruthy(); fill('Search competencies', '')
  expect(screen.getByLabelText('Dosing').checked).toBe(true)
  expect(request.mock.calls.some(([path]) => path.includes('/trainers'))).toBe(false)
})
it('Manager selects an eligible Trainer and sends the exact complete create payload', async () => {
  show('MANAGER'); await ready(); await screen.findByRole('option', { name: 'Trainer A' })
  fireEvent.change(screen.getByLabelText(/^Responsible Trainer/), { target: { value: '5' } })
  await validForm(); fireEvent.click(button('Publish Program')); if (screen.queryByRole('button', { name: 'Confirm Publication' })) fireEvent.click(button('Confirm Publication'))
  await screen.findByText('Training program created successfully.')
  expect(post).toHaveBeenCalledExactlyOnceWith({ name: 'Draft Espresso', description: '', targetDate: '2000-01-01', startDate: '1999-12-31', assignedTrainerId: 5, skillIds: [10], baristaIds: [21] })
  expect(await screen.findByRole('heading', { name: 'API Saved Espresso' })).toBeTruthy()
  expect(screen.getByRole('link', { name: 'Back', exact: true }).getAttribute('href')).toBe('/workspace/manager/training/programs')
  expect(request).toHaveBeenCalledWith('/training-programs/100', { cache: 'no-store' })
  expect(screen.queryByRole('form', { name: 'Training program form' })).toBeNull()
  expect(screen.queryByRole('link', { name: /Details/ })).toBeNull()
})
it('shows exact required messages and makes no premature enrollment write', async () => {
  show(); await ready(); fireEvent.click(button('Publish Program')); if (screen.queryByRole('button', { name: 'Confirm Publication' })) fireEvent.click(button('Confirm Publication'))
  for (const text of ['Program Name is required.', 'A training program must have at least one competency linked.', 'Please assign at least one Barista.']) expect(screen.getByText(text)).toBeTruthy()
  expect(post).not.toHaveBeenCalled()
  expect(screen.getByLabelText(/^Program Name/).getAttribute('aria-invalid')).toBe('true')
})
it('discards superseded Barista searches and preserves selection through explicit retry', async () => {
  const original = request.getMockImplementation()
  let release, failed = false
  const delayed = new Promise(resolve => { release = resolve })
  request.mockImplementation((path, options) => {
    if (path.startsWith('/training-programs/assignment-options/baristas?')) {
      const search = new URL('http://test' + path).searchParams.get('search')
      if (search === 'Delayed') return delayed
      if (search === 'Retry') {
        if (!failed) { failed = true; return Promise.reject(new ApiError('Search unavailable.', { status: 500 })) }
        return Promise.resolve({ items: [baristas[1]], page: 0, size: 50, totalElements: 1, totalPages: 1 })
      }
    }
    return original(path, options)
  })
  show(); await ready(); fireEvent.click(button('Assign Baristas'))
  await screen.findByLabelText('Barista A')
  fill('Search Baristas', 'Delayed')
  await waitFor(() => expect(request.mock.calls.some(([path]) => path.endsWith('search=Delayed'))).toBe(true))
  fill('Search Baristas', 'Barista B'); fireEvent.click(await screen.findByLabelText('Barista B'))
  await act(async () => release({ items: [baristas[0]], page: 0, size: 50, totalElements: 1, totalPages: 1 }))
  expect(screen.queryByLabelText('Barista A')).toBeNull()
  expect(screen.getByLabelText('Barista B').checked).toBe(true)
  fill('Search Baristas', 'Retry'); await screen.findByText('Search unavailable.')
  fireEvent.click(button('Retry Barista search'))
  expect((await screen.findByLabelText('Barista B')).checked).toBe(true)
  fireEvent.click(button('Confirm selection'))
  expect(screen.getByText('1 Baristas assigned')).toBeTruthy()
})
it('Dialog cancel discards its draft; confirmed selections may be removed without saving', async () => {
  show(); await ready(); fireEvent.click(button('Assign Baristas'))
  fireEvent.click(await screen.findByLabelText('Barista A')); fireEvent.click(button('Cancel selection'))
  expect(screen.getByText('0 Baristas assigned')).toBeTruthy()
  fireEvent.click(button('Assign Baristas')); expect((await screen.findByLabelText('Barista A')).checked).toBe(false)
  fireEvent.click(screen.getByLabelText('Barista B')); fireEvent.click(button('Confirm selection'))
  expect(screen.getByText('1 Baristas assigned')).toBeTruthy(); fireEvent.click(button('Remove Barista B'))
  expect(screen.getByText('0 Baristas assigned')).toBeTruthy(); expect(post).not.toHaveBeenCalled()
})
it('preserves Barista selections across pages and searches', async () => {
  baristas = Array.from({ length: 51 }, (_, index) => ({ id: 21 + index, fullName: index === 0 ? 'Barista A' : index === 50 ? 'Barista Z' : `Barista ${index}`, email: null }))
  show(); await ready(); fireEvent.click(button('Assign Baristas')); fireEvent.click(await screen.findByLabelText('Barista A'))
  fireEvent.click(button('Next Baristas')); fireEvent.click(await screen.findByLabelText('Barista Z'))
  fill('Search Baristas', 'Barista A'); await screen.findByLabelText('Barista A')
  expect(screen.getByLabelText('Barista A').checked).toBe(true); fireEvent.click(button('Confirm selection'))
  expect(screen.getByText('2 Baristas assigned')).toBeTruthy(); expect(post).not.toHaveBeenCalled()
})
it('prevents duplicate submission while pending and removes the completed form', async () => {
  let finish
  const response = post.getMockImplementation()
  post.mockImplementation(input => new Promise(resolve => { finish = async () => resolve(await response(input)) }))
  show(); await ready(); await validForm(); fireEvent.click(button('Publish Program')); if (screen.queryByRole('button', { name: 'Confirm Publication' })) fireEvent.click(button('Confirm Publication'))
  fireEvent.submit(screen.getByRole('form', { name: 'Training program form' }))
  expect(post).toHaveBeenCalledTimes(1); expect(button('Publish Program').disabled).toBe(true)
  await act(async () => { await finish() }); await screen.findByText('Training program created successfully.')
  expect(screen.queryByRole('button', { name: 'Publish Program' })).toBeNull()
})
it('preserves every draft selection after stale-reference/server errors', async () => {
  post.mockRejectedValue(new ApiError('A selected assignment is no longer eligible.', { status: 400, code: 'VALIDATION_ERROR' }))
  show(); await ready(); await validForm(); fireEvent.click(button('Publish Program')); if (screen.queryByRole('button', { name: 'Confirm Publication' })) fireEvent.click(button('Confirm Publication'))
  await screen.findByText('A selected assignment is no longer eligible.')
  expect(screen.getByLabelText(/^Program Name/).value).toBe('Draft Espresso')
  expect(screen.getByLabelText('Dosing').checked).toBe(true); expect(screen.getByText('1 Baristas assigned')).toBeTruthy()
})
it('warns about ambiguous network outcome and never retries POST automatically', async () => {
  post.mockRejectedValue(new ApiError('Connection lost.', { code: 'NETWORK_ERROR' }))
  show(); await ready(); await validForm(); fireEvent.click(button('Publish Program')); if (screen.queryByRole('button', { name: 'Confirm Publication' })) fireEvent.click(button('Confirm Publication'))
  await screen.findByText(/A program may already have been created/)
  expect(post).toHaveBeenCalledTimes(1); expect(screen.getByLabelText(/^Target Completion Date/).value).toBe('2000-01-01')
})
it('ignores an older Barista search response after a newer search completes', async () => {
  show(); await ready(); fireEvent.click(button('Assign Baristas')); await screen.findByLabelText('Barista A')
  const base = request.getMockImplementation(); let older, newer
  request.mockImplementation((path, options) => path.includes('search=old') ? new Promise(resolve => { older = resolve }) : path.includes('search=new') ? new Promise(resolve => { newer = resolve }) : base(path, options))
  fill('Search Baristas', 'old'); await waitFor(() => expect(older).toBeTruthy())
  fill('Search Baristas', 'new'); await waitFor(() => expect(newer).toBeTruthy())
  await act(async () => newer({ items: [baristas[1]], page: 0, size: 50, totalElements: 1, totalPages: 1 }))
  expect(screen.getByLabelText('Barista B')).toBeTruthy()
  await act(async () => older({ items: [baristas[0]], page: 0, size: 50, totalElements: 1, totalPages: 1 }))
  expect(screen.queryByLabelText('Barista A')).toBeNull()
})
it('shows actionable empty dictionary and candidate states', async () => {
  groups = []; baristas = []; show()
  await screen.findByText('No competency skills available')
  fireEvent.click(button('Assign Baristas')); await screen.findByText('No eligible Baristas found')
  expect(post).not.toHaveBeenCalled()
})
it('rejects unsafe dictionary IDs and preserves inputs while retrying options', async () => {
  groups = [{ id: Number.MAX_SAFE_INTEGER + 1, name: 'Unsafe' }]; show()
  fill(/^Program Name/, 'Preserved input')
  await screen.findByText('The server returned an unsafe record identifier.')
  groups = [{ id: 1, name: 'Espresso Preparation' }]; fireEvent.click(button('Retry competency options')); await ready()
  expect(screen.getByLabelText(/^Program Name/).value).toBe('Preserved input')
})

it('keeps the Manager draft when no eligible responsible Trainer exists', async () => {
  const original = request.getMockImplementation()
  request.mockImplementation((path, options) => path.includes('/assignment-options/trainers') ? Promise.resolve({ items: [], page: 0, size: 50, totalElements: 0, totalPages: 0 }) : original(path, options))
  show('MANAGER'); await ready(); await screen.findByText('No eligible Trainers found')
  await validForm(); fireEvent.click(button('Publish Program')); if (screen.queryByRole('button', { name: 'Confirm Publication' })) fireEvent.click(button('Confirm Publication'))
  expect(screen.getByText('Please select a responsible Trainer.')).toBeTruthy()
  expect(screen.getByLabelText(/^Program Name/).value).toBe('Draft Espresso')
  expect(post).not.toHaveBeenCalled()
})


it('retries a failed Details GET after successful Create without replaying POST', async () => {
  const original = request.getMockImplementation(); let failed = true
  request.mockImplementation((path, options) => path === '/training-programs/100' && failed ? Promise.reject(new ApiError('Details unavailable.', { status: 500 })) : original(path, options))
  show(); await ready(); await validForm(); fireEvent.click(button('Publish Program')); if (screen.queryByRole('button', { name: 'Confirm Publication' })) fireEvent.click(button('Confirm Publication'))
  await screen.findByText('Training program created successfully.'); await screen.findByText('Details unavailable.')
  expect(screen.queryByText('Program could not be confirmed')).toBeNull(); expect(post).toHaveBeenCalledTimes(1)
  failed = false; fireEvent.click(button('Retry')); await screen.findByRole('heading', { name: 'API Saved Espresso' })
  expect(post).toHaveBeenCalledTimes(1)
})
it('Create Cancel returns to the real list and ambiguous failure offers a separate list tab', async () => {
  post.mockRejectedValue(new ApiError('Connection lost.'))
  show(); await ready(); await validForm(); fireEvent.click(button('Publish Program')); if (screen.queryByRole('button', { name: 'Confirm Publication' })) fireEvent.click(button('Confirm Publication')); await screen.findByText(/A program may already/)
  expect(screen.getByRole('link', { name: 'Inspect Training Programs in a new tab' }).getAttribute('target')).toBe('_blank')
  expect(screen.getByLabelText(/^Program Name/).value).toBe('Draft Espresso')
  fireEvent.click(button('Cancel')); await screen.findByRole('heading', { name: 'Training Programs', exact: true })
  expect(request.mock.calls.some(([path]) => path.startsWith('/training-programs?'))).toBe(true)
  expect(post).toHaveBeenCalledTimes(1)
})
