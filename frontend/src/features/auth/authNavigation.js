export function authenticationPath(identity) {
  return identity.activeRoles ? `/workspace/${identity.activeRoles[0].toLowerCase()}` : '/onboarding'
}
