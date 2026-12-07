import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { expect, it, vi } from 'vitest'
import { AuthContext } from '../auth/authContext.js'
import AuditLogsPage from './AuditLogsPage.jsx'
it('displays immutable audit records and applies bounded query filters', async () => {
 const request = vi.fn().mockResolvedValue({ items: [{ id: 1, action: 'LOCK', actorName: 'Administrator', actorId: 1, targetName: 'Example User', targetId: 2, occurredAt: '2026-12-07T00:00:00Z', reason: 'Safety review', beforeValue: 'ACTIVE', afterValue: 'LOCKED' }], totalElements: 1, totalPages: 1 })
 render(<AuthContext.Provider value={{ request }}><AuditLogsPage /></AuthContext.Provider>)
 expect(await screen.findByText('Safety review')).toBeTruthy()
 expect(screen.getByText('ACTIVE / LOCKED')).toBeTruthy()
 expect(screen.queryByRole('button', { name: /delete|edit/i })).toBeNull()
 fireEvent.change(screen.getByLabelText('Search audit log'), { target: { value: 'Example' } })
 fireEvent.change(screen.getByLabelText('Administrative action'), { target: { value: 'LOCK' } })
 fireEvent.change(screen.getByLabelText('Target ID'), { target: { value: '2' } })
 fireEvent.click(screen.getByRole('button', { name: 'Filter audit log' }))
 await waitFor(() => expect(request).toHaveBeenLastCalledWith('/users/audit-logs?page=0&size=50&search=Example&action=LOCK&target=2', { cache: 'no-store' }))
})
it('keeps account activity scoped and supports retry without inventing history', async () => {
 const request = vi.fn().mockRejectedValueOnce(new Error('Unavailable')).mockResolvedValue({ items: [], totalElements: 0, totalPages: 0 })
 render(<AuthContext.Provider value={{ request }}><AuditLogsPage targetId={2} /></AuthContext.Provider>)
 expect((await screen.findByRole('alert')).textContent).toContain('Unavailable')
 expect(screen.queryByLabelText('Target ID')).toBeNull()
 fireEvent.click(screen.getByRole('button', { name: 'Retry audit log' }))
 await screen.findByText('No recorded administrative activity')
 expect(request).toHaveBeenLastCalledWith('/users/audit-logs?page=0&size=50&target=2', { cache: 'no-store' })
})
