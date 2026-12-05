import { useEffect, useState } from 'react'
import { Alert, Button, Input } from '../../components/ui/index.js'

export default function OtpVerification({ challenge, onVerify, onResend, busy }) {
  const [otp, setOtp] = useState('')
  const [error, setError] = useState('')
  const [seconds, setSeconds] = useState(challenge.resendAfterSeconds)
  useEffect(() => {
    const deadline = Date.now() + challenge.resendAfterSeconds * 1000
    const tick = () => setSeconds(Math.max(0, Math.ceil((deadline - Date.now()) / 1000)))
    tick()
    const timer = window.setInterval(tick, 1000)
    return () => window.clearInterval(timer)
  }, [challenge])
  async function submit(event) {
    event.preventDefault()
    if (busy) return
    if (!/^\d{6}$/.test(otp)) { setError('Enter the 6-digit code from your email.'); return }
    setError('')
    await onVerify(otp)
    setOtp('')
  }
  return <form className="module-form" onSubmit={submit} noValidate aria-busy={busy}>
    <Alert tone="info">{challenge.message}</Alert>
    <Input label="Verification code" name="otp" inputMode="numeric" autoComplete="one-time-code" maxLength={6} required value={otp} onChange={event => { setOtp(event.target.value); setError('') }} error={error} disabled={busy} />
    <div className="row"><Button type="submit" loading={busy}>Verify code</Button>
      <Button variant="secondary" disabled={busy || seconds > 0} onClick={onResend}>{seconds > 0 ? `Resend code in ${seconds}s` : 'Resend code'}</Button></div>
  </form>
}
