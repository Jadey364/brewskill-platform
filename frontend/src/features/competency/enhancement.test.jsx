import { act, fireEvent, render, screen, within } from '@testing-library/react'
import { expect, it, vi } from 'vitest'
import { createMemoryRouter, RouterProvider } from 'react-router-dom'
import { effectiveActive, libraryView } from './library.js'
import SkillDialog from './SkillDialog.jsx'
import GroupDialog from './GroupDialog.jsx'
import DefinitionActionDialog from './DefinitionActionDialog.jsx'

const groups = [{ id: 1, name: 'Espresso', status: 'ACTIVE', createdAt: null }, { id: 2, name: 'Milk', status: 'ARCHIVED', createdAt: '2026-12-05T00:00:00Z' }]
const skills = [{ id: 10, groupId: 1, name: 'Grinding', status: 'ACTIVE', scoringScale: 'ONE_TO_FIVE' }, { id: 11, groupId: 1, name: 'Dosing', status: 'ARCHIVED', scoringScale: 'ZERO_TO_HUNDRED' }, { id: 12, groupId: 2, name: 'Steaming', status: 'ACTIVE', scoringScale: 'ONE_TO_FIVE' }]
it('searches skill names case-insensitively with trimmed input and retains parent context', () => {
  const result = libraryView(groups, skills, { query: ' GRINDING ' })
  expect(result.map(g => g.name)).toEqual(['Espresso'])
  expect(result[0].visibleSkills.map(s => s.name)).toEqual(['Grinding'])
})
it('combines group matches, effective lifecycle, scale and sorting without changing source data', () => {
  expect(libraryView(groups, skills, { status: 'ARCHIVED', scale: 'ONE_TO_FIVE' }).map(g => g.name)).toEqual(['Milk'])
  expect(libraryView(groups, skills, { query: 'espresso', sort: 'NAME_DESC' })[0].visibleSkills.map(s => s.name)).toEqual(['Grinding', 'Dosing'])
  expect(libraryView(groups, skills, { query: 'absent' })).toEqual([])
  expect(skills.map(s => s.id)).toEqual([10, 11, 12])
  expect(effectiveActive(skills[2], groups[1])).toBe(false)
})
it.each(['CREATED', 'UPDATED'])('sorts known %s timestamps first with stable legacy fallback', sort => {
  const dated = groups.map(g => ({ ...g, updatedAt: g.createdAt }))
  expect(libraryView(dated, skills, { sort }).map(g => g.id)).toEqual([2, 1])
})
it('persists criterion ordering with the same IDs and descriptions', async () => {
  const save = vi.fn().mockResolvedValue(undefined)
  render(<SkillDialog skill={{ name: 'Dosing', version: 3, scoringScale: 'ONE_TO_FIVE', criteria: [{ id: 1, name: 'Accuracy', description: 'Observe dose' }, { id: 2, name: 'Workflow', description: '' }] }} groupName="Espresso" onSave={save} onClose={vi.fn()} />)
  expect(screen.getByRole('button', { name: 'Move Criterion 1 Up' }).disabled).toBe(true)
  expect(screen.getByRole('button', { name: 'Move Criterion 2 Down' }).disabled).toBe(true)
  fireEvent.click(screen.getByRole('button', { name: 'Move Criterion 2 Up' }))
  expect(screen.getByLabelText(/Criterion 1 Name/).value).toBe('Workflow')
  await act(async () => fireEvent.click(screen.getByRole('button', { name: 'Save' })))
  expect(save.mock.calls[0][0].criteria).toEqual([{ id: 2, name: 'Workflow', description: '' }, { id: 1, name: 'Accuracy', description: 'Observe dose' }])
  expect(save.mock.calls[0][0].version).toBe(3)
})
it('protects dirty forms on Cancel, keeps input and discards only on explicit confirmation', () => {
  const close = vi.fn()
  render(<GroupDialog onSave={vi.fn()} onClose={close} />)
  fireEvent.change(screen.getByLabelText(/Group Name/), { target: { value: 'Unsaved group' } })
  fireEvent.click(screen.getByRole('button', { name: 'Cancel' }))
  expect(close).not.toHaveBeenCalled()
  fireEvent.click(screen.getByRole('button', { name: 'Keep Editing' }))
  expect(screen.getByLabelText(/Group Name/).value).toBe('Unsaved group')
  fireEvent.click(screen.getByRole('button', { name: 'Cancel' }))
  fireEvent.click(screen.getByRole('button', { name: 'Discard Changes' }))
  expect(close).toHaveBeenCalledTimes(1)
})
it('rejects duplicate criterion names before making a request', () => {
  const save = vi.fn()
  render(<SkillDialog groupName="Espresso" onSave={save} onClose={vi.fn()} />)
  fireEvent.change(screen.getByLabelText(/Skill Name/), { target: { value: 'Dosing' } })
  fireEvent.change(screen.getByLabelText(/Criterion 1 Name/), { target: { value: 'Accuracy' } })
  fireEvent.click(screen.getByRole('button', { name: '+ Add Criterion' }))
  fireEvent.change(screen.getByLabelText(/Criterion 2 Name/), { target: { value: ' accuracy ' } })
  fireEvent.click(screen.getByRole('button', { name: 'Save' }))
  expect(screen.getByRole('alert').textContent).toContain('unique within a skill')
  expect(save).not.toHaveBeenCalled()
})

it('blocks route and browser-history navigation until the dirty form is explicitly discarded', async () => {
  const router = createMemoryRouter([{ path: '/edit', element: <GroupDialog onSave={vi.fn()} onClose={vi.fn()} /> }, { path: '/next', element: <h1>Next page</h1> }], { initialEntries: ['/next', '/edit'] })
  render(<RouterProvider router={router} />)
  fireEvent.change(screen.getByLabelText(/Group Name/), { target: { value: 'Unsaved group' } })
  await act(async () => router.navigate(-1))
  expect(screen.getByRole('heading', { name: 'Leave with unsaved changes?' })).toBeTruthy()
  fireEvent.click(screen.getByRole('button', { name: 'Keep Editing' }))
  expect(router.state.location.pathname).toBe('/edit')
  expect(screen.getByLabelText(/Group Name/).value).toBe('Unsaved group')
  await act(async () => router.navigate('/next'))
  fireEvent.click(screen.getByRole('button', { name: 'Discard Changes' }))
  expect(await screen.findByRole('heading', { name: 'Next page' })).toBeTruthy()
})
it('requires complete meaningful scoring guides while allowing legacy empty guides', () => {
  const save = vi.fn()
  render(<SkillDialog groupName="Espresso" onSave={save} onClose={vi.fn()} />)
  fireEvent.change(screen.getByLabelText(/Skill Name/), { target: { value: 'Dosing' } })
  fireEvent.change(screen.getByLabelText(/Criterion 1 Name/), { target: { value: 'Accuracy' } })
  fireEvent.click(screen.getByText('Scoring Guide for Criterion 1 · Optional'))
  fireEvent.click(screen.getByRole('button', { name: 'Configure Scoring Guide' }))
  fireEvent.click(screen.getByRole('button', { name: 'Save' }))
  expect(screen.getByRole('alert').textContent).toContain('complete ordered coverage')
  expect(save).not.toHaveBeenCalled()
})
it('blocks destructive actions with explanations and preserves duplication input on failure', async () => {
  const submit = vi.fn().mockRejectedValue(new Error('Name already exists.'))
  const view = render(<DefinitionActionDialog action="Delete" kind="Group" record={{ name: 'Espresso', version: 0 }} blockers={['Contains archived skills.']} onSubmit={submit} onClose={vi.fn()} />)
  expect(screen.getByRole('button', { name: 'Delete Group' }).disabled).toBe(true)
  expect(screen.getByRole('alert').textContent).toContain('archived skills')
  view.unmount()
  render(<DefinitionActionDialog action="Duplicate" kind="Group" record={{ name: 'Espresso', version: 0 }} onSubmit={submit} onClose={vi.fn()} />)
  const dialog = screen.getByRole('dialog')
  fireEvent.change(within(dialog).getByLabelText(/New Group Name/), { target: { value: 'Independent group' } })
  await act(async () => fireEvent.click(screen.getByRole('button', { name: 'Duplicate Group' })))
  expect(screen.getByLabelText(/New Group Name/).value).toBe('Independent group')
  expect(submit).toHaveBeenCalledWith({ name: 'Independent group', version: 0 })
})
