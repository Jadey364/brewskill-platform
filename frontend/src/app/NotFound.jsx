import PublicLayout from './layouts/PublicLayout.jsx'
import { Button, PageHeader } from '../components/ui/index.js'
import BackButton from './components/BackButton.jsx'

export default function NotFound() {
  return <PublicLayout><PageHeader title="Page not found" description="Return to your workspace to continue." actions={<BackButton fallbackTo="/" />} /><div><Button to="/">Return to workspace</Button></div></PublicLayout>
}
