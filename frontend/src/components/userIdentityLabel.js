export function userIdentityLabel(user) {
  return `${user.fullName || user.username || 'Account'}${user.username ? ` (@${user.username})` : ''}`
}
