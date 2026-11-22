import { expect, it } from 'vitest'
import { fireEvent, render, screen } from '@testing-library/react'
import { createMemoryRouter, RouterProvider } from 'react-router-dom'
import { routes } from './routes.jsx'

window.matchMedia = query => ({
  matches: true,
  media: query,
  addEventListener() {},
  removeEventListener() {},
})

function renderRoute(path) {
  const router = createMemoryRouter(routes, { initialEntries: [path] })
  return { router, ...render(<RouterProvider router={router} />) }
}

it('redirects the application root to the Barista dashboard with sample metrics', () => {
  renderRoute('/')
  expect(screen.getByRole('heading', { level: 1, name: 'Barista dashboard' })).toBeTruthy()
  expect(screen.getByText('Competency overview')).toBeTruthy()
  expect(screen.getByText('Sample data')).toBeTruthy()
  expect(screen.queryByText('Design System')).toBeNull()
})

it('shows role-specific Trainer assessment and analytics areas', () => {
  renderRoute('/workspace/trainer')
  expect(screen.getByRole('heading', { level: 1, name: 'Trainer dashboard' })).toBeTruthy()
  expect(screen.getByRole('link', { name: 'Pending Assessments' }).getAttribute('href')).toBe('/workspace/trainer/assessments/pending')
  expect(screen.getByRole('link', { name: 'Barista Progress' }).getAttribute('href')).toBe('/workspace/trainer/analytics/baristas')
})

it('shows Manager user management and opens a sample user detail', async () => {
  renderRoute('/workspace/manager/users')
  fireEvent.click(screen.getAllByRole('link', { name: 'View details' })[0])
  expect(await screen.findByRole('heading', { level: 1, name: 'User details' })).toBeTruthy()
  expect(screen.getByText('linh@example.test')).toBeTruthy()
})

it('keeps practice file selection local and sends no upload', () => {
  renderRoute('/workspace/barista/practice/submissions/new')
  expect(screen.getByLabelText('Image or video evidence')).toBeTruthy()
  expect(screen.getByLabelText('Image or video evidence').getAttribute('accept')).toBe('image/jpeg,video/mp4')
  fireEvent.click(screen.getByRole('button', { name: 'Check submission fields' }))
  expect(screen.getByRole('status').textContent).toContain('No evidence was uploaded or saved')
})

it('keeps login nonfunctional and treats the removed showcase path as not found', () => {
  const { unmount } = renderRoute('/login')
  expect(screen.getByText(/does not authenticate users/i)).toBeTruthy()
  expect(screen.queryByRole('button', { name: /google|register|role/i })).toBeNull()
  unmount()

  renderRoute('/ui')
  expect(screen.getByRole('heading', { level: 1, name: 'Page not found' })).toBeTruthy()
})
