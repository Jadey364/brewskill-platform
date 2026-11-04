import PublicLayout from '../layouts/PublicLayout.jsx'
import { Badge, Button, Card, Icon, PageHeader } from '../../components/ui/index.js'
import FoundationTokens from './FoundationTokens.jsx'
import ComponentShowcase from './ComponentShowcase.jsx'

export default function DesignSystemPage() {
  return <PublicLayout><PageHeader eyebrow="BrewSkill / Design system" title="One language. Every workspace." description="A warm, clear foundation for the screens ahead. Explore the visual language and the building blocks behind it." actions={<Button variant="secondary" to="/ui/dashboard">Workspace preview <Icon name="arrow" /></Button>} />
    <div className="preview-banner"><div className="preview-banner-copy"><p className="text-card">Made for thoughtful progress.</p><p className="text-small text-muted">Professional training, a specialty-coffee sensibility, and a consistent experience from the first screen.</p></div><Badge tone="neutral">UI foundation · v0.1</Badge></div>
    <FoundationTokens /><ComponentShowcase />
    <section className="section-block" id="layouts" aria-labelledby="layouts-title"><div><p className="eyebrow">03 / Layouts</p><h2 id="layouts-title">A frame for every screen.</h2></div><div className="grid-two"><Card title="PublicLayout" description="A welcoming, constrained canvas."><p className="text-muted">You’re viewing it now: a minimal header, responsive navigation, readable content width, and a quiet footer.</p></Card><Card title="DashboardLayout" description="A focused application workspace." footer={<Button to="/ui/dashboard" variant="secondary" icon={<Icon name="panel" />}>Explore dashboard layout</Button>}><p className="text-muted">A 256px desktop sidebar, a 64px topbar, breadcrumb support, and a mobile navigation drawer.</p></Card></div></section>
    <Card title="Accessible, by default" id="accessibility"><ul className="principles-list"><li>Semantic controls, persistent labels, and meaningful feedback.</li><li>Visible focus and keyboard navigation, including dialogs and tabs.</li><li>Text and icons communicate status alongside color.</li><li>44px controls, responsive layouts, and respect for reduced motion.</li></ul></Card>
  </PublicLayout>
}
