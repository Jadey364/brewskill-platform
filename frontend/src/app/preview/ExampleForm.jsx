import { useState } from 'react'
import { Alert, Button, Checkbox, Input, Select, Textarea } from '../../components/ui/index.js'

export default function ExampleForm() {
  const [name, setName] = useState('Example workspace')
  const [error, setError] = useState('')
  const [validated, setValidated] = useState(false)
  function submit(event) {
    event.preventDefault()
    setError(name.trim() ? '' : 'Enter a preview name.')
    setValidated(Boolean(name.trim()))
  }
  return <form className="example-form" onSubmit={submit} noValidate>
    <Input label="Preview name" value={name} onChange={event => { setName(event.target.value); setValidated(false); if (error) setError('') }} error={error} hint="An example field for this component library." required />
    <Select label="Display density" defaultValue="comfortable"><option value="comfortable">Comfortable</option><option value="compact">Compact</option></Select>
    <Textarea label="Notes" placeholder="Add a few details…" hint="Optional supporting text." />
    <Checkbox label="Include helpful hints" defaultChecked />
    <div className="row example-actions"><Button type="submit">Check example form</Button><span className="text-small text-muted">Demo only; values aren’t saved.</span></div>
    {validated && <Alert tone="success" title="Example form checked">Your preview values are valid. Nothing has been saved.</Alert>}
  </form>
}
