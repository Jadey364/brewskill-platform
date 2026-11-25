import { apiRequest } from '../../shared/api/httpClient.js'

async function csrfPost(path, body, headers = {}) {
  const csrf = await apiRequest('/auth/csrf', { cache: 'no-store' })
  return apiRequest(path, {
    method: 'POST', cache: 'no-store',
    headers: { 'Content-Type': 'application/json', [csrf.headerName]: csrf.token, ...headers },
    body: JSON.stringify(body),
  })
}

export const authService = {
  async signIn(identifier, password) {
    return csrfPost('/auth/login', { identifier, password })
  },
  register(input) { return csrfPost('/auth/register', input) },
  onboarding(token) { return apiRequest('/auth/onboarding', { headers: { 'X-Onboarding-Token': token }, cache: 'no-store' }) },
  selectRoles(token, roles) { return csrfPost('/auth/onboarding/roles', { roles }, { 'X-Onboarding-Token': token }) },
  googleConfig() { return apiRequest('/auth/google/config', { cache: 'no-store' }) },
  exchangeGoogle() { return csrfPost('/auth/google/exchange', {}) },
  currentUser(accessToken) {
    return apiRequest('/auth/me', { accessToken, cache: 'no-store' })
  },
}
