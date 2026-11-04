import { afterEach, expect, it, vi } from 'vitest'
import { fireEvent, render, screen, within } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import DashboardPreview from './DashboardPreview.jsx'
import ExampleForm from './ExampleForm.jsx'
import DesignSystemPage from './DesignSystemPage.jsx'

afterEach(() => vi.unstubAllGlobals())

function setDesktop(matches) {
  vi.stubGlobal('matchMedia', vi.fn(() => ({ matches, addEventListener: vi.fn(), removeEventListener: vi.fn() })))
}

it('checks the example form locally and gives an actionable field error', () => {
  render(<ExampleForm />)
  const name = screen.getByLabelText('Preview name', { exact: false })
  fireEvent.change(name, { target: { value: '' } })
  fireEvent.click(screen.getByRole('button', { name: 'Check example form' }))
  expect(name.getAttribute('aria-invalid')).toBe('true')
  expect(screen.getByText('Enter a preview name.')).toBeTruthy()
  fireEvent.change(name, { target: { value: 'Example' } })
  fireEvent.click(screen.getByRole('button', { name: 'Check example form' }))
  expect(screen.getByRole('status').textContent).toContain('Nothing has been saved.')
  expect(name.getAttribute('aria-invalid')).toBeNull()
})

it('shows the real component gallery in the public layout', () => {
  render(<MemoryRouter initialEntries={['/ui']}><DesignSystemPage /></MemoryRouter>)
  expect(screen.getByRole('heading', { level: 1, name: 'One language. Every workspace.' })).toBeTruthy()
  expect(screen.getByRole('navigation', { name: 'Public navigation' })).toBeTruthy()
  expect(screen.getByRole('table', { name: 'Component inventory' })).toBeTruthy()
  fireEvent.click(screen.getByRole('button', { name: 'Open example dialog' }))
  expect(screen.getByRole('dialog', { name: 'A moment of focus' })).toBeTruthy()
  fireEvent.click(screen.getByRole('button', { name: 'Got it' }))
  expect(screen.queryByRole('dialog')).toBeNull()
})

it('opens and closes mobile navigation and restores the trigger focus', () => {
  setDesktop(false)
  render(<MemoryRouter initialEntries={['/ui/dashboard']}><DashboardPreview /></MemoryRouter>)
  const trigger = screen.getByRole('button', { name: 'Open navigation' })
  expect(screen.queryByRole('navigation', { name: 'Workspace navigation' })).toBeNull()
  trigger.focus()
  fireEvent.click(trigger)
  const drawer = screen.getByRole('dialog', { name: 'Workspace navigation' })
  expect(within(drawer).getByRole('navigation', { name: 'Workspace navigation' })).toBeTruthy()
  expect(trigger.getAttribute('aria-expanded')).toBe('true')
  expect(trigger.getAttribute('aria-controls')).toBe(drawer.id)
  fireEvent.click(within(drawer).getByRole('link', { name: 'Component library' }))
  expect(screen.queryByRole('dialog')).toBeNull()
  expect(trigger.getAttribute('aria-expanded')).toBe('false')
  expect(document.activeElement).toBe(trigger)
})

it('provides desktop navigation and a keyboard-dismissible preview user disclosure', () => {
  setDesktop(true)
  render(<MemoryRouter initialEntries={['/ui/dashboard']}><DashboardPreview /></MemoryRouter>)
  expect(screen.getByRole('navigation', { name: 'Workspace navigation' })).toBeTruthy()
  expect(screen.queryByRole('button', { name: 'Open navigation' })).toBeNull()
  const summary = screen.getByLabelText('Open preview user menu')
  const details = summary.closest('details')
  details.open = true
  fireEvent.keyDown(summary, { key: 'Escape' })
  expect(details.open).toBe(false)
  expect(document.activeElement).toBe(summary)
  expect(screen.getByText(/all eight use cases remain planned/)).toBeTruthy()
})
