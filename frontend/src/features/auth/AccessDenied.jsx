import { Alert, Button, PageHeader } from '../../components/ui/index.js'
import { useAuth } from './useAuth.js'

export default function AccessDenied() {
  const { user } = useAuth()
  return <><PageHeader title="Access denied" /><Alert tone="error">Your active role does not allow access to this page.</Alert><div><Button to={`/workspace/${user.activeRoles[0].toLowerCase()}`}>Return to your workspace</Button></div></>
}
