import { useOutletContext } from 'react-router-dom'
import { Badge, Card, PageHeader } from '../../components/ui/index.js'
import { dashboardSamples } from '../../features/dashboard/fixtures.js'

export default function DashboardPage() {
  const { role, label } = useOutletContext()
  const sample = dashboardSamples[role]
  return <>
    <PageHeader title={`${label} dashboard`} eyebrow="Workspace overview" description="A role-specific starting point for BrewSkill training and competency work." />
    <div className="workspace-sample-note"><Badge tone="info">Sample data</Badge><span>Figures and records are illustrative and are not saved.</span></div>
    <section className="workspace-metrics" aria-label="Overview metrics">
      {sample.metrics.map(metric => <Card key={metric.label} className="workspace-metric"><p className="text-small text-muted">{metric.label}</p><p className="workspace-metric-value">{metric.value}</p><p className="text-small text-muted">{metric.detail}</p></Card>)}
    </section>
    <Card title={role === 'BARISTA' ? 'Training and competency progress' : role === 'TRAINER' ? 'Training and assessment overview' : 'System overview'} description="Example records based on the BrewSkill domain." headingLevel={2}>
      <div className="workspace-activity-list">{sample.items.map(item => <div className="workspace-activity" key={item.label}><div><strong>{item.label}</strong><p className="text-small text-muted">{item.detail}</p></div><Badge tone={item.tone}>{item.status}</Badge></div>)}</div>
    </Card>
  </>
}
