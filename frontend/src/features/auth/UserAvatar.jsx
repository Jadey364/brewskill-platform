import { useContext, useEffect, useState } from 'react'
import { AuthContext } from './authContext.js'
export default function UserAvatar({ user, large = false }) {
 const { request } = useContext(AuthContext) ?? {}
 const [picture, setPicture] = useState(null); const [failed, setFailed] = useState(null)
 const url = user.avatarUrl
 useEffect(() => {
  let active = true; let objectUrl
  if (url !== '/api/auth/me/avatar' || !request) return undefined
  request('/auth/me/avatar', { responseType: 'blob' }).then(blob => {
   if (!active) return
   objectUrl = URL.createObjectURL(blob); setPicture({ url: objectUrl, source: url })
  }).catch(() => { if (active) setPicture(null) })
  return () => { active = false; if (objectUrl) URL.revokeObjectURL(objectUrl) }
 }, [url, request])
 const src = url === '/api/auth/me/avatar' ? picture?.source === url ? picture.url : null : url
 const name = user.fullName || user.username || 'Account'
 const words = name.trim().split(/\s+/u)
 const initials = [words[0], ...(words.length > 1 ? [words.at(-1)] : [])].map(word => Array.from(word)[0]).join('').toUpperCase()
 return <span className={`profile-avatar${large ? ' profile-avatar--large' : ''}`}>
  {src && failed !== src ? <img src={src} alt={`${name}'s avatar`} referrerPolicy="no-referrer" onError={() => setFailed(src)} /> : <span aria-label={`${name} initials`}>{initials}</span>}
 </span>
}
