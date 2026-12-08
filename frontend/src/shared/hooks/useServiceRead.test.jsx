import { act, renderHook, waitFor } from '@testing-library/react'
import { expect, it, vi } from 'vitest'
import { useServiceRead } from './useServiceRead.js'

function deferred() {
  let resolve
  let reject
  const promise = new Promise((yes, no) => { resolve = yes; reject = no })
  return { promise, resolve, reject }
}

it('keeps the latest result when an earlier request completes later', async () => {
  const first = deferred()
  const second = deferred()
  const service = { read: vi.fn(id => id === 1 ? first.promise : second.promise) }
  const { result, rerender } = renderHook(({ id }) => useServiceRead(service, 'read', [id]), { initialProps: { id: 1 } })
  await waitFor(() => expect(service.read).toHaveBeenCalledWith(1))
  rerender({ id: 2 })
  expect(result.current.loading).toBe(true)
  await waitFor(() => expect(service.read).toHaveBeenCalledWith(2))
  await act(async () => { second.resolve('latest') })
  expect(result.current.data).toBe('latest')
  await act(async () => { first.resolve('stale') })
  expect(result.current.data).toBe('latest')
  expect(result.current.loading).toBe(false)
})

it('exposes errors and retries the same request without retaining the error', async () => {
  const error = new Error('Unavailable')
  const service = { read: vi.fn().mockRejectedValueOnce(error).mockResolvedValueOnce('recovered') }
  const { result } = renderHook(() => useServiceRead(service, 'read', [3]))
  await waitFor(() => expect(result.current.error).toBe(error))
  expect(result.current.loading).toBe(false)
  act(() => result.current.retry())
  expect(result.current.loading).toBe(true)
  expect(result.current.error).toBeUndefined()
  await waitFor(() => expect(result.current.data).toBe('recovered'))
  expect(service.read.mock.calls).toEqual([[3], [3]])
})

it('ignores a rejected request after the service changes', async () => {
  const old = deferred()
  const firstService = { read: vi.fn(() => old.promise) }
  const nextService = { read: vi.fn().mockResolvedValue('current') }
  const { result, rerender } = renderHook(({ service }) => useServiceRead(service, 'read', []), { initialProps: { service: firstService } })
  await waitFor(() => expect(firstService.read).toHaveBeenCalled())
  rerender({ service: nextService })
  await waitFor(() => expect(result.current.data).toBe('current'))
  await act(async () => { old.reject(new Error('Stale error')) })
  expect(result.current.data).toBe('current')
  expect(result.current.error).toBeUndefined()
})
