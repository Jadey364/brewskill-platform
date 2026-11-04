import { useState } from 'react'
import { Alert, Badge, Button, Card, Dialog, EmptyState, Icon, Input, LoadingSpinner, Table, Tabs } from '../../components/ui/index.js'
import ExampleForm from './ExampleForm.jsx'

const rows = [
  { id: 'controls', name: 'Form controls', detail: 'Labels, hints & validation', state: 'Ready' },
  { id: 'navigation', name: 'Navigation', detail: 'Sidebar, topbar & tabs', state: 'Ready' },
  { id: 'feedback', name: 'Feedback', detail: 'Alerts, badges & empty states', state: 'Ready' },
]
const columns = [
  { key: 'name', header: 'Component group', rowHeader: true },
  { key: 'detail', header: 'Included patterns' },
  { key: 'state', header: 'Status', render: row => <Badge tone="success">{row.state}</Badge> },
]

export default function ComponentShowcase() {
  const [dialogOpen, setDialogOpen] = useState(false)
  const [messageVisible, setMessageVisible] = useState(true)
  return <section className="section-block" id="components" aria-labelledby="components-title"><div className="section-heading"><div><p className="eyebrow">02 / Component library</p><h2 id="components-title">Familiar, by design.</h2><p>Real controls, shared states, and thoughtful interaction.</p></div><Badge>Reusable primitives</Badge></div>
    <Card title="Actions" description="Clear hierarchy for primary and supporting actions."><div className="row"><Button icon={<Icon name="check" />}>Primary action</Button><Button variant="secondary">Secondary action</Button><Button variant="ghost">Quiet action</Button><Button disabled>Disabled</Button><Button loading>Working…</Button><Button variant="danger">Destructive example</Button></div></Card>
    <div className="grid-two"><Card title="Forms & validation" description="Connected labels, useful hints, and clear errors."><ExampleForm /></Card><div className="stack stack-lg"><Card title="Control states"><div className="stack"><Input label="Disabled field" value="Unavailable in this example" disabled readOnly /><Input label="Error field" defaultValue="" error="A helpful error explains what to change." placeholder="Something needs attention" /><div className="row"><Badge>Neutral</Badge><Badge tone="success">Complete</Badge><Badge tone="warning">Needs attention</Badge><Badge tone="error">Action required</Badge><Badge tone="info">Information</Badge></div></div></Card><Card title="Feedback"><div className="stack">{messageVisible && <Alert tone="info" title="A little context goes a long way" onDismiss={() => setMessageVisible(false)}>Messages support the next action.</Alert>}<Alert tone="success" title="Everything is in place">Use success feedback after a confirmed action.</Alert><Alert tone="warning" title="Review before continuing">Keep the next step clear and specific.</Alert><Alert tone="error" title="An example error">Explain the problem and how to recover.</Alert><div className="row"><LoadingSpinner label="Loading preview" /><span className="text-small text-muted">Loading state</span></div></div></Card></div></div>
    <div className="grid-two"><Card title="Dialogs" description="A focused moment, with a clear way back."><div className="stack"><p className="text-muted">Escape closes the dialog. Focus stays inside while it’s open and returns to the opener.</p><div><Button variant="secondary" onClick={() => setDialogOpen(true)}>Open example dialog</Button></div></div></Card><Card title="Tabs" description="Arrow keys move between these example views."><Tabs label="Example content states" items={[
      { value: 'overview', label: 'Overview', content: <p className="text-muted">A calm default state with room for the information that matters.</p> },
      { value: 'details', label: 'Details', content: <p className="text-muted">A second panel, connected to its tab through accessible labels.</p> },
      { value: 'later', label: 'Unavailable', disabled: true, content: <p>Unavailable example.</p> },
    ]} /></Card></div>
    <Card title="Tables" description="Structured information, with horizontal scrolling on smaller screens."><p className="text-small text-muted preview-table-note">Component inventory — demonstration content.</p><Table caption="Component inventory" columns={columns} rows={rows} /></Card>
    <Card title="Empty states"><EmptyState title="A useful place to begin" description="Describe what belongs here and offer one clear next step." action={<Button variant="secondary" onClick={() => setDialogOpen(true)}>Explore an example</Button>} /></Card>
    <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} title="A moment of focus" description="A reusable dialog for focused decisions." footer={<Button onClick={() => setDialogOpen(false)}>Got it</Button>}><p>This is a UI example. It doesn’t create or change any training data.</p></Dialog>
  </section>
}
