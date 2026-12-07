import { useRef, useState } from 'react'
import { Alert, Button, Dialog } from '../../components/ui/index.js'

export default function DeleteSkillDialog({ skill, blockers = [], onClose, onDelete }) {
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const pending = useRef(false)
  const cancel = useRef(null)
  async function remove() {
    if (pending.current || blockers.length || skill.assessmentProtected) return
    pending.current = true; setBusy(true); setError('')
    try { await onDelete() }
    catch (failure) { setError(failure.message || 'The skill could not be deleted.') }
    finally { pending.current = false; setBusy(false) }
  }
  return <Dialog open title="Delete Skill" initialFocusRef={cancel} onClose={() => { if (!pending.current) onClose() }}>
    <div className="stack">
      <p>Delete “{skill.name}” and its assessment criteria? This action cannot be undone.</p>
      {skill.assessmentProtected && <Alert tone="warning">Cannot delete skill because it is already linked to existing assessments. Consider archiving it instead.</Alert>}
      {error && <Alert tone="error">{error}</Alert>}
      {blockers.length > 0 && <Alert tone="warning">{blockers.join(' ')}</Alert>}
      <div className="row competency-form-actions"><Button ref={cancel} variant="secondary" onClick={onClose} disabled={busy}>Cancel</Button><Button variant="danger" loading={busy} disabled={skill.assessmentProtected || blockers.length > 0} onClick={remove}>Delete Skill</Button></div>
    </div>
  </Dialog>
}

