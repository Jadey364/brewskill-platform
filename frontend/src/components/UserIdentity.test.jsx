import { fireEvent, render, screen, within } from '@testing-library/react'
import { expect, it, vi } from 'vitest'
import { AuthContext } from '../features/auth/authContext.js'
import UserIdentity from './UserIdentity.jsx'
import TrainerSelector from '../features/training/TrainerSelector.jsx'
import BaristaAssignmentDialog from '../features/training/BaristaAssignmentDialog.jsx'

const users = [{ id: 21, fullName: 'Same Name', username: 'first.user', email: null }, { id: 22, fullName: 'Same Name', username: 'second.user', email: null }]
function show(content) { return render(<AuthContext.Provider value={{ request: vi.fn() }}>{content}</AuthContext.Provider>) }
it('renders a private-avatar fallback without an authentication provider or a new read permission', () => {
  render(<UserIdentity user={{ fullName: 'Same Name', username: 'first.user', avatarUrl: '/api/auth/me/avatar' }} />)
  expect(screen.getByLabelText('Same Name initials')).toBeTruthy()
  expect(screen.queryByRole('img')).toBeNull()
})
it('distinguishes duplicate full names without email and uses existing avatar initials', () => {
  show(<>{users.map(user => <UserIdentity key={user.id} user={user} compact />)}</>)
  expect(screen.getAllByText('Same Name')).toHaveLength(2)
  expect(screen.getByText('@first.user')).toBeTruthy()
  expect(screen.getByText('@second.user')).toBeTruthy()
  expect(screen.getAllByLabelText('Same Name initials')).toHaveLength(2)
  expect(screen.queryByText(/email/i)).toBeNull()
})
it('falls back after a permitted avatar fails and does not invent a missing username', () => {
  show(<UserIdentity user={{ fullName: 'Same Name', avatarUrl: 'https://example.test/avatar.png' }} />)
  fireEvent.error(screen.getByRole('img'))
  expect(screen.getByLabelText('Same Name initials')).toBeTruthy()
  expect(screen.getByText('Username unavailable')).toBeTruthy()
})
it('selects the intended Trainer ID when full names are identical and searches by username', async () => {
  const service = { options: vi.fn(async (_kind, query) => ({ items: users.filter(user => `${user.fullName} ${user.username}`.toLowerCase().includes(query.search.toLowerCase())), totalPages: 1 })) }
  const onChange = vi.fn()
  show(<TrainerSelector service={service} selected={users[0]} onChange={onChange} />)
  await screen.findByRole('option', { name: 'Same Name (@second.user)' })
  fireEvent.change(screen.getByLabelText(/Responsible Trainer/), { target: { value: '22' } })
  expect(onChange).toHaveBeenCalledWith(users[1])
  fireEvent.change(screen.getByLabelText('Search Trainers'), { target: { value: 'second.user' } })
  await screen.findByRole('option', { name: 'Same Name (@second.user)' })
  expect(service.options).toHaveBeenLastCalledWith('trainers', expect.objectContaining({ search: 'second.user' }))
  expect(screen.getByText('@first.user')).toBeTruthy()
})
it('confirms the intended Barista ID when full names are identical and supports name/username search', async () => {
  const service = { options: vi.fn(async (_kind, query) => ({ items: users.filter(user => `${user.fullName} ${user.username}`.toLowerCase().includes(query.search.toLowerCase())), totalPages: 1, totalElements: 2 })) }
  const confirm = vi.fn()
  show(<BaristaAssignmentDialog service={service} selected={[]} onConfirm={confirm} onCancel={vi.fn()} />)
  fireEvent.click(await screen.findByRole('checkbox', { name: 'Same Name (@second.user)' }))
  fireEvent.change(screen.getByLabelText('Search Baristas'), { target: { value: 'first.user' } })
  await screen.findByRole('checkbox', { name: 'Same Name (@first.user)' })
  fireEvent.click(screen.getByRole('button', { name: 'Confirm selection' }))
  expect(confirm).toHaveBeenCalledWith([users[1]])
  expect(within(screen.getByRole('dialog')).queryByText(/Email not provided/)).toBeNull()
})
