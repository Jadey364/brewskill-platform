import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import { Alert, Button } from '../../components/ui/index.js'
import { roles } from '../../app/workspace/navigation.js'
import { useAuth } from './useAuth.js'
import UserAvatar from './UserAvatar.jsx'
export default function SharedUserMenu() {
 const { user, signOut } = useAuth(); const menu = useRef(null); const trigger = useRef(null)
 const [busy,setBusy]=useState(false);const [message,setMessage]=useState('')
 async function logout() {
  if (busy) return
  setBusy(true);setMessage('')
  try { await signOut() } catch { setMessage('Sign out could not be completed. Please check your connection and try again.') }
  finally { setBusy(false) }
 }
 useEffect(() => {
  function outside(event) { if (menu.current && !menu.current.contains(event.target)) menu.current.open = false }
  function escape(event) { if (event.key === 'Escape' && menu.current?.open) { menu.current.open = false; trigger.current.focus() } }
  document.addEventListener('pointerdown', outside); document.addEventListener('keydown', escape)
  return () => { document.removeEventListener('pointerdown', outside); document.removeEventListener('keydown', escape) }
 }, [])
 const role = roles[user.activeRoles[0].toLowerCase()].label
 return <details className="user-menu profile-user-menu" ref={menu}>
  <summary ref={trigger} aria-label="Account menu"><UserAvatar user={user} /><span className="profile-menu-identity"><strong title={user.fullName || user.username}>{user.fullName || user.username}</strong><span>{role}</span></span><span aria-hidden="true">⌄</span></summary>
  <div className="user-menu-panel"><Link to="/profile" onClick={() => { menu.current.open = false }}>My Profile</Link>{message && <Alert tone="error">{message}</Alert>}<Button variant="ghost" loading={busy} onClick={logout}>Sign Out</Button></div>
 </details>
}
