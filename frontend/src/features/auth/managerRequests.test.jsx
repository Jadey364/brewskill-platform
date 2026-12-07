import { fireEvent, render, screen, waitFor, within } from '@testing-library/react'
import { expect, it, vi } from 'vitest'
import { AuthContext } from './authContext.js'
import ManagerRequestsPage from './ManagerRequestsPage.jsx'

it.each([['Approve', 'approve', 'APPROVED'], ['Reject', 'reject', 'REJECTED']])('targets the intended same-name applicant by username for %s', async (label, operation, status) => {
 const candidates = [{ id: 10, userId: 101, fullName: 'Same Name', username: 'first.applicant', email: null, createdAt: '2026-12-01T00:00:00Z', status: 'PENDING' }, { id: 20, userId: 102, fullName: 'Same Name', username: 'second.applicant', email: null, createdAt: '2026-12-01T00:00:00Z', status: 'PENDING' }]
 const request = vi.fn(async (path, input) => {
  if (input?.method === 'POST') return { ...candidates[1], status }
  const query = new URLSearchParams(path.split('?')[1]).get('search') || ''
  return candidates.filter(person => `${person.fullName} ${person.username}`.includes(query))
 })
 render(<AuthContext.Provider value={{ request }}><ManagerRequestsPage /></AuthContext.Provider>)
 await screen.findByText('@first.applicant'); expect(screen.getByText('@second.applicant')).toBeTruthy()
 fireEvent.change(screen.getByLabelText('Search applicants'), { target: { value: 'second.applicant' } })
 await waitFor(() => expect(request).toHaveBeenCalledWith('/auth/manager-requests?page=0&search=second.applicant'))
 fireEvent.click(await screen.findByRole('button', { name: `${label} Same Name (@second.applicant)` }))
 expect(within(screen.getByRole('dialog')).getByText('@second.applicant')).toBeTruthy()
 fireEvent.change(screen.getByLabelText(/^Decision reason/), { target: { value: 'Checked unique username' } })
 fireEvent.click(screen.getByRole('button', { name: 'Confirm decision' }))
 await waitFor(() => expect(request).toHaveBeenCalledWith(`/auth/manager-requests/20/${operation}`, expect.objectContaining({ method: 'POST' })))
 expect(request.mock.calls.some(([path]) => path.includes('/10/'))).toBe(false)
})
it('shows processed requests as read-only decisions with reviewer, time and reason', async () => {
 const request = vi.fn(async path => path.includes('status=') ? [{ id: 1, fullName: 'Candidate', status: 'REJECTED', createdAt: '2026-12-01T00:00:00Z', reviewedAt: '2026-12-07T00:00:00Z', reviewerId: 42, reason: 'Select training first' }] : [])
 render(<AuthContext.Provider value={{ request }}><ManagerRequestsPage /></AuthContext.Provider>)
 await screen.findByText('No pending requests')
 fireEvent.change(screen.getByLabelText('Request status'), { target: { value: 'PROCESSED' } })
 await screen.findByText('Select training first'); expect(screen.getByText('42')).toBeTruthy()
 expect(screen.queryByRole('button', { name: /Approve Candidate/ })).toBeNull()
 expect(request).toHaveBeenCalledWith('/auth/manager-requests?page=0&status=PROCESSED')
})
it('requires a confirmation reason and preserves committed success when refresh fails', async () => {
 const request = vi.fn().mockResolvedValueOnce([{ id: 3, fullName: 'Candidate', createdAt: '2026-12-01T00:00:00Z', status: 'PENDING' }]).mockResolvedValueOnce({ status: 'APPROVED' }).mockRejectedValueOnce(new Error('Refresh unavailable'))
 render(<AuthContext.Provider value={{ request }}><ManagerRequestsPage /></AuthContext.Provider>)
 fireEvent.click(await screen.findByRole('button', { name: 'Approve Candidate' }))
 expect(screen.getByRole('button', { name: 'Confirm decision' }).disabled).toBe(true)
 fireEvent.change(screen.getByLabelText(/Decision reason/), { target: { value: 'Business approval' } })
 fireEvent.click(screen.getByRole('button', { name: 'Confirm decision' }))
 await screen.findByText('Request approved. The user must sign in again.')
 await screen.findByText('Refresh unavailable')
 await waitFor(() => expect(request).toHaveBeenCalledWith('/auth/manager-requests/3/approve', expect.objectContaining({ body: '{"reason":"Business approval"}' })))
})
