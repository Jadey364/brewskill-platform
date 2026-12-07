const storageKey = 'brewskill.rememberedLogin'

export function readRememberedLogin() {
  try {
    const preference = JSON.parse(window.localStorage.getItem(storageKey))
    if (preference?.rememberMe === true && typeof preference.identifier === 'string'
      && preference.identifier.trim() && preference.identifier.trim().length <= 254) {
      return { identifier: preference.identifier.trim(), rememberMe: true }
    }
  } catch { /* Browser storage can be unavailable or contain invalid data. */ }
  return { identifier: '', rememberMe: false }
}

export function saveRememberedLogin(identifier) {
  try {
    window.localStorage.setItem(storageKey, JSON.stringify({ identifier, rememberMe: true }))
  } catch { /* A preference must never prevent successful authentication. */ }
}

export function clearRememberedLogin() {
  try {
    window.localStorage.removeItem(storageKey)
  } catch { /* Authentication and server logout remain independent of storage. */ }
}
