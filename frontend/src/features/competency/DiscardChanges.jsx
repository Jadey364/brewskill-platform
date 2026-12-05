import { useContext } from 'react'
import { UNSAFE_DataRouterContext, useBlocker } from 'react-router-dom'
import { Button, Dialog } from '../../components/ui/index.js'

function NavigationChanges({ dirty, busy }) {
  const blocker = useBlocker(dirty || busy)
  return blocker.state === 'blocked' && <Dialog open title="Leave with unsaved changes?" description="Your changes have not been saved." onClose={blocker.reset}>
    <div className="row"><Button onClick={blocker.reset}>Keep Editing</Button><Button variant="danger" disabled={busy} onClick={blocker.proceed}>Discard Changes</Button></div>
  </Dialog>
}

export default function DiscardChanges({ guard }) {
  const dataRouter = useContext(UNSAFE_DataRouterContext)
  return <>{dataRouter && <NavigationChanges dirty={guard.dirty} busy={guard.busy} />}{guard.confirming && <Dialog open title="Discard unsaved changes?" description="Your changes have not been saved." onClose={guard.keepEditing}>
    <div className="row"><Button onClick={guard.keepEditing}>Keep Editing</Button><Button variant="danger" onClick={guard.discard}>Discard Changes</Button></div>
  </Dialog>}</>
}
