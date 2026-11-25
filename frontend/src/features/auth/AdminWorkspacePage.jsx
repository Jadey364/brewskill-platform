import { Button, Card, PageHeader } from '../../components/ui/index.js'
import { useAuth } from './useAuth.js'

export default function AdminWorkspacePage() {
  const { user } = useAuth()
  return <><PageHeader title="Administration workspace" description={`Welcome, ${user.fullName}.`} /><Card title="System access" description="You are signed in as an administrator."><p>Review Manager role requests. Training and assessment require their own assigned roles.</p><Button to="/workspace/admin/manager-requests">Review Manager requests</Button></Card></>
}
