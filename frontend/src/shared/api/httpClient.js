export const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL ?? '/api').replace(/\/$/, '')

export class ApiError extends Error {
  constructor(message, { status = 0, code = 'NETWORK_ERROR' } = {}) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.code = code
  }
}

export async function apiRequest(path, options = {}) {
  if (!path.startsWith('/') || path.startsWith('//')) throw new TypeError('Use an API-relative path.')
  const { accessToken, responseType, ...requestOptions } = options
  let response
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      ...requestOptions,
      credentials: 'same-origin',
      headers: { Accept: 'application/json', ...(accessToken ? { Authorization: `Bearer ${accessToken}` } : {}), ...requestOptions.headers },
    })
  } catch {
    throw new ApiError('The platform is not reachable. Please try again shortly.')
  }
  if (response.ok && responseType === 'blob') return response.blob()
  let payload
  try { payload = await response.json() } catch {
    throw new ApiError('The server returned an invalid response.', { status: response.status, code: 'INVALID_RESPONSE' })
  }
  if (!response.ok || payload.success === false) {
    throw new ApiError(payload.message ?? 'The request failed.', { status: response.status, code: payload.code ?? 'REQUEST_FAILED' })
  }
  return payload.data
}
