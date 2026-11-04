import { Link } from 'react-router-dom'
import PreviewUserMenu from './PreviewUserMenu.jsx'
import DashboardLayout from '../layouts/DashboardLayout.jsx'
import { Badge, Button, Card, EmptyState, Icon, PageHeader, Table } from '../../components/ui/index.js'

const rows = [
  { id: 'actions', name: 'Buttons & form controls', purpose: 'Consistent interaction', state: 'Available' },
  { id: 'feedback', name: 'Feedback & content', purpose: 'Clear system states', state: 'Available' },
  { id: 'layouts', name: 'Layouts & navigation', purpose: 'Responsive structure', state: 'Available' },
]
const columns = [
  { key: 'name', header: 'Foundation', rowHeader: true },
  { key: 'purpose', header: 'Purpose' },
  { key: 'state', header: 'Status', render: row => <Badge tone="success">{row.state}</Badge> },
]
export default function DashboardPreview() {
  return <DashboardLayout
    navigation={[{ to: '/ui/dashboard', label: 'Workspace overview', icon: 'grid' }, { to: '/ui', label: 'Component library', icon: 'layers' }]}
    breadcrumbs={[{ label: 'Design system', to: '/ui' }, { label: 'Workspace preview' }]}
    userMenu={<PreviewUserMenu />}
    sidebarLabel="Foundation workspace"
    sidebarSupport={<div className="sidebar-note"><span className="sidebar-note-icon"><Icon name="layers" /></span><p className="sidebar-note-title">A considered starting point.</p><p className="text-small text-muted">Shared foundations for every future BrewSkill workspace.</p><Link to="/ui#accessibility">Explore the principles <span aria-hidden="true">↗</span></Link></div>}
    sidebarFooter={<><span className="status-dot" aria-hidden="true" /><span>UI foundation · v0.1</span></>}
    footer={<>BrewSkill UI foundation <span>Designed to grow with every workspace.</span></>}
  ><PageHeader eyebrow="Layout preview" title="Workspace overview" description="A consistent frame for the work ahead." actions={<Button to="/ui" variant="secondary" icon={<Icon name="layers" />}>Component library</Button>} />
    <section className="workspace-intro" aria-labelledby="workspace-intro-title"><div><p className="eyebrow">BrewSkill / A considered foundation</p><h2 id="workspace-intro-title">A focused place to build.</h2><p>Thoughtful spacing, a clear hierarchy, and familiar patterns. A foundation ready for Barista, Trainer, and Manager experiences.</p></div><Button to="/ui" variant="secondary">Explore the system <Icon name="arrow" /></Button></section>
    <div className="grid-three">{[['layers', 'Consistent', 'Shared tokens and components keep future screens aligned.'], ['panel', 'Responsive', 'A desktop sidebar becomes a focused navigation drawer.'], ['check', 'Accessible', 'Readable text, clear focus, and keyboard-friendly controls.']].map(([icon, title, description]) => <Card key={title} title={title}><div className="principle-icon"><Icon name={icon} /></div><p className="text-small text-muted">{description}</p></Card>)}</div>
    <Card title="Reusable foundations" description="Demonstration content from the UI library; no training records."><Table caption="Foundation component inventory" columns={columns} rows={rows} /></Card>
    <div className="grid-two"><Card title="Your next screen starts here"><EmptyState title="Room for what comes next" description="Approved features will take shape inside this shared application frame." action={<Button to="/ui" variant="secondary">Browse the components</Button>} /></Card><Card title="The layout, at a glance" description="A predictable rhythm at every size."><dl className="layout-facts"><div><dt>Desktop sidebar</dt><dd>256px</dd></div><div><dt>Topbar</dt><dd>64px</dd></div><div><dt>Content maximum</dt><dd>1440px</dd></div><div><dt>Desktop padding</dt><dd>32px</dd></div></dl><hr className="preview-rule" /><p className="text-small text-muted">Tablet padding is 24px; mobile padding is 16px. Cards reflow and tables scroll within their own regions.</p></Card></div>
    <p className="text-small text-muted">UI foundation preview. Authentication, business dashboards, and all eight use cases remain planned.</p>
  </DashboardLayout>
}
