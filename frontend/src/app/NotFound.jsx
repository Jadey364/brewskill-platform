import PublicLayout from './layouts/PublicLayout.jsx'
import { Button, PageHeader } from '../components/ui/index.js'

export default function NotFound() {
  return <PublicLayout><PageHeader title="Page not found" description="This page is unavailable." /><div><Button to="/">Return to BrewSkill</Button></div></PublicLayout>
}
