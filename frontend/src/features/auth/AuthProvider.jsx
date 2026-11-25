import { useCallback, useEffect, useRef, useState } from 'react'
import { AuthContext } from './authContext.js'
import { authService } from './service.js'
import { ApiError, apiRequest } from '../../shared/api/httpClient.js'

function validRoles(assigned, active) {
  return Array.isArray(assigned) && assigned.length === 1 && Array.isArray(active) && active.length === 1
    && ['BARISTA', 'TRAINER', 'MANAGER', 'ADMIN'].includes(assigned[0]) && active[0] === assigned[0]
}
export default function AuthProvider({ children }) {
  const [session, setSession] = useState(null)
  const [authNotice, setAuthNotice] = useState(null)
  const [restricted, setRestricted] = useState(null)
  const generation = useRef(0)
  const activeToken = useRef(null)
  const accountUpdatePending = useRef(false)
  const clearSignIn = useCallback(reason => { setAuthNotice(reason === 'PASSWORD_CHANGED' ? reason : null); generation.current += 1; activeToken.current = null; setSession(null); setRestricted(null) }, [])
  const expiresAt = session?.expiresAt ?? restricted?.expiresAt
  useEffect(() => {
    if (!expiresAt) return
    const timer = window.setTimeout(clearSignIn, Math.max(0, expiresAt - Date.now()))
    return () => window.clearTimeout(timer)
  }, [expiresAt, clearSignIn])

  const accept = useCallback(async (result, startedAt, attempt) => {
    const invalid = () => new ApiError('The server returned an invalid sign-in response.', { code: 'INVALID_RESPONSE' })
    if (attempt !== generation.current) throw new ApiError('Sign-in was canceled.')
    if (!Number.isFinite(result.expiresIn) || result.expiresIn <= 0 || result.expiresIn > 900) throw invalid()
    if (result.accessToken) {
      const user = await authService.currentUser(result.accessToken)
      if (attempt !== generation.current) throw new ApiError('Sign-in was canceled.')
      if (result.tokenType !== 'Bearer' || user.status !== 'ACTIVE' || !validRoles(user.assignedRoles, user.activeRoles)) throw invalid()
      activeToken.current = result.accessToken
      setRestricted(null)
      setSession({ accessToken: result.accessToken, user, expiresAt: startedAt + result.expiresIn * 1000 })
      return user
    }
    if (!/^[A-Za-z0-9_-]{43}$/.test(result.onboardingToken ?? '') || !['NOT_SELECTED', 'PENDING_APPROVAL'].includes(result.onboardingStatus)) throw invalid()
    const state = { onboardingStatus: result.onboardingStatus, approval: result.approval }
    setSession(null)
    setRestricted({ token: result.onboardingToken, ...state, expiresAt: startedAt + result.expiresIn * 1000 })
    return state
  }, [])
  const signIn = useCallback(async (identifier, password) => {
    const startedAt = Date.now(); const attempt = ++generation.current
    setAuthNotice(null)
    setSession(null); setRestricted(null)
    return accept(await authService.signIn(identifier, password), startedAt, attempt)
  }, [accept])
  const exchangeGoogle = useCallback(async () => {
    const startedAt = Date.now(); const attempt = ++generation.current
    setAuthNotice(null)
    setSession(null); setRestricted(null)
    return accept(await authService.exchangeGoogle(), startedAt, attempt)
  }, [accept])
  async function selectRoles(roles) {
    if (!restricted) throw new ApiError('Please sign in again.')
    const startedAt = Date.now(); const attempt = generation.current
    return accept(await authService.selectRoles(restricted.token, roles), startedAt, attempt)
  }
  async function refreshOnboarding() {
    if (!restricted) throw new ApiError('Please sign in again.')
    const attempt = generation.current
    const state = await authService.onboarding(restricted.token)
    if (attempt === generation.current) setRestricted(current => current ? { ...current, ...state } : null)
    return state
  }
  const accessToken = session?.accessToken
  const request = useCallback(async (path, options) => {
    const requestedGeneration = generation.current
    if (!accessToken) throw new ApiError('Authentication is required.', { status: 401 })
    try {
      const result = await apiRequest(path, { ...options, accessToken })
      if (requestedGeneration !== generation.current || activeToken.current !== accessToken) throw new ApiError('The request was canceled.')
      return result
    }
    catch (error) {
      if (error.status === 401 && requestedGeneration === generation.current && activeToken.current === accessToken) clearSignIn()
      throw error
    }
  }, [accessToken, clearSignIn])
  const refreshUser = useCallback(async () => {
    const attempt = generation.current
    const identity = await request('/auth/me', { cache: 'no-store' })
    setSession(current => current && attempt === generation.current && current.accessToken === activeToken.current ? { ...current, user: identity } : current)
    return identity
  }, [request])
  async function updateAccount(path, options) {
    if (accountUpdatePending.current) throw new ApiError('Another account update is in progress. Please wait.')
    accountUpdatePending.current = true
    try {
      const startedAt = Date.now(); const attempt = ++generation.current
      const result = await request(path, options)
      if (attempt !== generation.current) throw new ApiError('The account update was canceled.')
      activeToken.current = result.accessToken
      return await accept(result, startedAt, attempt)
    } finally { accountUpdatePending.current = false }
  }
  return <AuthContext.Provider value={{ user: session?.user ?? null, authNotice, onboarding: restricted ? { onboardingStatus: restricted.onboardingStatus, approval: restricted.approval } : null, signIn, selectRoles, refreshOnboarding, exchangeGoogle, clearSignIn, request, updateAccount, refreshUser }}>{children}</AuthContext.Provider>
}
