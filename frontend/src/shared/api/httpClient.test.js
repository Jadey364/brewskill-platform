import { afterEach, expect, it, vi } from 'vitest'
import { apiRequest, ApiError } from './httpClient.js'

afterEach(() => vi.unstubAllGlobals())

it('unwraps a success envelope and uses same-origin credentials', async () => {
  const fetch = vi.fn().mockResolvedValue({ ok: true, json: async () => ({ success: true, data: { status: 'UP' } }) })
  vi.stubGlobal('fetch', fetch)
  expect(await apiRequest('/health')).toEqual({ status: 'UP' })
  expect(fetch).toHaveBeenCalledWith('/api/health', expect.objectContaining({ credentials: 'same-origin' }))
})
it('preserves a denied-request status without pretending to be logged in', async () => {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: false, status: 403, json: async () => ({ success: false, code: 'FORBIDDEN', message: 'Access is denied.' }) }))
  await expect(apiRequest('/users')).rejects.toMatchObject({ status: 403, code: 'FORBIDDEN' })
})
it('reports an unreachable server', async () => {
  vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new Error('network')))
  await expect(apiRequest('/health')).rejects.toBeInstanceOf(ApiError)
})
it('reports malformed server content', async () => {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: true, status: 200, json: async () => { throw new Error('invalid JSON') } }))
  await expect(apiRequest('/health')).rejects.toMatchObject({ code: 'INVALID_RESPONSE' })
})
