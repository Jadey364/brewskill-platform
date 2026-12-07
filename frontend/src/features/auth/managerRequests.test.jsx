import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { expect, it, vi } from 'vitest'
import { AuthContext } from './authContext.js'
import ManagerRequestsPage from './ManagerRequestsPage.jsx'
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
