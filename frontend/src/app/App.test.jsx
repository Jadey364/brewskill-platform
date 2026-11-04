import { expect, it } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import App from './App.jsx'
import NotFound from './NotFound.jsx'

it('identifies BrewSkill and accurately describes the scaffold status', () => {
  render(<MemoryRouter><App /></MemoryRouter>)
  expect(screen.getByRole('heading', { name: 'BrewSkill', level: 1 })).toBeTruthy()
  expect(screen.getByText('Web-Based Barista Training & Competency Assessment Platform')).toBeTruthy()
  expect(screen.getByText(/use cases are planned/)).toBeTruthy()
  expect(screen.getByRole('link', { name: 'BrewSkill home' }).getAttribute('href')).toBe('/')
})

it('offers a home route for an unknown page', () => {
  render(<MemoryRouter><NotFound /></MemoryRouter>)
  expect(screen.getByRole('heading', { name: 'Page not found' })).toBeTruthy()
  expect(screen.getByRole('link', { name: 'Return to BrewSkill' }).getAttribute('href')).toBe('/')
})
