import { afterEach, expect, it, vi } from 'vitest'
import { authService } from './service.js'

afterEach(() => vi.unstubAllGlobals())

it.each([
  ['register', { fullName: 'New', username: 'new.user', email: 'new@example.test', password: 'Only a test password!' }, '/auth/register'],
])('uses existing CSRF protection for %s', async (operation, input, path) => {
  const fetch = vi.fn().mockResolvedValueOnce({ ok: true, json: async () => ({ success: true, data: { token: 'masked-csrf', headerName: 'X-XSRF-TOKEN' } }) })
    .mockResolvedValueOnce({ ok: true, json: async () => ({ success: true, data: { message: 'Accepted' } }) })
  vi.stubGlobal('fetch', fetch)
  await authService[operation](input)
  expect(fetch.mock.calls[1][0]).toBe(`/api${path}`)
  expect(fetch.mock.calls[1][1].headers['X-XSRF-TOKEN']).toBe('masked-csrf')
  expect(fetch.mock.calls[1][1].credentials).toBe('same-origin')
})

it('obtains CSRF before login and sends the indicated header without persisting credentials', async () => {
  const fetch = vi.fn()
    .mockResolvedValueOnce({ ok: true, json: async () => ({ success: true, data: { token: 'masked-csrf', headerName: 'X-XSRF-TOKEN' } }) })
    .mockResolvedValueOnce({ ok: true, json: async () => ({ success: true, data: { accessToken: 'test-token' } }) })
  vi.stubGlobal('fetch', fetch)
  expect(await authService.signIn('example.user', 'Test password!')).toEqual({ accessToken: 'test-token' })
  expect(fetch.mock.calls[0][0]).toBe('/api/auth/csrf')
  expect(fetch.mock.calls[1]).toEqual(['/api/auth/login', expect.objectContaining({
    method: 'POST', credentials: 'same-origin',
    headers: expect.objectContaining({ 'X-XSRF-TOKEN': 'masked-csrf', 'Content-Type': 'application/json' }),
    body: JSON.stringify({ identifier: 'example.user', password: 'Test password!' }),
  })])
})

it('submits the access token only as a bearer header when verifying identity', async () => {
  const fetch = vi.fn().mockResolvedValue({ ok: true, json: async () => ({ success: true, data: { userId: 1 } }) })
  vi.stubGlobal('fetch', fetch)
  await authService.currentUser('test-token')
  expect(fetch).toHaveBeenCalledWith('/api/auth/me', expect.objectContaining({ headers: expect.objectContaining({ Authorization: 'Bearer test-token' }) }))
  expect(fetch.mock.calls[0][1].accessToken).toBeUndefined()
})

it('submits restricted role choices with CSRF and only the onboarding header', async () => {
 const fetch = vi.fn().mockResolvedValueOnce({ ok: true, json: async () => ({ success: true, data: { token: 'csrf', headerName: 'X-XSRF-TOKEN' } }) })
  .mockResolvedValueOnce({ ok: true, json: async () => ({ success: true, data: {} }) })
 vi.stubGlobal('fetch', fetch)
 await authService.selectRoles('restricted', ['BARISTA'])
 expect(fetch.mock.calls[1][0]).toBe('/api/auth/onboarding/roles')
 expect(fetch.mock.calls[1][1].headers).toEqual(expect.objectContaining({ 'X-Onboarding-Token': 'restricted', 'X-XSRF-TOKEN': 'csrf' }))
 expect(fetch.mock.calls[1][1].headers.Authorization).toBeUndefined()
})
