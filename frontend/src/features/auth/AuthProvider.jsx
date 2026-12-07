import { useCallback, useEffect, useRef, useState } from 'react'
import { AuthContext } from './authContext.js'
import { authService } from './service.js'
import { ApiError, apiRequest } from '../../shared/api/httpClient.js'
import { useLocation } from 'react-router-dom'

function validRoles(assigned, active) {
  return Array.isArray(assigned) && assigned.length === 1 && Array.isArray(active) && active.length === 1
    && ['BARISTA', 'TRAINER', 'MANAGER', 'ADMIN'].includes(assigned[0]) && active[0] === assigned[0]
}

// Same-origin tabs serialize cookie rotation using Web Locks where available.
function withRefreshLock(callback) {
  return navigator.locks ? navigator.locks.request('brewskill-session-refresh', callback) : callback()
}

export default function AuthProvider({ children }) {
  const location = useLocation()
  const [initialGoogle] = useState(() => location.pathname === '/auth/google/complete')
  const [session, setSession] = useState(null)
  const [authNotice, setAuthNotice] = useState(null)
  const [restricted, setRestricted] = useState(null)
  const [restoring, setRestoring] = useState(Boolean(authService.refresh) && !initialGoogle)
  const generation = useRef(0)
  const activeToken = useRef(null)
  const accountUpdatePending = useRef(false)
  const refreshFlight = useRef(null)
  const bootstrap = useRef(null)
  const clearSignIn = useCallback(reason => {
    setAuthNotice(['PASSWORD_CHANGED', 'SESSION_EXPIRED'].includes(reason) ? reason : null)
    generation.current += 1
    activeToken.current = null
    setSession(null)
    setRestricted(null)
  }, [])

  const accept = useCallback(async (result, startedAt, attempt) => {
    const invalid = () => new ApiError('Sign-in could not be completed. Please try again.', { code: 'INVALID_RESPONSE' })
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
    activeToken.current = null
    setSession(null)
    setRestricted({ token: result.onboardingToken, ...state, expiresAt: startedAt + result.expiresIn * 1000 })
    return state
  }, [])

  const refresh = useCallback(() => {
    if (!refreshFlight.current) {
      const attempt = generation.current
      refreshFlight.current = withRefreshLock(async () => {
        if (attempt !== generation.current) throw new ApiError('Sign-in was canceled.')
        const startedAt = Date.now()
        const result = await authService.refresh()
        await accept(result, startedAt, attempt)
        return result.accessToken
      }).finally(() => { refreshFlight.current = null })
    }
    return refreshFlight.current
  }, [accept])

  useEffect(() => {
    if (!authService.refresh || initialGoogle) return
    let active = true
    bootstrap.current ??= refresh()
    bootstrap.current.catch(error => {
      if (active && error.status !== 401) setAuthNotice('RESTORE_FAILED')
    }).finally(() => { if (active) setRestoring(false) })
    return () => { active = false }
  }, [refresh, initialGoogle])

  const expiresAt = session?.expiresAt ?? restricted?.expiresAt
  useEffect(() => {
    if (!expiresAt) return
    const timer = window.setTimeout(() => {
      if (session && authService.refresh) refresh().catch(() => clearSignIn('SESSION_EXPIRED'))
      else clearSignIn('SESSION_EXPIRED')
    }, Math.max(0, expiresAt - Date.now() - (session && authService.refresh ? 15000 : 0)))
    return () => window.clearTimeout(timer)
  }, [expiresAt, session, refresh, clearSignIn])

  const signIn = useCallback(async (identifier, password, rememberMe = false) => {
    const startedAt = Date.now(); const attempt = ++generation.current
    setAuthNotice(null); activeToken.current = null; setSession(null); setRestricted(null)
    return accept(await authService.signIn(identifier, password, ...(rememberMe ? [true] : [])), startedAt, attempt)
  }, [accept])

  const exchangeGoogle = useCallback(async () => {
    const startedAt = Date.now(); const attempt = ++generation.current
    setAuthNotice(null); activeToken.current = null; setSession(null); setRestricted(null)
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

  const request = useCallback(async (path, options) => {
    const attempt = generation.current
    let token = activeToken.current
    if (!token) throw new ApiError('Please sign in to continue.', { status: 401 })
    const check = () => { if (attempt !== generation.current) throw new ApiError('The request was canceled.') }
    try {
      let result
      try { result = await apiRequest(path, { ...options, accessToken: token }) }
      catch (error) {
        if (error.status !== 401 || !authService.refresh) throw error
        check()
        token = activeToken.current !== token ? activeToken.current : await refresh()
        check()
        result = await apiRequest(path, { ...options, accessToken: token })
      }
      check()
      if (token !== activeToken.current) throw new ApiError('The request was canceled.')
      return result
    } catch (error) {
      if (error.status === 401 && attempt === generation.current) clearSignIn('SESSION_EXPIRED')
      throw error
    }
  }, [refresh, clearSignIn])

  const refreshUser = useCallback(async () => {
    const attempt = generation.current
    const identity = await request('/auth/me', { cache: 'no-store' })
    setSession(current => current && attempt === generation.current ? { ...current, user: identity } : current)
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

  async function signOut() {
    generation.current += 1
    if (refreshFlight.current) await refreshFlight.current.catch(() => {})
    await authService.logout?.()
    clearSignIn()
  }

  return <AuthContext.Provider value={{ user: session?.user ?? null, restoring, authNotice,
    onboarding: restricted ? { onboardingStatus: restricted.onboardingStatus, approval: restricted.approval } : null,
    signIn, selectRoles, refreshOnboarding, exchangeGoogle, signOut, clearSignIn, request, updateAccount, refreshUser }}>{children}</AuthContext.Provider>
}
