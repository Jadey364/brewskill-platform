export function createUserService(request) {
  return {
    directory: query => request(`/users?${new URLSearchParams(query)}`, { cache: 'no-store' }),
    statistics: () => request('/users/statistics', { cache: 'no-store' }),
    details: id => request(`/users/${encodeURIComponent(id)}`, { cache: 'no-store' }),
    changeStatus: (account, action, reason, role) => request(`/users/${account.id}/${action}`, {
      method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ version: account.version, reason, ...(action === 'role' ? { role } : {}) }),
    }),
  }
}
