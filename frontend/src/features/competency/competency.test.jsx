import { act, fireEvent, render, screen, waitFor, within } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { beforeEach, expect, it, vi } from 'vitest'
import { AuthContext } from '../auth/authContext.js'
import ModuleAccess from '../auth/ModuleAccess.jsx'
import CompetencyModelsPage from './CompetencyModelsPage.jsx'

let groups, skills, request
beforeEach(() => {
  groups = [{ id: 1, name: 'Espresso Preparation', description: 'Espresso standards', version: 0, skillCount: 1 }, { id: 2, name: 'Milk & Latte Art', description: '', version: 0, skillCount: 0 }]
  skills = [{ id: 10, groupId: 1, name: 'Dosing', scoringScale: 'ONE_TO_FIVE', version: 0, assessmentProtected: false, criteria: [{ id: 100, name: 'Dose Accuracy', description: 'Consistent dose' }] }]
  request = vi.fn(async (path, options = {}) => {
    const method = options.method ?? 'GET'
    if (path === '/competency/workspace' && method === 'GET') return structuredClone({ groups, skills, usage: skills.map(s => ({ skillId: s.id, trainingPrograms: 0, activeTrainingPrograms: 0, assessments: 0, evidenceCount: 0, pendingEvidence: 0, archiveBlockers: [], deleteBlockers: [] })) })
    if (path === '/competency/groups' && method === 'GET') return structuredClone(groups)
    if (path.match(/^\/competency\/groups\/\d+\/skills$/) && method === 'GET') return structuredClone(skills.filter(s => s.groupId === Number(path.split('/')[3])))
    if (path === '/competency/groups' && method === 'POST') {
      const group = { ...JSON.parse(options.body), id: 3, version: 0, skillCount: 0 }; groups.push(group); return structuredClone(group)
    }
    if (path === '/competency/groups/1' && method === 'PUT') { Object.assign(groups[0], JSON.parse(options.body), { version: 1 }); return structuredClone(groups[0]) }
    if (path === '/competency/groups/1/skills' && method === 'POST') {
      const input = JSON.parse(options.body)
      const skill = { ...input, id: 11, groupId: 1, version: 0, criteria: input.criteria.map((c, index) => ({ ...c, id: 101 + index })) }
      skills.push(skill); groups[0].skillCount++; return structuredClone(skill)
    }
    if (path === '/competency/skills/10' && method === 'PUT') { Object.assign(skills[0], JSON.parse(options.body), { version: 1 }); return structuredClone(skills[0]) }
    if (path === '/competency/skills/10?version=0' && method === 'DELETE') { skills = []; groups[0].skillCount = 0; return null }
    throw new Error('Unexpected test request')
  })
})
function show(role = 'TRAINER') {
  return render(<MemoryRouter><AuthContext.Provider value={{ user: { activeRoles: [role] }, request }}><ModuleAccess roles={['TRAINER', 'MANAGER']}><CompetencyModelsPage /></ModuleAccess></AuthContext.Provider></MemoryRouter>)
}
function button(name) {
  if (!screen.queryByRole('button', { name })) {
    for (const summary of screen.queryAllByText(/^(Group|Skill) Actions$/)) if (!summary.closest('details').open) fireEvent.click(summary)
  }
  return screen.getByRole('button', { name })
}
async function ready() { await screen.findByRole('heading', { name: 'Dosing' }, { timeout: 5000 }) }
function fill(label, value) { fireEvent.change(screen.getByLabelText(label), { target: { value } }) }

it.each(['TRAINER', 'MANAGER'])('allows %s to view persisted models and select groups in place', async role => {
  show(role); await ready()
  expect(screen.getByRole('heading', { level: 1, name: 'Competency Models' })).toBeTruthy()
  expect(screen.getByText('Scoring scale: 1–5')).toBeTruthy()
  expect(screen.getByText('Dose Accuracy')).toBeTruthy()
  fireEvent.click(button('Milk & Latte Art 0 skills'))
  expect(await screen.findByText('No skills yet')).toBeTruthy()
  expect(button('Milk & Latte Art 0 skills').getAttribute('aria-pressed')).toBe('true')
})
it.each(['BARISTA', 'ADMIN'])('denies %s without issuing management requests', role => {
  show(role)
  expect(screen.getByRole('heading', { name: 'Access denied' })).toBeTruthy()
  expect(request).not.toHaveBeenCalled()
})
it('validates group name then creates and selects a real service result', async () => {
  show(); await ready(); fireEvent.click(button('+ New Competency Group'))
  fireEvent.click(button('Save'))
  expect(screen.getByText('Group Name is required.')).toBeTruthy()
  expect(request.mock.calls.some(([, options]) => options?.method === 'POST')).toBe(false)
  fill(/^Group Name/, 'Brewing Methods'); fill('Description', 'Manual brewing')
  fireEvent.click(button('Save'))
  await screen.findByText('Competency group added successfully.')
  await waitFor(() => expect(button('Brewing Methods 0 skills').getAttribute('aria-pressed')).toBe('true'))
  expect(screen.queryByRole('dialog')).toBeNull()
})
it('edits a group with its version and preserves selection', async () => {
  show(); await ready(); fireEvent.click(button('Edit Group')); fill(/^Group Name/, 'Espresso Standards')
  fireEvent.click(button('Save'))
  await screen.findByText('Competency group updated successfully.')
  expect(request).toHaveBeenCalledWith('/competency/groups/1', expect.objectContaining({ method: 'PUT', body: JSON.stringify({ name: 'Espresso Standards', description: 'Espresso standards', version: 0 }) }))
  await waitFor(() => expect(button('Espresso Standards 1 skill').getAttribute('aria-pressed')).toBe('true'))
})
it('validates and saves multiple criteria, scoring scale and refreshes skill counts', async () => {
  show(); await ready(); fireEvent.click(button('+ Add Skill')); fireEvent.click(button('Save'))
  expect(screen.getByRole('alert').textContent).toContain('Please fill out all required fields.')
  fill(/^Skill Name/, 'Grinding'); fill(/^Criterion 1 Name/, 'Grind Size')
  fireEvent.click(button('+ Add Criterion')); fill(/^Criterion 2 Name/, 'Grind Consistency')
  fill(/^Scoring Scale/, 'ZERO_TO_HUNDRED'); fireEvent.click(button('Save'))
  await screen.findByText('Skill added successfully.')
  await screen.findByRole('heading', { name: 'Grinding' })
  expect(button('Espresso Preparation 2 skills').getAttribute('aria-pressed')).toBe('true')
  expect(screen.getByText('Scoring scale: 0–100')).toBeTruthy()
})
it('keeps criterion IDs on edit and supports adding and removing criterion fields', async () => {
  show(); await ready(); fireEvent.click(button('Edit Dosing'))
  expect(button('Remove Criterion 1').disabled).toBe(true)
  fireEvent.click(button('+ Add Criterion'))
  expect(button('Remove Criterion 1').disabled).toBe(false)
  fireEvent.click(button('Remove Criterion 2'))
  fill(/^Criterion 1 Name/, 'Dose Precision'); fireEvent.click(button('Save'))
  await screen.findByText('Skill updated successfully.')
  const saved = request.mock.calls.find(([, options]) => options?.method === 'PUT')
  expect(JSON.parse(saved[1].body).criteria[0]).toEqual({ id: 100, name: 'Dose Precision', description: 'Consistent dose' })
})
it('requires confirmation for deletion and keeps the group after deleting its final skill', async () => {
  show(); await ready(); fireEvent.click(button('Delete Dosing'))
  expect(request.mock.calls.some(([, options]) => options?.method === 'DELETE')).toBe(false)
  fireEvent.click(button('Cancel')); expect(screen.getByRole('heading', { name: 'Dosing' })).toBeTruthy()
  fireEvent.click(button('Delete Dosing')); fireEvent.click(button('Delete Skill'))
  await screen.findByText('Skill deleted successfully.')
  await screen.findByText('No skills yet')
  expect(button('Espresso Preparation 0 skills').getAttribute('aria-pressed')).toBe('true')
})
it('shows an assessed-skill warning and disables destructive confirmation', async () => {
  skills[0].assessmentProtected = true
  show(); await ready(); expect(button('Edit Dosing').disabled).toBe(true)
  fireEvent.click(button('Delete Dosing'))
  expect(screen.getByRole('alert').textContent).toContain('already linked to existing assessments')
  expect(button('Delete Skill').disabled).toBe(true)
})
it('preserves input on failed requests and prevents duplicate saves', async () => {
  show(); await ready()
  let rejectSave
  request.mockImplementationOnce(() => new Promise((resolve, reject) => { rejectSave = reject }))
  fireEvent.click(button('+ New Competency Group')); fill(/^Group Name/, 'New Group')
  fireEvent.click(button('Save')); fireEvent.click(button('Save'))
  expect(button('Save').disabled).toBe(true)
  expect(button('Cancel').disabled).toBe(true)
  await act(async () => { rejectSave(new Error('The platform is not reachable.')) })
  expect(screen.getByRole('alert').textContent).toContain('not reachable')
  expect(screen.getByLabelText(/^Group Name/).value).toBe('New Group')
  expect(request.mock.calls.filter(([, options]) => options?.method === 'POST')).toHaveLength(1)
})
it('shows load errors, supports retry and reloads persisted service data after remount', async () => {
  request.mockRejectedValueOnce(new Error('Service unavailable.'))
  const view = show()
  expect((await screen.findByRole('alert')).textContent).toContain('Service unavailable.')
  fireEvent.click(button('Retry loading models')); await ready()
  view.unmount(); show(); await ready()
  expect(request.mock.calls.filter(([path, options]) => path === '/competency/workspace' && options?.cache === 'no-store').length).toBe(3)
})
it('shows an empty group without refetching and ignores obsolete workspace responses', async () => {
  let resolveFirst
  request.mockImplementationOnce(() => new Promise(resolve => { resolveFirst = resolve }))
  const view = show()
  await waitFor(() => expect(request).toHaveBeenCalledTimes(1))
  view.unmount(); show(); await ready()
  fireEvent.click(button('Milk & Latte Art 0 skills'))
  await screen.findByText('No skills yet')
  await act(async () => resolveFirst({ groups: [], skills: [], usage: [] }))
  expect(screen.queryByRole('heading', { name: 'Dosing' })).toBeNull()
  const panel = screen.getByRole('region', { name: 'Skills in selected competency group' })
  expect(within(panel).getByRole('heading', { name: 'Milk & Latte Art' })).toBeTruthy()
  expect(request.mock.calls.filter(([path]) => path === '/competency/workspace')).toHaveLength(2)
})

it('preserves the visible fallback selection when resetting filters without refetching', async () => {
  show(); await ready()
  fireEvent.click(button('Milk & Latte Art 0 skills'))
  fill('Search Groups or Skills', '  DOSING  ')
  expect(button('Espresso Preparation 1 skill').getAttribute('aria-pressed')).toBe('true')
  fireEvent.click(button('Reset Filters'))
  expect(button('Espresso Preparation 1 skill').getAttribute('aria-pressed')).toBe('true')
  expect(button('Milk & Latte Art 0 skills').getAttribute('aria-pressed')).toBe('false')
  expect(request.mock.calls.filter(([path]) => path === '/competency/workspace')).toHaveLength(1)
})

it('combines scale and search filters, provides no-results and keeps global totals', async () => {
  show(); await ready()
  const totals = screen.getByLabelText('Entire library totals').textContent
  fill('Filter by Scoring Scale', 'ZERO_TO_HUNDRED')
  expect(screen.getByText('No matching groups or skills')).toBeTruthy()
  expect(screen.getByLabelText('Entire library totals').textContent).toBe(totals)
  fireEvent.click(button('Reset Filters'))
  fill('Search Groups or Skills', 'unmatched query')
  expect(screen.getByText('No matching groups or skills')).toBeTruthy()
  fireEvent.click(button('Reset Filters'))
  expect(screen.getByRole('heading', { name: 'Dosing' })).toBeTruthy()
})
