import { fireEvent, render, screen } from '@testing-library/react'
import { createMemoryRouter, RouterProvider } from 'react-router-dom'
import { expect, it } from 'vitest'
import BackButton from './BackButton.jsx'

function show(props, entries = ['/unrelated', '/details']) {
  const router = createMemoryRouter([
    { path: '/unrelated', element: <h1>Unrelated page</h1> },
    { path: '/parent', element: <h1>Logical parent</h1> },
    { path: '/details', element: <BackButton {...props} /> },
  ], { initialEntries: entries, initialIndex: entries.length - 1 })
  render(<RouterProvider router={router} />)
  return router
}

it('uses an explicit logical parent even when unrelated history exists', async () => {
  const router = show({ to: '/parent' })
  fireEvent.click(screen.getByRole('link', { name: 'Back', exact: true }))
  await screen.findByRole('heading', { name: 'Logical parent' })
  expect(router.state.location.pathname).toBe('/parent')
})

it('keeps a pending explicit Back unavailable', () => {
  const router = show({ to: '/parent', disabled: true })
  const back = screen.getByRole('link', { name: 'Back', exact: true })
  expect(back.getAttribute('aria-disabled')).toBe('true')
  fireEvent.click(back)
  expect(router.state.location.pathname).toBe('/details')
})

it('preserves canonical history behavior for existing fallback callers', async () => {
  const original = window.history.state
  window.history.replaceState({ idx: 1 }, '')
  try {
    const router = show({ fallbackTo: '/parent' })
    fireEvent.click(screen.getByRole('button', { name: 'Back', exact: true }))
    await screen.findByRole('heading', { name: 'Unrelated page' })
    expect(router.state.location.pathname).toBe('/unrelated')
  } finally { window.history.replaceState(original, '') }
})
