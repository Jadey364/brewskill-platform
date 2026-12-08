import { useOutletContext } from 'react-router-dom'
import { Badge, Button, Card, Icon, PageHeader } from '../../components/ui/index.js'
import { dashboardSamples } from '../../features/dashboard/fixtures.js'
import { workspaceNavigation } from './navigation.js'

const presentation = {
  BARISTA: { heading: 'Perfect your espresso.', description: 'Continue your assigned training and submit practice evidence.', tag: 'Your next step', icons: ['target', 'book', 'check', 'upload'] },
  TRAINER: { heading: 'Shape better baristas.', description: 'Review submissions and help your baristas progress.', tag: 'Assessment workspace', icons: ['users', 'book', 'target', 'clipboard'] },
  MANAGER: { heading: 'Build a more skilled team.', description: 'Track competency models, training programs and certifications.', tag: 'Workforce overview', icons: ['users', 'book', 'layers', 'award'] },
}

export default function DashboardPage() {
  const { role, label } = useOutletContext()
  const sample = dashboardSamples[role]
  const design = presentation[role]
  const navigation = workspaceNavigation(role).slice(1)
  return <>
    <PageHeader title={`${label} dashboard`} eyebrow={`${label} workspace`} description="A role-specific starting point for BrewSkill training and competency work." />
    <section className={`workspace-banner workspace-banner--${role.toLowerCase()}`} aria-label={design.tag}>
      <div className="workspace-banner-copy"><p className="eyebrow">{design.tag}</p><h2>{design.heading}</h2><p>{design.description}</p></div>
    </section>
    <div className="workspace-sample-note"><Badge tone="info">Sample data</Badge><span>Figures and records are illustrative and are not saved.</span></div>
    <section className="workspace-metrics metric-grid metric-grid--four" aria-label="Overview metrics">
      {sample.metrics.map((metric, index) => <Card key={metric.label} className="workspace-metric"><div className="workspace-metric-heading"><span className="workspace-icon-box"><Icon name={design.icons[index]} /></span><p className="text-small text-muted">{metric.label}</p></div><p className="workspace-metric-value">{metric.value}</p><p className="text-small text-muted">{metric.detail}</p></Card>)}
    </section>
    <div className="workspace-overview-grid">
      <Card title={role === 'BARISTA' ? 'Training and competency progress' : role === 'TRAINER' ? 'Training and assessment overview' : 'System overview'} description="Example records based on the BrewSkill domain." headingLevel={2}>
        <div className="workspace-activity-list">{sample.items.map(item => <div className="workspace-activity" key={item.label}><span className="workspace-icon-box"><Icon name={item.tone === 'success' ? 'check' : 'target'} /></span><div className="workspace-activity-copy"><strong>{item.label}</strong><p className="text-small text-muted">{item.detail}</p></div><Badge tone={item.tone}>{item.status}</Badge></div>)}</div>
      </Card>
      <Card title="Your workspace" description="Continue to your training and development tools." headingLevel={2}>
        <div className="workspace-shortcuts">{navigation.map(item => <Button key={item.to} to={item.to} aria-label={`Open ${item.label}`} variant="ghost"><Icon name={item.icon} /><span>{item.label}</span><Icon name="arrow" /></Button>)}</div>
      </Card>
    </div>
  </>
}
