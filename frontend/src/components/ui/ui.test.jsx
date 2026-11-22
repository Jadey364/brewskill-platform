import { expect, it, vi } from 'vitest'
import { fireEvent, render, screen, within } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { useState } from 'react'
import { Alert, Badge, Button, Card, Checkbox, Dialog, EmptyState, Input, LoadingSpinner, PageHeader, Select, Table, Tabs, Textarea } from './index.js'

it('disables loading actions and prevents disabled links from navigating', () => {
  const onClick = vi.fn()
  render(<MemoryRouter><Button loading onClick={onClick}>Saving</Button><Button to="/workspace/barista" disabled onClick={onClick}>Unavailable link</Button></MemoryRouter>)
  const button = screen.getByRole('button', { name: 'Saving' })
  expect(button.disabled).toBe(true)
  expect(button.getAttribute('aria-busy')).toBe('true')
  fireEvent.click(button)
  fireEvent.click(screen.getByRole('link'))
  expect(onClick).not.toHaveBeenCalled()
  expect(screen.getByRole('link').getAttribute('aria-disabled')).toBe('true')
})

it('connects field labels, hints and errors to their controls', () => {
  render(<><Input label="Name" hint="Use a short name." error="Name is required." required /><Textarea label="Notes" disabled /><Select label="Size"><option>Standard</option></Select><Checkbox label="Show hints" hint="Optional preference" /></>)
  const input = screen.getByLabelText('Name', { exact: false })
  expect(input.required).toBe(true)
  expect(input.getAttribute('aria-invalid')).toBe('true')
  const descriptions = input.getAttribute('aria-describedby').split(' ').map(id => document.getElementById(id).textContent)
  expect(descriptions).toEqual(['Use a short name.', 'Name is required.'])
  expect(screen.getByLabelText('Notes').disabled).toBe(true)
  expect(screen.getByRole('combobox', { name: 'Size' })).toBeTruthy()
  fireEvent.click(screen.getByRole('checkbox', { name: 'Show hints' }))
  expect(screen.getByRole('checkbox').checked).toBe(true)
})

it('uses arrows, Home and End to activate tabs while skipping unavailable items', () => {
  render(<Tabs label="Panels" items={[
    { value: 'one', label: 'One', content: 'First content' },
    { value: 'skip', label: 'Unavailable', disabled: true, content: 'Hidden content' },
    { value: 'two', label: 'Two', content: 'Second content' },
  ]} />)
  const one = screen.getByRole('tab', { name: 'One' })
  const two = screen.getByRole('tab', { name: 'Two' })
  one.focus()
  fireEvent.keyDown(one, { key: 'ArrowRight' })
  expect(document.activeElement).toBe(two)
  expect(two.getAttribute('aria-selected')).toBe('true')
  expect(screen.getByRole('tabpanel').textContent).toBe('Second content')
  expect(document.getElementById(two.getAttribute('aria-controls'))).toBe(screen.getByRole('tabpanel'))
  fireEvent.keyDown(two, { key: 'Home' })
  expect(one.getAttribute('aria-selected')).toBe('true')
  fireEvent.keyDown(one, { key: 'End' })
  expect(two.getAttribute('aria-selected')).toBe('true')
  fireEvent.keyDown(two, { key: 'ArrowRight' })
  expect(one.getAttribute('aria-selected')).toBe('true')
})

it('supports controlled tabs without silently overriding the parent state', () => {
  const change = vi.fn()
  render(<Tabs label="Controlled panels" value="a" onValueChange={change} items={[{ value: 'a', label: 'Alpha', content: 'A' }, { value: 'b', label: 'Beta', content: 'B' }]} />)
  fireEvent.click(screen.getByRole('tab', { name: 'Beta' }))
  expect(change).toHaveBeenCalledWith('b')
  expect(screen.getByRole('tab', { name: 'Alpha' }).getAttribute('aria-selected')).toBe('true')
})

it('labels dialogs, requests dismissal on cancel and restores focus and body scrolling', () => {
  function Example() {
    const [open, setOpen] = useState(false)
    return <><Button onClick={() => setOpen(true)}>Open</Button><Dialog open={open} onClose={() => setOpen(false)} title="Confirm example" description="Example description"><Input label="Dialog input" /></Dialog></>
  }
  render(<Example />)
  const opener = screen.getByRole('button', { name: 'Open' })
  opener.focus()
  fireEvent.click(opener)
  const dialog = screen.getByRole('dialog', { name: 'Confirm example' })
  expect(document.getElementById(dialog.getAttribute('aria-describedby')).textContent).toBe('Example description')
  expect(dialog.contains(document.activeElement)).toBe(true)
  expect(document.body.style.overflow).toBe('hidden')
  fireEvent(dialog, new Event('cancel', { bubbles: false, cancelable: true }))
  expect(screen.queryByRole('dialog')).toBeNull()
  expect(document.activeElement).toBe(opener)
  expect(document.body.style.overflow).toBe('')
})

it('gives table headers and scroll region meaningful semantics', () => {
  const { rerender } = render(<Table caption="Example inventory" columns={[{ key: 'name', header: 'Name', rowHeader: true }]} rows={[{ id: 1, name: 'Button' }]} />)
  expect(screen.getByRole('region', { name: 'Example inventory' }).tabIndex).toBe(0)
  expect(screen.getByRole('columnheader', { name: 'Name' }).getAttribute('scope')).toBe('col')
  expect(screen.getByRole('rowheader', { name: 'Button' }).getAttribute('scope')).toBe('row')
  rerender(<Table caption="Example inventory" columns={[{ key: 'name', header: 'Name' }]} rows={[]} />)
  expect(screen.getByText('No items to display.')).toBeTruthy()
})

it('communicates feedback in text and supports alert dismissal', () => {
  const dismiss = vi.fn()
  render(<><Alert tone="error" title="Check this" onDismiss={dismiss}>Review the field.</Alert><Badge tone="success">Complete</Badge><LoadingSpinner label="Loading inventory" /></>)
  expect(screen.getByRole('alert').textContent).toContain('Review the field.')
  expect(screen.getByText('Complete')).toBeTruthy()
  expect(screen.getByRole('status').textContent).toContain('Loading inventory')
  fireEvent.click(screen.getByRole('button', { name: 'Dismiss message' }))
  expect(dismiss).toHaveBeenCalledOnce()
})

it('renders content primitives with a page title and a useful empty-state action', () => {
  const action = vi.fn()
  render(<><PageHeader title="Example page" description="Page context" /><Card title="Example section"><EmptyState title="Nothing here yet" description="Start with an example." action={<Button onClick={action}>Start</Button>} /></Card></>)
  expect(screen.getByRole('heading', { level: 1, name: 'Example page' })).toBeTruthy()
  const section = screen.getByRole('region', { name: 'Example section' })
  fireEvent.click(within(section).getByRole('button', { name: 'Start' }))
  expect(action).toHaveBeenCalledOnce()
})
