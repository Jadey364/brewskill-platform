import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import PublicLayout from '../../app/layouts/PublicLayout.jsx'
import { Alert, Button, LoadingSpinner } from '../../components/ui/index.js'
import { useAuth } from './useAuth.js'
import { authenticationPath } from './authNavigation.js'
export default function GoogleCompletePage() {
 const { exchangeGoogle } = useAuth(); const navigate = useNavigate()
 const pending = useRef(null); const [message, setMessage] = useState('')
 useEffect(() => {
  let active = true
  pending.current ??= exchangeGoogle()
  pending.current.then(identity => { if (active) navigate(authenticationPath(identity), { replace: true }) })
   .catch(error => { if (active) setMessage(error.message || 'Google sign-in failed. Please try again.') })
  return () => { active = false }
 }, [exchangeGoogle, navigate])
 return <PublicLayout>{message ? <><Alert tone="error">{message}</Alert><Button to="/login">Return to Sign In</Button></> : <LoadingSpinner label="Completing Google sign-in" />}</PublicLayout>
}
