import { useState } from 'react'
import { Alert, Button, Card, Input, PageHeader } from '../../components/ui/index.js'
import PublicLayout from '../../app/layouts/PublicLayout.jsx'
import { loginFeature } from './feature.js'
import BackButton from '../../app/components/BackButton.jsx'

export default function LoginPage() {
  const [attempted, setAttempted] = useState(false)
  function submit(event) {
    event.preventDefault()
    setAttempted(true)
  }
  return <PublicLayout>
    <PageHeader title={loginFeature.title} description={loginFeature.description} actions={<BackButton fallbackTo="/workspace/barista" />} />
    {attempted && <Alert tone="info">Authentication is not connected. No sign-in request was sent.</Alert>}
    <Card title="Account credentials" description="This page is a structural placeholder; it does not authenticate users.">
      <form className="module-form" onSubmit={submit}>
        <Input label="Username or email" name="identifier" autoComplete="username" required />
        <Input label="Password" name="password" type="password" autoComplete="current-password" required />
        <Button type="submit">Check sign-in fields</Button>
      </form>
    </Card>
  </PublicLayout>
}
