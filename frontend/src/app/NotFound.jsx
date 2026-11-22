import PublicLayout from './layouts/PublicLayout.jsx'
import { Button, PageHeader } from '../components/ui/index.js'
import BackButton from './components/BackButton.jsx'

export default function NotFound() {
  return <PublicLayout><PageHeader title="Page not found" description="Choose a workspace to continue." actions={<BackButton fallbackTo="/workspace/barista" />} /><div><Button to="/workspace/barista">Open Barista workspace</Button></div></PublicLayout>
}
