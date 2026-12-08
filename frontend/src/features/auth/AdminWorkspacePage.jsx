import { Button, Card, Icon, PageHeader } from '../../components/ui/index.js'
import { useAuth } from './useAuth.js'
import { workspaceNavigation } from '../../app/workspace/navigation.js'

export default function AdminWorkspacePage() {
  const { user } = useAuth()
  return <><PageHeader title="Administration workspace" eyebrow="Administrator workspace" description={`Welcome, ${user.fullName}.`} />
    <section className="workspace-banner workspace-banner--admin" aria-label="Administration"><div className="workspace-banner-copy"><p className="eyebrow">Administration</p><h2>A well-managed workspace.</h2><p>Review Manager role requests. Training and assessment require their own assigned roles.</p><Button to="/workspace/admin/manager-requests">Review Manager requests<Icon name="arrow" /></Button></div></section>
    <Card title="System access" description="You are signed in as an administrator."><div className="workspace-shortcuts">{workspaceNavigation('ADMIN').slice(1).map(item => <Button key={item.to} to={item.to} aria-label={`Open ${item.label}`} variant="ghost"><Icon name={item.icon} /><span>{item.label}</span><Icon name="arrow" /></Button>)}</div></Card>
  </>
}
