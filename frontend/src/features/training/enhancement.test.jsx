import { fireEvent, render, screen, waitFor, within } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { describe, expect, it, vi } from 'vitest'
import ProgramActions from './ProgramActions.jsx'
import TrainingMaterialsPanel from './TrainingMaterialsPanel.jsx'
import TrainingProgressPanel from './TrainingProgressPanel.jsx'
import BaristaAssignmentDialog from './BaristaAssignmentDialog.jsx'
import TrainingNotifications from './TrainingNotifications.jsx'
import TrainingProgramsPage from './TrainingProgramsPage.jsx'
import { AuthContext } from '../auth/authContext.js'
const time = '2026-12-06T01:00:00Z'
const program = { id: 10, name: 'Espresso Theory', description: 'Face-to-face practical coaching', status: 'ACTIVE', version: 3, targetDate: '2026-12-20', competencyCount: 1, assignedBaristaCount: 1, assignedTrainer: { id: 5, fullName: 'Trainer A' }, canEdit: true, skills: [{ skillId: 2, linkId: 20, name: 'Extraction' }] }
const page = (items, index = 0, size = 50, total = items.length) => ({ items, page: index, size, totalElements: total, totalPages: Math.ceil(total / size) })
function show(node) { return render(<MemoryRouter>{node}</MemoryRouter>) }
const click = name => fireEvent.click(screen.getByRole('button', { name, exact: true }))
describe('UC03 approved enhancements', () => {
  it('confirms only valid lifecycle actions and preserves the expected version', async () => {
    const service = { transition: vi.fn(async () => ({ ...program, status: 'COMPLETED', version: 4 })) }, updated = vi.fn()
    show(<ProgramActions service={service} program={program} base="/programs" onUpdated={updated} />)
    expect(screen.queryByRole('button', { name: 'Publish Program' })).toBeNull()
    click('Complete Program'); expect(screen.getByRole('dialog')).toBeTruthy()
    expect(service.transition).not.toHaveBeenCalled()
    click('Confirm'); await waitFor(() => expect(updated).toHaveBeenCalled())
    expect(service.transition).toHaveBeenCalledExactlyOnceWith(10, { version: 3, action: 'COMPLETE' })
    expect(screen.queryByRole('dialog')).toBeNull()
  })
  it('does not replay an uncertain lifecycle write automatically', async () => {
    const service = { transition: vi.fn().mockRejectedValue(Object.assign(new Error('Connection lost'), { code: 'NETWORK_ERROR' })) }
    show(<ProgramActions service={service} program={program} base="/programs" onUpdated={vi.fn()} />)
    click('Cancel Program'); click('Confirm'); await screen.findByText('Connection lost')
    expect(service.transition).toHaveBeenCalledTimes(1)
    expect(screen.getByText(/change may already have been saved/)).toBeTruthy()
  })
  it('keeps selected people across pages and selects only current eligible results', async () => {
    const options = vi.fn(async (_role, query) => page(query.page === 0 ? [{ id: 1, fullName: 'Barista A', email: null, activeProgramCount: 2 }] : [{ id: 2, fullName: 'Barista B', email: null, activeProgramCount: 0 }], query.page, 50, 51))
    const confirm = vi.fn()
    show(<BaristaAssignmentDialog service={{ options }} selected={[]} onConfirm={confirm} onCancel={vi.fn()} />)
    await screen.findByLabelText('Barista A'); fireEvent.click(screen.getByLabelText('Select all eligible results on this page'))
    click('Next Baristas'); await screen.findByLabelText('Barista B'); fireEvent.click(screen.getByLabelText('Select all eligible results on this page'))
    expect(screen.getByText('2 Baristas selected')).toBeTruthy(); click('Previous Baristas')
    await screen.findByLabelText('Barista A'); expect(screen.getByLabelText('Barista A').checked).toBe(true)
    click('Confirm selection'); expect(confirm.mock.calls[0][0].map(row => row.id)).toEqual([1, 2])
  })
  it('renders theory as text and never injects saved HTML into the page', async () => {
    const content = '<img src=x onerror=alert(1)>'
    const service = { materials: vi.fn(async () => [{ id: 1, title: 'Extraction Theory', category: 'THEORY_NOTE', content, programSkillId: null }]) }
    show(<TrainingMaterialsPanel service={service} program={program} />)
    await screen.findByRole('heading', { name: 'Extraction Theory' }); click('View Material')
    expect(within(screen.getByRole('dialog')).getByText(content)).toBeTruthy()
    expect(screen.getByRole('dialog').querySelector('img')).toBeNull()
    expect(screen.queryByRole('button', { name: 'Add Training Material' })).toBeNull()
  })
  it('edits material metadata with a current aggregate version and real scope association', async () => {
    const row = { id: 1, title: 'Ratio Theory', category: 'THEORY_NOTE', content: 'Solubility principles', referenceUrl: null, programSkillId: 20, programVersion: 4 }
    const service = { materials: vi.fn(async () => []), saveMaterial: vi.fn(async () => row) }, version = vi.fn()
    show(<TrainingMaterialsPanel service={service} program={program} editable onVersion={version} />)
    await screen.findByText('No training materials yet'); click('Add Training Material')
    fireEvent.change(screen.getByLabelText(/Material Title/), { target: { value: row.title } })
    fireEvent.change(screen.getByLabelText(/Theoretical Knowledge/), { target: { value: row.content } })
    fireEvent.change(screen.getByLabelText('Material competency'), { target: { value: '20' } })
    click('Save Material'); await waitFor(() => expect(version).toHaveBeenCalledWith(4))
    expect(service.saveMaterial).toHaveBeenCalledWith(10, undefined, { version: 3, title: row.title, content: row.content, category: 'THEORY_NOTE', referenceUrl: null, programSkillId: 20 })
  })
  it('shows real assessment completion separately from competence and gates closed submissions', async () => {
    const service = { progress: vi.fn(async () => ({ available: true, overallPercentage: 100, baristas: [{ userId: 21, fullName: 'Own Barista', percentage: 100, assessedSkills: 1, pendingSkills: 0, remainingSkills: 0, skills: [{ skillId: 2, programSkillId: 20, name: 'Extraction', status: 'ASSESSED' }] }] })) }
    show(<TrainingProgressPanel service={service} programId={10} self canSubmit={false} />)
    await screen.findByRole('progressbar'); expect(screen.getByRole('progressbar').value).toBe(100)
    expect(screen.queryByRole('link', { name: /Submit Evidence/ })).toBeNull()
    expect(screen.getByText(/does not indicate competency achievement/)).toBeTruthy()
  })
  it('preserves historical notifications without an inaccessible program link', async () => {
    const service = { notices: vi.fn(async () => page([{ id: 1, programId: 10, programName: 'Old Batch', eventType: 'CANCELLED', targetDate: '2026-12-20', assignedAt: time, assignmentActive: false }], 0, 10)) }
    show(<TrainingNotifications service={service} onClose={vi.fn()} />)
    await screen.findByRole('heading', { name: 'Program Cancelled' })
    expect(screen.queryByRole('link', { name: 'View Program' })).toBeNull()
    expect(screen.getByText(/notification is kept as history/)).toBeTruthy()
  })
  it('sends filters and sort to the server and resets page and criteria together', async () => {
    const request = vi.fn(async path => path === '/competency/groups' ? [] : page([{ ...program, deadline: { status: 'ON_SCHEDULE', remainingDays: 8 } }]))
    show(<AuthContext.Provider value={{ user: { activeRoles: ['TRAINER'] }, request }}><TrainingProgramsPage /></AuthContext.Provider>)
    await screen.findByRole('table'); click('Filters'); await screen.findByLabelText('Filter by Status')
    fireEvent.change(screen.getByLabelText('Filter by Status'), { target: { value: 'ACTIVE' } })
    await waitFor(() => expect(request.mock.calls.some(([path]) => path.includes('status=ACTIVE'))).toBe(true))
    fireEvent.change(screen.getByLabelText('Sort programs'), { target: { value: 'DEADLINE' } })
    await waitFor(() => expect(request.mock.calls.some(([path]) => path.includes('sort=DEADLINE'))).toBe(true))
    click('Reset filters'); await waitFor(() => expect(request.mock.calls.at(-1)[0]).toBe('/training-programs?page=0&size=50&search='))
    expect(screen.queryByLabelText('Filter by Responsible Trainer')).toBeNull()
  })
})
