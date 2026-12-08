import { useMemo } from 'react'
import { useOutletContext } from 'react-router-dom'
import { Alert, Badge, Button, Card, EmptyState, Icon, LoadingSpinner, PageHeader, StatusBadge } from '../../components/ui/index.js'
import { createDashboardService } from '../../features/dashboard/service.js'
import { useAuth } from '../../features/auth/useAuth.js'
import { useServiceRead } from '../../shared/hooks/useServiceRead.js'
import { workspaceNavigation } from './navigation.js'

const presentation = {
  BARISTA: { heading: 'Perfect your espresso.', description: 'Continue your assigned training and submit practice evidence.', tag: 'Your next step', icons: ['target', 'book', 'check', 'upload'] },
  TRAINER: { heading: 'Shape better baristas.', description: 'Review submissions and help your baristas progress.', tag: 'Assessment workspace', icons: ['users', 'book', 'target', 'clipboard'] },
  MANAGER: { heading: 'Build a more skilled team.', description: 'Track competency models, training programs and certifications.', tag: 'Workforce overview', icons: ['users', 'book', 'layers', 'award'] },
}

export default function DashboardPage() {
  const { role, label } = useOutletContext()
  const { request } = useAuth()
  const service = useMemo(() => createDashboardService(request), [request])
  const { data, loading, error, retry } = useServiceRead(service, 'load', [role])
  const design = presentation[role]
  const navigation = workspaceNavigation(role).slice(1)
  return <>
    <PageHeader title={`${label} dashboard`} eyebrow={`${label} workspace`} description="A role-specific starting point for BrewSkill training and competency work." />
    <section className={`workspace-banner workspace-banner--${role.toLowerCase()}`} aria-label={design.tag}>
      <div className="workspace-banner-copy"><p className="eyebrow">{design.tag}</p><h2>{design.heading}</h2><p>{design.description}</p></div>
    </section>
    <div className="workspace-sample-note"><Badge tone="info">Workspace data</Badge><span>Current records within your authorized workspace.</span></div>
    {(error || data?.errors.length > 0) && <Alert tone="warning">Some workspace summaries are unavailable. <Button variant="ghost" onClick={retry}>Retry summaries</Button></Alert>}
    {loading && <LoadingSpinner label="Loading workspace summaries" />}
    <section className="workspace-metrics metric-grid metric-grid--four" aria-label="Overview metrics">
      {data?.metrics.map((metric, index) => <Card key={metric.label} className="workspace-metric"><div className="workspace-metric-heading"><span className="workspace-icon-box"><Icon name={design.icons[index]} /></span><p className="text-small text-muted">{metric.label}</p></div><p className="workspace-metric-value">{metric.value}</p><p className="text-small text-muted">{metric.detail}</p></Card>)}
    </section>
    <div className="workspace-overview-grid">
      <Card title={role === 'BARISTA' ? 'Training and competency progress' : role === 'TRAINER' ? 'Training and assessment overview' : 'System overview'} description="Current training programs in your workspace." headingLevel={2}>
        <div className="workspace-activity-list">{data?.items.map(item => <div className="workspace-activity" key={item.id}><span className="workspace-icon-box"><Icon name={item.status === 'COMPLETED' ? 'check' : 'target'} /></span><div className="workspace-activity-copy"><strong>{item.label}</strong><p className="text-small text-muted">{item.detail}</p></div><StatusBadge value={item.status} /></div>)}</div>
        {!loading && data?.items.length === 0 && <EmptyState title={data.errors.includes('programs') ? 'Programs unavailable' : 'No training programs'} description="Open Training to review your available programs." />}
      </Card>
      <Card title="Your workspace" description="Continue to your training and development tools." headingLevel={2}>
        <div className="workspace-shortcuts">{navigation.map(item => <Button key={item.to} to={item.to} aria-label={`Open ${item.label}`} variant="ghost"><Icon name={item.icon} /><span>{item.label}</span><Icon name="arrow" /></Button>)}</div>
      </Card>
    </div>
  </>
}
