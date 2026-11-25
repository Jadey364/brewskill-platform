import { useEffect, useRef } from 'react'
import { Link } from 'react-router-dom'
import { Button } from '../../components/ui/index.js'
import { roles } from '../../app/workspace/navigation.js'
import { useAuth } from './useAuth.js'
import UserAvatar from './UserAvatar.jsx'
export default function SharedUserMenu() {
 const { user, clearSignIn } = useAuth(); const menu = useRef(null); const trigger = useRef(null)
 useEffect(() => {
  function outside(event) { if (menu.current && !menu.current.contains(event.target)) menu.current.open = false }
  function escape(event) { if (event.key === 'Escape' && menu.current?.open) { menu.current.open = false; trigger.current.focus() } }
  document.addEventListener('pointerdown', outside); document.addEventListener('keydown', escape)
  return () => { document.removeEventListener('pointerdown', outside); document.removeEventListener('keydown', escape) }
 }, [])
 const role = roles[user.activeRoles[0].toLowerCase()].label
 return <details className="user-menu profile-user-menu" ref={menu}>
  <summary ref={trigger} aria-label="Account menu"><UserAvatar user={user} /><span className="profile-menu-identity"><strong>{user.fullName || user.username}</strong><span>{role}</span></span><span aria-hidden="true">⌄</span></summary>
  <div className="user-menu-panel"><Link to="/profile" onClick={() => { menu.current.open = false }}>My Profile</Link><Button variant="ghost" onClick={clearSignIn}>Sign Out</Button></div>
 </details>
}
