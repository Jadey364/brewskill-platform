import { act, fireEvent, render, screen, waitFor, within } from '@testing-library/react'
import { MemoryRouter, Route, Routes, useNavigate } from 'react-router-dom'
import { beforeEach, expect, it, vi } from 'vitest'
import { AuthContext } from '../auth/authContext.js'
import { ApiError } from '../../shared/api/httpClient.js'
import TrainingProgramsEntryPage from './TrainingProgramsEntryPage.jsx'
import MyTrainingProgramsPage from './MyTrainingProgramsPage.jsx'
import MyTrainingProgramDetailsPage from './MyTrainingProgramDetailsPage.jsx'
import TrainingDeferredPage from './TrainingDeferredPage.jsx'
import TrainingProgramCreatePage from './TrainingProgramCreatePage.jsx'
import TrainingProgramEditPage from './TrainingProgramEditPage.jsx'

const time = '2026-12-03T01:00:00Z'
const summary = (id = 10, name = 'Espresso Foundations') => ({ id, name, description: 'Core preparation skills.', targetDate: '2026-12-20', status: 'ACTIVE', version: 2, competencyCount: 1, assignedBaristaCount: 1, assignedTrainer: { id: 5, fullName: 'Trainer A' }, canEdit: true })
const view = (id = 10, name) => ({ ...summary(id, name), createdBy: { id: 6, fullName: 'Manager A' }, createdAt: time, updatedAt: time, canReassignTrainer: false, skills: [{ linkId: 1, skillId: 2, groupId: 3, groupName: 'Espresso Preparation', name: 'Dosing', referenced: false }], baristas: [{ enrollmentId: 1, userId: 21, fullName: 'Unavailable Barista', email: null, assignedAt: time, available: false, referenced: false }] })
const mine = (id = 10) => ({ id, name: 'My Espresso', description: 'Your preparation program.', targetDate: '2026-12-20', status: 'ACTIVE', competencyCount: 1, assignedTrainer: { id: 5, fullName: 'Trainer A' }, assignment: { enrollmentId: 1, assignedAt: time } })
const myView = () => ({ ...mine(), skills: [{ skillId: 2, groupId: 3, groupName: 'Espresso Preparation', name: 'Dosing' }] })
const notice = (id, assignmentActive) => ({ id, programId: 10, programName: assignmentActive ? 'Current assignment' : 'Previous activation', targetDate: '2026-12-20', enrollmentActivationVersion: assignmentActive ? 1 : 0, assignedAt: time, assignmentActive })
const paged = (items, query, total = items.length) => ({ items, page: Number(query.page ?? 0), size: Number(query.size ?? 50), totalElements: total, totalPages: Math.ceil(total / Number(query.size ?? 50)) })
let request, rows
beforeEach(() => {
  rows = [summary()]
  request = vi.fn(async path => {
    const url = new URL('http://test' + path), query = Object.fromEntries(url.searchParams)
    if (url.pathname === '/competency/groups') return []
    if (url.pathname.startsWith('/training-programs/assignment-options/')) return paged([], query)
    if (url.pathname === '/training-programs') {
      const selected = rows.filter(row => row.name.toLowerCase().includes((query.search ?? '').toLowerCase()))
      return paged(selected.slice(Number(query.page) * Number(query.size), (Number(query.page) + 1) * Number(query.size)), query, selected.length)
    }
    if (/^\/training-programs\/[0-9]+$/.test(url.pathname)) return view(Number(url.pathname.split('/').at(-1)))
    if (url.pathname === '/training/my-programs') return paged([mine()], query)
    if (url.pathname === '/training/my-programs/10') return myView()
    if (url.pathname === '/training/assignment-notices') return paged([notice(2, true), notice(1, false)], query)
    throw new Error('Unexpected test request: ' + path)
  })
})
function Navigation() { const navigate = useNavigate(); return <button onClick={() => navigate('/workspace/trainer/training/programs/11')}>Another program</button> }
function show(path = '/workspace/trainer/training/programs', role = 'TRAINER', state) {
  return render(<MemoryRouter initialEntries={[{ pathname: path, state }]}><AuthContext.Provider value={{ user: { userId: role === 'BARISTA' ? 21 : 5, fullName: 'Trainer A', activeRoles: [role] }, request }}><Navigation /><Routes>
    <Route path="/workspace/:role/training/programs" element={<TrainingProgramsEntryPage />} />
    <Route path="/workspace/:role/training/programs/:recordId" element={<TrainingProgramsEntryPage pageKey="training-program-detail" />} />
    <Route path="/workspace/:role/training/programs/new" element={<TrainingProgramCreatePage />} />
    <Route path="/workspace/:role/training/assigned-programs" element={<MyTrainingProgramsPage />} />
    <Route path="/workspace/:role/training/assigned-programs/:recordId" element={<MyTrainingProgramDetailsPage />} />
    <Route path="/workspace/:role/training/assignments" element={<TrainingProgramsEntryPage pageKey="training-assignments" />} />
    <Route path="/workspace/:role/training/programs/:recordId/edit" element={<TrainingProgramEditPage />} />
    <Route path="/workspace/:role/training/tasks/:recordId?" element={<TrainingDeferredPage />} />
  </Routes></AuthContext.Provider></MemoryRouter>)
}
const button = name => screen.getByRole('button', { name, exact: true })
const fill = (label, value) => fireEvent.change(screen.getByLabelText(label), { target: { value } })

it.each(['MANAGER', 'TRAINER'])('loads the real %s management list and routes New/Details', async role => {
  show(`/workspace/${role.toLowerCase()}/training/programs`, role)
  await screen.findByRole('table', { name: 'Training programs' })
  expect(request).toHaveBeenCalledWith('/training-programs?page=0&size=50&search=', { cache: 'no-store' })
  expect(screen.getByRole('link', { name: 'New Program' }).getAttribute('href')).toBe(`/workspace/${role.toLowerCase()}/training/programs/new`)
  fireEvent.click(screen.getByRole('link', { name: 'View Details for Espresso Foundations' }))
  await screen.findByRole('tab', { name: 'Overview' }); expect(request).toHaveBeenCalledWith('/training-programs/10', { cache: 'no-store' })
  expect(screen.getByRole('link', { name: 'Edit Program', exact: true }).getAttribute('href')).toBe(`/workspace/${role.toLowerCase()}/training/programs/10/edit`)
})
it('uses server pagination and resets page when search changes', async () => {
  rows = Array.from({ length: 51 }, (_, i) => summary(i + 1, `Program ${i}`)); show()
  await screen.findByRole('table'); fireEvent.click(button('Next programs')); await screen.findByText('Program 50')
  expect(request.mock.calls.some(([path]) => path.includes('page=1&size=50'))).toBe(true)
  fill('Search programs', 'Program 10'); await screen.findByText('Program 10')
  expect(request.mock.calls.at(-1)[0]).toBe('/training-programs?page=0&size=50&search=Program+10')
  expect(screen.queryByText('Program 50')).toBeNull()
})
it('separates initial empty and empty-search states', async () => {
  rows = []; show(); await screen.findByText('No training programs yet.')
  expect(screen.getByText('Create your first training program by selecting competency skills and assigning Baristas.')).toBeTruthy()
  fill('Search programs', 'missing'); await screen.findByText('No matching training programs')
  expect(screen.queryByText('No training programs yet.')).toBeNull()
})
it('supports loading, retry and an out-of-range result without stale rows', async () => {
  let finish; request.mockImplementationOnce(() => new Promise(resolve => { finish = resolve }))
  show(); expect(screen.getByText('Loading training programs')).toBeTruthy()
  await waitFor(() => expect(finish).toBeTruthy()); await act(async () => finish(paged([], { page: 0, size: 50 })))
  request.mockRejectedValueOnce(new ApiError('Read failed.', { status: 500 }))
  fill('Search programs', 'error'); await screen.findByText('Read failed.')
  request.mockImplementationOnce(async () => paged([summary()], { page: 0, size: 50 }))
  fireEvent.click(button('Retry')); await screen.findByRole('table')
  request.mockImplementationOnce(async () => paged([], { page: 0, size: 50 }, 51))
  fill('Search programs', ''); await screen.findByText('No training programs yet.')
  request.mockImplementationOnce(async () => paged([], { page: 1, size: 50 }, 51))
  fireEvent.click(button('Next programs')); await screen.findByText('No programs on this page')
  expect(button('Previous programs').disabled).toBe(false)
})
it('ignores late list searches after newer results', async () => {
  show(); await screen.findByRole('table'); const original = request.getMockImplementation(); let old, latest
  request.mockImplementation((path, options) => path.endsWith('search=old') ? new Promise(resolve => { old = resolve }) : path.endsWith('search=new') ? new Promise(resolve => { latest = resolve }) : original(path, options))
  fill('Search programs', 'old'); await waitFor(() => expect(old).toBeTruthy()); fill('Search programs', 'new'); await waitFor(() => expect(latest).toBeTruthy())
  await act(async () => latest(paged([summary(12, 'New result')], { page: 0, size: 50 }))); await screen.findByText('New result')
  await act(async () => old(paged([summary(11, 'Old result')], { page: 0, size: 50 }))); expect(screen.queryByText('Old result')).toBeNull()
})
it('renders authoritative Details and grouped tabs with unavailable retained Barista', async () => {
  show('/workspace/trainer/training/programs/10'); await screen.findByRole('tab', { name: 'Overview' })
  expect(screen.getByText('Manager A')).toBeTruthy(); fireEvent.click(screen.getByRole('tab', { name: 'Competencies' }))
  expect(screen.getByRole('heading', { name: 'Espresso Preparation' })).toBeTruthy(); expect(screen.getByText('Dosing')).toBeTruthy()
  fireEvent.keyDown(screen.getByRole('tab', { name: 'Competencies' }), { key: 'ArrowRight' })
  const table = screen.getByRole('table', { name: 'Assigned Baristas' }); expect(within(table).getByText('Unavailable account')).toBeTruthy(); expect(within(table).getByText('Username unavailable')).toBeTruthy(); expect(within(table).queryByText('Email not provided')).toBeNull()
  expect(screen.getByRole('tab', { name: 'Baristas' }).getAttribute('aria-selected')).toBe('true')
})
it('route ID changes clear stale Details and ignore an older response', async () => {
  let older; const original = request.getMockImplementation()
  request.mockImplementation((path, options) => path === '/training-programs/10' ? new Promise(resolve => { older = resolve }) : path === '/training-programs/11' ? Promise.resolve(view(11, 'Current program')) : original(path, options))
  show('/workspace/trainer/training/programs/10'); await waitFor(() => expect(older).toBeTruthy()); fireEvent.click(button('Another program')); await screen.findByRole('heading', { name: 'Current program' })
  await act(async () => older(view(10, 'Old private program'))); expect(screen.queryByText('Old private program')).toBeNull()
})
it('does not replay a creation flash on a fresh Details visit', async () => {
  const initial = show('/workspace/trainer/training/programs/10', 'TRAINER', { createdProgramId: 10 }); await screen.findByText('Training program created successfully.'); await screen.findByRole('tab', { name: 'Overview' }); initial.unmount()
  show('/workspace/trainer/training/programs/10'); await screen.findByRole('tab', { name: 'Overview' }); expect(screen.queryByText('Training program created successfully.')).toBeNull()
  expect(request.mock.calls.every(([, options]) => options.method !== 'POST')).toBe(true)
})
it('shows same safe 404 and retryable read error states with list navigation', async () => {
  request.mockRejectedValueOnce(new ApiError('The training program was not found.', { status: 404 }))
  show('/workspace/trainer/training/programs/10'); await screen.findByText('Training program not found')
  expect(screen.getByRole('link', { name: 'Back', exact: true })).toBeTruthy()
})
it('renders one self-only assignment card with its current enrollment time and one Details action', async () => {
  show('/workspace/barista/training/assigned-programs', 'BARISTA'); await screen.findByRole('heading', { name: 'My Espresso' })
  expect(screen.getAllByRole('heading', { name: 'My Espresso' })).toHaveLength(1)
  expect(screen.getByText('Assigned to you:').querySelector('time').dateTime).toBe(time)
  expect(screen.queryByRole('heading', { name: 'Assignment Notices' })).toBeNull()
  expect(screen.queryByText('Previous activation')).toBeNull()
  expect(request.mock.calls.some(([path]) => path.startsWith('/training/assignment-notices'))).toBe(false)
  expect(screen.queryByRole('link', { name: 'New Program' })).toBeNull(); expect(screen.queryByText('Unavailable Barista')).toBeNull()
  const details = screen.getAllByRole('link', { name: 'View Details for My Espresso' }); expect(details).toHaveLength(1)
  fireEvent.click(details[0]); await screen.findByRole('heading', { name: 'Program Information' })
  expect(screen.getAllByRole('tab').map(tab => tab.textContent)).toEqual(['Overview', 'Required Skills', 'Training Materials', 'Online Learning']); expect(screen.queryByText('Unavailable Barista')).toBeNull(); expect(screen.queryByText('Manager A')).toBeNull()
})
it('handles empty own programs without exposing historical notice navigation or management actions', async () => {
  request.mockImplementation(async () => paged([], { page: 0, size: 50 }))
  show('/workspace/barista/training/assigned-programs', 'BARISTA'); await screen.findByText('No assigned training programs yet.')
  expect(screen.queryByRole('heading', { name: 'Assignment Notices' })).toBeNull()
  expect(screen.queryByRole('link', { name: /New Program|Edit|Submit|View Program|View Details/ })).toBeNull()
  expect(request.mock.calls.every(([path]) => path.startsWith('/training/my-programs?'))).toBe(true)
})
it.each(['/workspace/barista/training/programs', '/workspace/barista/training/programs/10'])('redirects legacy self path %s to safe projection', async path => {
  show(path, 'BARISTA'); await screen.findByRole('heading', { name: path.endsWith('/10') ? 'Program Information' : 'My Training Programs' })
  expect(request.mock.calls.every(([route]) => !route.startsWith('/training-programs'))).toBe(true)
})
it('redirects assignments to list, keeps tasks deferred and opens the authorized real Edit form', async () => {
  const initial = show('/workspace/trainer/training/assignments'); await screen.findByRole('table'); initial.unmount()
  const task = show('/workspace/trainer/training/tasks/7'); expect(screen.getByText('Training tasks are not available yet.')).toBeTruthy(); expect(screen.queryByText('Progress')).toBeNull(); task.unmount()
  show('/workspace/trainer/training/programs/10/edit'); await screen.findByRole('button', { name: 'Save Changes', exact: true }); expect(screen.getByRole('form', { name: 'Training program form' })).toBeTruthy(); expect(screen.getByRole('link', { name: 'Back', exact: true }).getAttribute('href')).toBe('/workspace/trainer/training/programs/10')
})

const navigationCases = [
  ...['MANAGER', 'TRAINER'].flatMap(role => [
    ['programs', 0], ['programs/new', 1], ['programs/10', 1], ['programs/10/edit', 1], ['assignments', 0], ['tasks', 1], ['tasks/7', 1],
  ].map(([path, count]) => [role, path, count])),
  ...[['assigned-programs', 0], ['assigned-programs/10', 1], ['programs', 0], ['programs/10', 1], ['tasks', 1], ['tasks/7', 1]].map(([path, count]) => ['BARISTA', path, count]),
]
it.each(navigationCases)('%s %s has exactly %s logical-parent Back controls', async (role, path, count) => {
  show(`/workspace/${role.toLowerCase()}/training/${path}`, role)
  await act(async () => {})
  expect(screen.queryAllByRole('button', { name: /^Back/ })).toHaveLength(0)
  const links = screen.queryAllByRole('link', { name: /^Back/ }); expect(links).toHaveLength(count)
  if (count) {
    expect(links[0].getAttribute('href')).toBe(`/workspace/${role.toLowerCase()}/training/${role === 'BARISTA' ? 'assigned-programs' : 'programs'}${path.endsWith('/edit') ? '/10' : ''}`)
    fireEvent.click(links[0]); if (path.endsWith('/edit')) await screen.findByRole('tab', { name: 'Overview', exact: true }); else await screen.findByRole('heading', { name: role === 'BARISTA' ? 'My Training Programs' : 'Training Programs', exact: true })
  }
})
it.each([['TRAINER', '/training-programs/10'], ['BARISTA', '/training/my-programs/10']])('keeps one deterministic %s Back through loading, error/retry and not-found', async (role, endpoint) => {
  let fail; const original = request.getMockImplementation()
  request.mockImplementation((path, options) => path === endpoint ? new Promise((resolve, reject) => { fail = reject }) : original(path, options))
  show(`/workspace/${role.toLowerCase()}/training/${role === 'BARISTA' ? 'assigned-programs' : 'programs'}/10`, role)
  expect(screen.getAllByRole('link', { name: 'Back', exact: true })).toHaveLength(1)
  await waitFor(() => expect(fail).toBeTruthy())
  await act(async () => fail(new ApiError('Details temporarily unavailable.', { status: 500 })))
  await screen.findByText('Details temporarily unavailable.')
  expect(screen.getAllByRole('link', { name: 'Back', exact: true })).toHaveLength(1)
  request.mockRejectedValueOnce(new ApiError('Not found.', { status: 404 }))
  fireEvent.click(button('Retry')); await screen.findByText('Training program not found')
  expect(screen.getAllByRole('link', { name: 'Back', exact: true })).toHaveLength(1)
})
it('keeps self-only assignment search, paging and retry without a second notice request', async () => {
  const assigned = Array.from({ length: 51 }, (_, id) => ({ ...mine(id + 1), name: `Assigned ${id}` }))
  request.mockImplementation(async path => {
    const query = Object.fromEntries(new URL('http://test' + path).searchParams)
    const filtered = assigned.filter(row => row.name.includes(query.search ?? ''))
    return paged(filtered.slice(Number(query.page) * Number(query.size), (Number(query.page) + 1) * Number(query.size)), query, filtered.length)
  })
  show('/workspace/barista/training/assigned-programs', 'BARISTA'); await screen.findByRole('heading', { name: 'Assigned 0', exact: true })
  fireEvent.click(button('Next programs')); await screen.findByRole('heading', { name: 'Assigned 50', exact: true })
  expect(request.mock.calls.at(-1)[0]).toContain('page=1&size=50')
  fill('Search assigned programs', 'Assigned 10'); await screen.findByRole('heading', { name: 'Assigned 10', exact: true })
  expect(request.mock.calls.at(-1)[0]).toBe('/training/my-programs?page=0&size=50&search=Assigned+10')
  request.mockRejectedValueOnce(new ApiError('Assignments unavailable.', { status: 500 }))
  fill('Search assigned programs', 'Assigned 11'); await screen.findByText('Assignments unavailable.')
  fireEvent.click(button('Retry')); await screen.findByRole('heading', { name: 'Assigned 11', exact: true })
  expect(screen.queryByRole('heading', { name: 'Assigned 10', exact: true })).toBeNull()
  expect(request.mock.calls.every(([path]) => path.startsWith('/training/my-programs?'))).toBe(true)
})
