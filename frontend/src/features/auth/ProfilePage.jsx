import TruncatedText from '../../components/ui/TruncatedText.jsx'
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { LoadingSpinner, Alert, Badge, Button, Card, Input, PageHeader } from '../../components/ui/index.js'
import { useAuth } from './useAuth.js'
import { roles } from '../../app/workspace/navigation.js'
import { validRegistrationPassword, passwordHint } from './passwordPolicy.js'
import UserAvatar from './UserAvatar.jsx'
import PasswordStrength from './PasswordStrength.jsx'
import RecoveryEmail from './RecoveryEmail.jsx'

export default function ProfilePage() {
 const { user, updateAccount, refreshUser } = useAuth()
 const [loading, setLoading] = useState(true)
 const [editing, setEditing] = useState(false); const [draft, setDraft] = useState(null)
 const [busy, setBusy] = useState(false); const [errors, setErrors] = useState({}); const [message, setMessage] = useState(''); const [notice, setNotice] = useState('')
 useEffect(() => { let active = true; refreshUser().then(() => { if (active) setLoading(false) }).catch(error => { if (active) { setMessage(error.message);setLoading(false) } });return () => { active = false } }, [refreshUser])
 const role = roles[user.assignedRoles[0].toLowerCase()].label
 function edit() { setDraft({ fullName: user.fullName }); setErrors({}); setMessage(''); setNotice(''); setEditing(true) }
 async function save(event) {
  event.preventDefault(); if (busy) return
  const invalid = {}
  if (!draft.fullName.trim() || draft.fullName.trim().length > 200) invalid.fullName = 'Enter your full name (up to 200 characters).'
  setErrors(invalid);setMessage('');setNotice('');if (Object.keys(invalid).length) return
  setBusy(true)
  try {
   await updateAccount('/auth/me', { method: 'PATCH', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ fullName: draft.fullName.trim() }) })
   setEditing(false);setDraft(null);setNotice('Your profile has been updated.')
  } catch (error) { setMessage(error.message || 'Your profile could not be saved. Please try again.') }
  finally { setBusy(false) }
 }
 if (loading) return <LoadingSpinner label="Loading your profile" />
 return <><PageHeader title="My Profile" description="Manage your personal information and account security." />
  <Card><div className="profile-heading"><UserAvatar user={user} large /><div className="stack"><h2>{user.fullName}</h2><TruncatedText value={user.username ? `@${user.username}` : 'Google account'} /><div className="row"><Badge>{role}</Badge><Badge tone="success">{user.status}</Badge></div><p className="muted">Member since {user.createdAt ? new Intl.DateTimeFormat('en', { month: 'long', year: 'numeric' }).format(new Date(user.createdAt)) : 'Not recorded'}</p></div></div></Card>
  {message && <Alert tone="error">{message}</Alert>}{notice && <Alert tone="success">{notice}</Alert>}
  <Card title="Personal Information" headingLevel={2} actions={!editing && <Button onClick={edit}>Edit Profile</Button>}><div className="stack">
   {editing ? <form className="module-form" onSubmit={save} noValidate aria-busy={busy}>
    <Input label="Full Name" required autoComplete="name" value={draft.fullName} onChange={event => setDraft(current => ({ ...current, fullName: event.target.value }))} error={errors.fullName} disabled={busy} />
    <p className="field-hint">Manage and verify your email in Account Security.</p>
    <div className="row"><Button type="submit" loading={busy}>Save Changes</Button><Button variant="secondary" disabled={busy} onClick={() => { setEditing(false);setDraft(null);setErrors({});setMessage('') }}>Cancel</Button></div>
   </form> : <dl className="module-detail-list"><div><dt>Full Name</dt><dd>{user.fullName}</dd></div><div><dt>Username</dt><dd><TruncatedText value={user.username || 'Not set (Google account)'} /></dd></div><div><dt>Email</dt><dd><TruncatedText value={user.email || 'Not provided'} /></dd></div><div><dt>Assigned Role</dt><dd>{role}</dd></div></dl>}
   <section className="stack" aria-label="Profile photo"><h3>Profile Photo</h3><p className="field-hint">Use a JPEG, PNG or WebP image up to 2 MB. Images are validated and processed securely.</p><AvatarUploader /></section>
  </div></Card>
  <Card title="Account Security" headingLevel={2}><div className="stack"><dl className="module-detail-list"><div><dt>Sign-in methods</dt><dd>{user.signInMethods?.map(method => method === 'GOOGLE' ? 'Google' : 'Password').join(', ') || 'Not available'}</dd></div><div><dt>Account Status</dt><dd>{user.status}</dd></div><div><dt>Assigned Role</dt><dd>{role}</dd></div><div><dt>User ID</dt><dd>{user.userId}</dd></div></dl>
   {user.signInMethods?.includes('PASSWORD') ? <ChangePasswordForm /> : <Alert tone="info">Google manages your sign-in credential. This account has no local password to change.</Alert>}
   <RecoveryEmail />
  </div></Card>
 </>
}

function AvatarUploader() {
 const { user, updateAccount } = useAuth();const [file, setFile] = useState(null);const [busy, setBusy] = useState(false);const [message, setMessage] = useState('');const [notice, setNotice] = useState('')
 async function submit(remove = false) {
  if (busy) return
  setMessage('');setNotice('')
  if (!remove && (!file || !['image/jpeg', 'image/png', 'image/webp'].includes(file.type) || file.size > 2 * 1024 * 1024)) { setMessage('Choose a JPEG, PNG or WebP image up to 2 MB.');return }
  setBusy(true)
  try {
   await updateAccount('/auth/me/avatar', remove ? { method: 'DELETE' } : { method: 'PUT', headers: { 'Content-Type': file.type }, body: file })
   setFile(null);setNotice(remove ? 'Your uploaded avatar has been removed.' : 'Your avatar has been updated.')
  } catch (error) { setMessage(error.message || 'Your avatar could not be updated. Please try again.') }
  finally { setBusy(false) }
 }
 return <div className="stack">{message && <Alert tone="error">{message}</Alert>}{notice && <Alert tone="success">{notice}</Alert>}<Input label="Choose avatar image" type="file" accept="image/jpeg,image/png,image/webp" onChange={event => setFile(event.target.files?.[0] || null)} disabled={busy} /><div className="row"><Button loading={busy} onClick={() => submit()}>Upload Avatar</Button><Button variant="secondary" disabled={busy || user.avatarUrl !== '/api/auth/me/avatar'} onClick={() => submit(true)}>Remove Uploaded Avatar</Button></div></div>
}

function ChangePasswordForm() {
 const { request, clearSignIn } = useAuth()
 const navigate = useNavigate()
 const [values, setValues] = useState({ currentPassword: '', newPassword: '', confirmPassword: '' });const [busy, setBusy] = useState(false);const [message, setMessage] = useState('');const [errors, setErrors] = useState({})
 const [show,setShow]=useState(false)
 async function submit(event) {
  event.preventDefault();if (busy) return
  const invalid = {};if (!values.currentPassword) invalid.currentPassword = 'Current password is required.'
  if (!validRegistrationPassword(values.newPassword)) invalid.newPassword = passwordHint
  if (!values.confirmPassword || values.confirmPassword !== values.newPassword) invalid.confirmPassword = 'Passwords must match.'
  setErrors(invalid);setMessage('');if (Object.keys(invalid).length) return
  setBusy(true)
  try {
   await request('/auth/me/password', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ currentPassword: values.currentPassword, newPassword: values.newPassword }) })
   clearSignIn('PASSWORD_CHANGED');navigate('/login', { replace: true })
  } catch (error) { setMessage(error.message || 'Your password could not be changed. Please try again.') }
  finally { setBusy(false) }
 }
 return <form className="module-form" onSubmit={submit} noValidate aria-busy={busy}><h3>Change Password</h3>{message && <Alert tone="error">{message}</Alert>}{[['currentPassword', 'Current Password'], ['newPassword', 'New Password'], ['confirmPassword', 'Confirm New Password']].map(([key, label]) => <Input key={key} label={label} type={show ? 'text' : 'password'} required autoComplete={key === 'currentPassword' ? 'current-password' : 'new-password'} value={values[key]} disabled={busy} error={errors[key]} hint={key === 'newPassword' ? passwordHint : undefined} onChange={event => { setValues(current => ({ ...current, [key]: event.target.value }));setErrors(current=>({...current,[key]:undefined})) }} />)}<PasswordStrength password={values.newPassword} /><Button variant="ghost" aria-pressed={show} disabled={busy} onClick={()=>setShow(current=>!current)}>{show ? 'Hide passwords' : 'Show passwords'}</Button><Button type="submit" loading={busy}>Change Password</Button></form>
}
