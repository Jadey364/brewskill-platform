import { fireEvent, render, screen } from '@testing-library/react'
import { expect, it, vi } from 'vitest'
import { Button, DateTime, Dialog, Table, TruncatedText } from './index.js'

it('exposes the complete truncated value to keyboard users and dismisses its tooltip with Escape', () => {
  const value = '@a.very.long.username.that.must.remain.available'
  render(<TruncatedText value={value} />)
  const text = screen.getByTitle(value)
  expect(text.textContent).toBe(value)
  fireEvent.focus(text)
  expect(screen.getByRole('tooltip').textContent).toBe(value)
  expect(text.getAttribute('aria-describedby')).toBe(screen.getByRole('tooltip').id)
  fireEvent.keyDown(text, { key: 'Escape' })
  expect(screen.queryByRole('tooltip')).toBeNull()
})

it('preserves full action names, handlers and raw time values in dense tables', () => {
  const click = vi.fn()
  const timestamp = '2026-12-08T03:00:00Z'
  render(<Table caption="Readability regression" columns={[
    { key: 'name', header: 'Long name', rowHeader: true },
    { key: 'date', header: 'Last login', layout: 'timestamp', render: () => <DateTime value={timestamp} withTime /> },
    { key: 'actions', header: 'Actions', layout: 'actions', render: () => <Button onClick={click}>View all details for this long account name</Button> },
  ]} rows={[{ id: 1, name: 'A long full name with several natural word boundaries' }]} />)
  expect(screen.getByTitle(timestamp).getAttribute('datetime')).toBe(timestamp)
  fireEvent.click(screen.getByRole('button', { name: 'View all details for this long account name' }))
  expect(click).toHaveBeenCalledOnce()
  expect(screen.getByRole('rowheader').textContent).toBe('A long full name with several natural word boundaries')
})

it('keeps full-value tooltips inside a modal so they remain visible in the native top layer', () => {
  render(<Dialog open onClose={vi.fn()} title="Account review"><TruncatedText value="@a.long.username.inside.a.dialog" /></Dialog>)
  fireEvent.focus(screen.getByTitle('@a.long.username.inside.a.dialog'))
  expect(screen.getByRole('dialog').contains(screen.getByRole('tooltip'))).toBe(true)
})
