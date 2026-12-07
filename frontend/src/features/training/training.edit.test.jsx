import { act, fireEvent, render, screen, waitFor, within } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { beforeEach, expect, it, vi } from 'vitest'
import { AuthContext } from '../auth/authContext.js'
import { ApiError } from '../../shared/api/httpClient.js'
import TrainingProgramEditPage from './TrainingProgramEditPage.jsx'
import TrainingProgramDetailsPage from './TrainingProgramDetailsPage.jsx'

const stamp = '2026-12-03T00:00:00Z'
const skills = [{ linkId: 11, skillId: 2, groupId: 3, groupName: 'Espresso', name: 'Dosing', referenced: false }, { linkId: 12, skillId: 4, groupId: 3, groupName: 'Espresso', name: 'Grinding', referenced: false }]
const baristas = [{ enrollmentId: 31, userId: 21, fullName: 'Barista A', email: null, assignedAt: stamp, available: true, referenced: false }, { enrollmentId: 32, userId: 22, fullName: 'Barista B', email: null, assignedAt: stamp, available: true, referenced: false }]
let program, persisted, request, put, failDetails
beforeEach(() => {
  program = { id: 10, name: 'Existing Espresso', description: 'Current objectives', targetDate: '2026-12-20', status: 'ACTIVE', version: 7, createdBy: { id: 6, fullName: 'Manager A' }, assignedTrainer: { id: 5, fullName: 'Trainer A' }, createdAt: stamp, updatedAt: stamp, canEdit: true, canReassignTrainer: true, competencyCount: 2, assignedBaristaCount: 2, skills: structuredClone(skills), baristas: structuredClone(baristas) }
  persisted = null; failDetails = false
  put = vi.fn(async input => ({ ...program, ...input, assignedTrainer: { id: input.assignedTrainerId, fullName: input.assignedTrainerId === 7 ? 'Trainer B' : 'Trainer A' }, version: 8, competencyCount: input.skillIds.length, assignedBaristaCount: input.baristaIds.length,
    skills: input.skillIds.map(id => skills.find(s => s.skillId === id) ?? { linkId: 13, skillId: id, groupId: 3, groupName: 'Espresso', name: 'Extraction', referenced: false }),
    baristas: input.baristaIds.map(id => baristas.find(b => b.userId === id) ?? { enrollmentId: 33, userId: id, fullName: 'Barista C', email: null, assignedAt: stamp, available: true, referenced: false }) }))
  request = vi.fn(async (path, options = {}) => {
    if (path === '/training-programs/10' && options.method === 'PUT') { persisted = await put(JSON.parse(options.body)); return persisted }
    if (path === '/training-programs/10') { if (persisted && failDetails) throw new ApiError('Details unavailable.', { status: 500 }); return structuredClone(persisted ?? program) }
    if (path === '/competency/groups') return [{ id: 3, name: 'Espresso' }]
    if (path === '/competency/groups/3/skills') return [{ id: 2, groupId: 3, name: 'Dosing' }, { id: 4, groupId: 3, name: 'Grinding' }, { id: 6, groupId: 3, name: 'Extraction' }]
    if (path.startsWith('/training-programs/assignment-options/')) {
      const url = new URL('http://test' + path), trainers = url.pathname.endsWith('trainers')
      const rows = trainers ? [{ id: 5, fullName: 'Trainer A', email: null }, { id: 7, fullName: 'Trainer B', email: null }] : [{ id: 21, fullName: 'Barista A', email: null }, { id: 22, fullName: 'Barista B', email: null }, { id: 23, fullName: 'Barista C', email: null }].filter(item => program.baristas.find(b => b.userId === item.id)?.available !== false)
      const filtered = rows.filter(item => item.fullName.includes(url.searchParams.get('search') ?? ''))
      return { items: filtered, page: 0, size: 50, totalElements: filtered.length, totalPages: filtered.length ? 1 : 0 }
    }
    throw new Error('Unexpected Edit request: ' + path)
  })
})
function show(role = 'MANAGER', path = '/workspace/' + role.toLowerCase() + '/training/programs/10/edit') {
  const base = '/workspace/' + role.toLowerCase() + '/training/programs'
  return render(<MemoryRouter initialEntries={[path]}><AuthContext.Provider value={{ user: { userId: role === 'MANAGER' ? 6 : 5, fullName: role === 'MANAGER' ? 'Manager A' : 'Trainer A', activeRoles: [role] }, request }}><Routes>
    <Route path="/workspace/:role/training/programs/:recordId/edit" element={<TrainingProgramEditPage />} />
    <Route path="/workspace/:role/training/programs/:recordId" element={<TrainingProgramDetailsPage />} />
    <Route path={base} element={<h1>Training Programs destination</h1>} />
  </Routes></AuthContext.Provider></MemoryRouter>)
}
const save = () => screen.getByRole('button', { name: 'Save Changes', exact: true })
const fill = (label, value) => fireEvent.change(screen.getByLabelText(label), { target: { value } })
async function ready() { await screen.findByLabelText('Dosing'); await screen.findByRole('button', { name: 'Save Changes', exact: true }) }

it('loads current data into the shared form and uses one deterministic Details Back plus Cancel', async () => {
  show(); await ready()
  expect(screen.getByLabelText(/^Program Name/).value).toBe('Existing Espresso')
  expect(screen.getByLabelText('Description').value).toBe('Current objectives')
  expect(screen.getByLabelText(/^Target Completion Date/).value).toBe('2026-12-20')
  expect(screen.getByLabelText('Dosing').checked).toBe(true); expect(screen.getByLabelText('Grinding').checked).toBe(true)
  expect(screen.getByText('2 Baristas assigned')).toBeTruthy()
  expect(screen.getAllByRole('link', { name: 'Back', exact: true })).toHaveLength(1)
  expect(screen.getByRole('link', { name: 'Back', exact: true }).getAttribute('href')).toBe('/workspace/manager/training/programs/10')
  fireEvent.click(screen.getByRole('button', { name: 'Cancel', exact: true })); await screen.findByRole('tab', { name: 'Overview', exact: true })
  expect(put).not.toHaveBeenCalled()
})
it('Manager edits assignments through existing selectors and submits the original version once', async () => {
  show(); await ready(); await screen.findByRole('option', { name: 'Trainer B' })
  fill(/^Program Name/, 'Changed Espresso'); fill('Description', 'New goals'); fill(/^Target Completion Date/, '2000-02-29')
  fireEvent.change(screen.getByLabelText(/^Responsible Trainer/), { target: { value: '7' } })
  fireEvent.click(screen.getByLabelText('Grinding')); fireEvent.click(screen.getByLabelText('Extraction'))
  fireEvent.click(screen.getByRole('button', { name: 'Remove Barista B' }))
  fireEvent.click(screen.getByRole('button', { name: 'Assign Baristas', exact: true })); const dialog = await screen.findByRole('dialog', { name: 'Assign Baristas' })
  fireEvent.click(await within(dialog).findByLabelText('Barista C')); fireEvent.click(within(dialog).getByRole('button', { name: 'Confirm selection' }))
  fireEvent.click(save()); if (screen.queryByRole('dialog', { name: 'Confirm Barista Assignment Changes' })) fireEvent.click(screen.getByRole('button', { name: 'Confirm Assignment Changes' })); await screen.findByText('Training program updated successfully.')
  expect(put).toHaveBeenCalledExactlyOnceWith({ name: 'Changed Espresso', description: 'New goals', targetDate: '2000-02-29', assignedTrainerId: 7, skillIds: [2, 6], baristaIds: [21, 23], version: 7 })
  expect(await screen.findByRole('heading', { name: 'Changed Espresso' })).toBeTruthy()
  expect(request).toHaveBeenCalledWith('/training-programs/10', { cache: 'no-store' })
  expect(screen.queryByRole('button', { name: 'Save Changes' })).toBeNull()
})
it('Trainer remains responsible for self and never fetches the Manager-only selector', async () => {
  show('TRAINER'); await ready(); expect(screen.getByLabelText(/^Responsible Trainer/).readOnly).toBe(true)
  expect(screen.queryByLabelText('Search Trainers')).toBeNull(); fireEvent.click(save()); await screen.findByText('Training program updated successfully.')
  expect(put.mock.calls[0][0].assignedTrainerId).toBe(5)
  expect(request.mock.calls.some(([path]) => path.includes('/assignment-options/trainers'))).toBe(false)
})
it('protected links and unavailable retained Baristas remain visible and cannot be discarded', async () => {
  program.canReassignTrainer = false; program.skills[0].referenced = true; program.baristas[0].referenced = true; program.baristas[0].available = false
  show(); await ready()
  expect(screen.getByLabelText('Dosing').disabled).toBe(true)
  expect(screen.getByRole('button', { name: 'Remove Barista A' }).disabled).toBe(true)
  expect(screen.getByText('Unavailable account · retained assignment')).toBeTruthy()
  expect(screen.getByLabelText(/^Responsible Trainer/).readOnly).toBe(true)
  expect(screen.getByText('Historical training references prevent Trainer reassignment.')).toBeTruthy()
  fireEvent.click(screen.getByRole('button', { name: 'Assign Baristas', exact: true })); const dialog = await screen.findByRole('dialog', { name: 'Assign Baristas' })
  await within(dialog).findByLabelText('Barista B'); expect(within(dialog).queryByLabelText('Barista A')).toBeNull()
  fireEvent.click(within(dialog).getByRole('button', { name: 'Confirm selection' })); fireEvent.click(save())
  await screen.findByText('Training program updated successfully.'); expect(put.mock.calls[0][0].baristaIds).toEqual([21, 22])
  expect(put.mock.calls[0][0].skillIds).toEqual([2, 4])
})
it('validates exact required messages without issuing PUT', async () => {
  show(); await ready(); fill(/^Program Name/, '')
  fireEvent.click(screen.getByLabelText('Dosing')); fireEvent.click(screen.getByLabelText('Grinding'))
  fireEvent.click(screen.getByRole('button', { name: 'Remove Barista A' })); fireEvent.click(screen.getByRole('button', { name: 'Remove Barista B' })); fireEvent.click(save())
  for (const message of ['Program Name is required.', 'A training program must have at least one competency linked.', 'Please assign at least one Barista.']) expect(screen.getByText(message)).toBeTruthy()
  expect(put).not.toHaveBeenCalled()
})
it('disables pending form, Cancel and Back while preventing duplicate saves', async () => {
  let resolve; put.mockImplementation(() => new Promise(done => { resolve = done }))
  show(); await ready(); fireEvent.click(save()); await waitFor(() => expect(resolve).toBeTruthy())
  fireEvent.click(save()); expect(put).toHaveBeenCalledTimes(1)
  expect(screen.getByRole('group', { name: 'Training program fields' }).disabled).toBe(true)
  expect(screen.getByRole('link', { name: 'Back', exact: true }).getAttribute('aria-disabled')).toBe('true')
  await act(async () => resolve({ ...program, version: 8 })); await screen.findByText('Training program updated successfully.')
})
it.each([
  [400, 'VALIDATION_ERROR', 'A selected assignment is no longer eligible.'],
  [409, 'ASSOCIATION_IN_USE', 'This change is blocked by historical training references.'],
  [409, 'ASSIGNMENT_CONFLICT', 'Reload before trying again.'],
  [0, 'NETWORK_ERROR', 'Network unavailable.'],
])('preserves the Edit draft after %s %s without automatic PUT replay', async (status, code, message) => {
  put.mockRejectedValue(new ApiError(message, { status, code })); show(); await ready(); fill(/^Program Name/, 'Keep my local edit'); fireEvent.click(save())
  await screen.findByText(message); expect(screen.getByLabelText(/^Program Name/).value).toBe('Keep my local edit')
  expect(screen.getByLabelText('Dosing').checked).toBe(true); expect(screen.getByText('2 Baristas assigned')).toBeTruthy()
  expect(put).toHaveBeenCalledTimes(1)
  if (status === 0) expect(screen.getByText(/The update may already have been saved/)).toBeTruthy()
})
it('stale conflict preserves draft and original version until explicit discard and reload', async () => {
  put.mockRejectedValue(new ApiError('The program has changed.', { status: 409, code: 'STALE_VERSION' })); show(); await ready(); fill(/^Program Name/, 'Unsaved draft'); fireEvent.click(save()); await screen.findByText('The program has changed.')
  expect(put.mock.calls[0][0].version).toBe(7); fireEvent.click(screen.getByRole('button', { name: 'Reload latest version' }))
  fireEvent.click(screen.getByRole('button', { name: 'Keep editing' })); expect(screen.getByLabelText(/^Program Name/).value).toBe('Unsaved draft')
  fireEvent.click(screen.getByRole('button', { name: 'Reload latest version' })); program = { ...program, version: 8, name: 'Latest server name' }
  fireEvent.click(screen.getByRole('button', { name: 'Discard draft and reload' })); await waitFor(() => expect(screen.getByLabelText(/^Program Name/).value).toBe('Latest server name'))
  expect(put).toHaveBeenCalledTimes(1)
})
it('successful PUT navigates to Details whose independent retry never repeats the write', async () => {
  failDetails = true; show(); await ready(); fireEvent.click(save()); await screen.findByText('Training program updated successfully.'); await screen.findByText('Details unavailable.')
  expect(put).toHaveBeenCalledTimes(1); expect(screen.queryByText('Changes could not be confirmed')).toBeNull()
  failDetails = false; fireEvent.click(screen.getByRole('button', { name: 'Retry', exact: true })); await screen.findByRole('heading', { name: 'Existing Espresso', exact: true }); expect(put).toHaveBeenCalledTimes(1)
})
it('handles loading and failed initial read without exposing an uninitialized form', async () => {
  const original = request.getMockImplementation(); let fail
  request.mockImplementation((path, options) => path === '/training-programs/10' ? new Promise((resolve, reject) => { fail = reject }) : original(path, options))
  show(); expect(screen.getByText('Loading training program for editing')).toBeTruthy(); expect(screen.queryByRole('form')).toBeNull()
  await waitFor(() => expect(fail).toBeTruthy()); await act(async () => fail(new ApiError('Edit unavailable.', { status: 500 })))
  await screen.findByText('Edit unavailable.'); expect(screen.queryByRole('form')).toBeNull(); request.mockImplementation(original)
  fireEvent.click(screen.getByRole('button', { name: 'Retry', exact: true })); await ready()
})
it('safe not-found state retains one logical navigation control', async () => {
  request.mockRejectedValue(new ApiError('Not found.', { status: 404 })); show(); await screen.findByText('Training program not found')
  expect(screen.getAllByRole('link', { name: 'Back', exact: true })).toHaveLength(1); expect(screen.queryByRole('form')).toBeNull()
})
it.each(['BARISTA', 'ADMIN'])('denies %s Edit before loading management data', role => {
  show(role); expect(screen.getByRole('heading', { name: 'Access denied' })).toBeTruthy(); expect(request).not.toHaveBeenCalled()
})
