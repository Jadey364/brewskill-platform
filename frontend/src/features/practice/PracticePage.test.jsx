import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import { AuthContext } from '../auth/authContext.js'
import PracticePage from './PracticePage.jsx'
import { ApiError } from '../../shared/api/httpClient.js'
const assigned = { id: 10, name: 'Assigned Espresso', description: 'Practical coaching', status: 'ACTIVE', targetDate: '2026-12-20', competencyCount: 1, assignedTrainer: { id: 5, fullName: 'Trainer' }, assignment: { enrollmentId: 7, assignedAt: '2026-12-06T01:00:00Z' }, canSubmitEvidence: true }
let request, programs, details, submit, drafts, history, update, finalize
beforeEach(() => {
  drafts = []; history = []; update = vi.fn(async () => ({ id: 70 })); finalize = vi.fn(async () => ({ id: 70 }));
  vi.stubGlobal('URL', class extends URL { static createObjectURL = vi.fn(() => 'blob:test-evidence'); static revokeObjectURL = vi.fn() });
  programs = [assigned]; details = { ...assigned, skills: [{ skillId: 2, groupId: 1, groupName: 'Espresso', name: 'Extraction', available: true }] }; submit = vi.fn(async () => ({ id: 1 }))
  request = vi.fn(async (path, options = {}) => {
    if (path.startsWith('/training/my-programs?')) return { items: programs, page: 0, size: 25, totalElements: programs.length, totalPages: programs.length ? 1 : 0 }
    if (path === '/training/my-programs/10') return details
    if (path === '/practice/evidence' || path === '/practice/drafts' && options.method === 'POST') return submit(Object.fromEntries(options.body.entries()))
    if (path === '/practice/drafts') return drafts
    if (path === '/practice/history') return history
    if (path === '/practice/drafts/70' && options.method === 'PUT') return update(Object.fromEntries(options.body.entries()))
    if (path === '/practice/drafts/70/submit?programId=10') return finalize()
    if (path === '/practice/evidence/70/media') return new Blob(['JPEG'], { type: 'image/jpeg' })
    throw new ApiError('The training program was not found.', { status: 404 })
  })
})
afterEach(() => vi.unstubAllGlobals())
const chooseFile = () => fireEvent.change(screen.getByLabelText(/^Image or video evidence/), { target: { files: [new File(['JPEG'], 'evidence.jpg', { type: 'image/jpeg' })] } })
function show(path = '/workspace/barista/practice/submit') { return render(<MemoryRouter initialEntries={[path]}><AuthContext.Provider value={{ user: { activeRoles: ['BARISTA'] }, request }}><PracticePage /></AuthContext.Provider></MemoryRouter>) }
it('preselects only the authorized program and skill and submits server-resolvable IDs', async () => {
  show('/workspace/barista/practice/submit?programId=10&skillId=2')
  await screen.findByLabelText(/^Competency Skill/); expect(screen.getByLabelText(/^Competency Skill/).value).toBe('2')
  chooseFile()
  fireEvent.submit(screen.getByRole('button', { name: 'Submit Evidence' }).closest('form'))
  await screen.findByText('Evidence submitted successfully. Waiting for Trainer assessment.')
  expect(submit).toHaveBeenCalledExactlyOnceWith({ programId: '10', skillId: '2', file: expect.any(File), notes: '' })
})
it('shows an empty state and no submission controls without eligible active assignments', async () => {
  programs = []; show(); await screen.findByText('No active training programs available')
  expect(screen.queryByRole('button', { name: 'Submit Evidence' })).toBeNull(); expect(submit).not.toHaveBeenCalled()
})
it('does not accept a closed program from a direct Training link', async () => {
  details = { ...details, status: 'COMPLETED', canSubmitEvidence: false }; programs = []
  show('/workspace/barista/practice/submit?programId=10&skillId=2')
  await screen.findByText('This program is unavailable for new evidence')
  expect(screen.queryByRole('button', { name: 'Submit Evidence' })).toBeNull()
})
it('surfaces the authoritative submission-time closure without retrying the write', async () => {
  submit.mockRejectedValue(new ApiError('New evidence can only be submitted to an active training program.', { status: 409 }))
  show('/workspace/barista/practice/submit?programId=10&skillId=2'); await screen.findByLabelText(/^Competency Skill/)
  chooseFile(); fireEvent.submit(screen.getByRole('button', { name: 'Submit Evidence' }).closest('form'))
  await screen.findByText('New evidence can only be submitted to an active training program.')
  expect(submit).toHaveBeenCalledTimes(1); expect(screen.queryByText(/Evidence submitted successfully/)).toBeNull()
})
it('never treats an arbitrary direct program ID as participation permission', async () => {
  show('/workspace/barista/practice/submit?programId=999&skillId=2')
  await screen.findByText('Training program not found'); expect(screen.queryByRole('button', { name: 'Submit Evidence' })).toBeNull()
  await waitFor(() => expect(request.mock.calls.some(([path]) => path.includes('status=ACTIVE'))).toBe(true))
})

it('saves a real multipart Draft while preserving the same authorized training context', async () => {
  show('/workspace/barista/practice/submit?programId=10&skillId=2')
  await screen.findByLabelText(/^Competency Skill/); chooseFile()
  fireEvent.click(screen.getByRole('button', { name: 'Save Draft', exact: true }))
  await screen.findByText('Draft saved. Submit it when you are ready.')
  expect(request.mock.calls.some(([path, options]) => path === '/practice/drafts' && options.method === 'POST')).toBe(true)
  expect(submit).toHaveBeenCalledExactlyOnceWith({ programId: '10', skillId: '2', notes: '', file: expect.any(File) })
})
it('preserves notes-only Draft edits and requires context again when submitting the saved file', async () => {
  drafts = [{ id: 70, skillId: 2, skillName: 'Extraction', notes: 'Original', status: 'DRAFT', mediaType: 'image/jpeg', mediaUrl: '/practice/evidence/70/media', updatedDate: '2026-12-07T00:00:00Z', participation: { programId: 10 } }]
  show(); fireEvent.click(screen.getByRole('tab', { name: 'Drafts', exact: true }))
  await screen.findByRole('button', { name: 'Edit', exact: true }); fireEvent.click(screen.getByRole('button', { name: 'Edit', exact: true }))
  fireEvent.change(screen.getByLabelText('Notes'), { target: { value: 'Updated notes' } }); fireEvent.click(screen.getByRole('button', { name: 'Save Changes', exact: true }))
  await screen.findByText('Draft updated.'); expect(update).toHaveBeenCalledExactlyOnceWith({ notes: 'Updated notes' })
  fireEvent.click(screen.getByRole('tab', { name: 'Drafts', exact: true })); await screen.findByRole('button', { name: 'Submit', exact: true }); fireEvent.click(screen.getByRole('button', { name: 'Submit', exact: true }))
  await screen.findByRole('button', { name: 'Submit Draft', exact: true }); expect(screen.getByLabelText('Training Program').disabled).toBe(true)
  fireEvent.click(screen.getByRole('button', { name: 'Submit Draft', exact: true })); await screen.findByText('Evidence submitted successfully. Waiting for Trainer assessment.')
  expect(finalize).toHaveBeenCalledTimes(1)
})
it('retains own submission history and the shared legacy evidence viewer', async () => {
  history = [{ id: 80, skillId: 2, skillName: 'Legacy Extraction', fileUrl: 'https://example.org/legacy', status: 'ASSESSED', submissionDate: '2026-12-07T00:00:00Z' }]
  show(); fireEvent.click(screen.getByRole('tab', { name: 'History', exact: true })); await screen.findByText('Legacy Extraction')
  fireEvent.click(screen.getByRole('button', { name: 'View', exact: true }))
  expect(screen.getByRole('link', { name: 'View file', exact: true }).getAttribute('href')).toBe('https://example.org/legacy')
  expect(request.mock.calls.some(([path]) => path === '/competency/skills')).toBe(false)
})
