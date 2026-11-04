import PublicLayout from './layouts/PublicLayout.jsx'
import { Badge, Button, Card, Icon, PageHeader } from '../components/ui/index.js'

export default function App() {
  return <PublicLayout><section className="landing-intro stack stack-lg"><Badge tone="neutral">A foundation for better practice</Badge><PageHeader title="BrewSkill" description="Web-Based Barista Training & Competency Assessment Platform" /><p className="landing-copy">Connecting barista practice with clear competency standards and meaningful feedback.</p><div className="row"><Button to="/ui" icon={<Icon name="layers" />}>Explore the UI foundation</Button><Button to="/ui/dashboard" variant="secondary">Open workspace preview <Icon name="arrow" /></Button></div><p className="text-small text-muted">Project foundation · Feature development ahead</p></section>
    <div className="grid-three"><Card headingLevel={2} title="Clear standards" description="A shared language for learning."><p className="text-muted">Competency groups, skills, and criteria will shape a consistent training experience.</p></Card><Card headingLevel={2} title="Considered practice" description="A focused space for growth."><p className="text-muted">Practice evidence and trainer feedback will connect learning with progress.</p></Card><Card headingLevel={2} title="Meaningful progress" description="An evidence-led perspective."><p className="text-muted">Competency insights will guide the next steps in professional development.</p></Card></div>
    <Card headingLevel={2} title="The learning journey"><p className="text-muted">Define competencies → Create training programs → Practice → Submit evidence → Assess performance → Calculate competency scores → Analyze skill gaps → Recommend training → Certification.</p></Card>
    <p className="text-small text-muted">This application establishes the technical and UI foundations. Training, assessment, analytics, and certification use cases are planned.</p>
  </PublicLayout>
}
