import { useState } from 'react'
import { Alert, Button, Card, Dialog, EmptyState, Input, Select, Textarea } from '../../components/ui/index.js'
import { useTrainingRead } from './useTrainingRead.js'
import { ReadState } from './TrainingReadComponents.jsx'

const labels = { THEORY_NOTE: 'Theory Note', REFERENCE_LINK: 'Reference Link', PDF_DOCUMENT: 'PDF Document' }
export default function TrainingMaterialsPanel({ service, program, editable = false, onVersion }) {
  const read = useTrainingRead(service, 'materials', [program.id])
  const [editor, setEditor] = useState(null), [viewing, setViewing] = useState(null), [removing, setRemoving] = useState(null)
  const [pending, setPending] = useState(false), [failure, setFailure] = useState(null)
  const [file, setFile] = useState(null), [version, setVersion] = useState(program.version)
  function open(material = {}) { setVersion(program.version); setEditor({ title: '', category: 'THEORY_NOTE', content: '', referenceUrl: '', programSkillId: '', ...material }); setFile(null); setFailure(null) }
  function changed(nextVersion) { if (nextVersion != null) { setVersion(nextVersion); onVersion?.(nextVersion) }; read.retry() }
  async function save(event) {
    event.preventDefault(); if (pending) return
    if (!editor.title.trim() || editor.category === 'THEORY_NOTE' && !editor.content.trim()) { setFailure(new Error('Enter a title and required theory content.')); return }
    if (editor.category === 'PDF_DOCUMENT' && !editor.documentAvailable && !file) { setFailure(new Error('Select a PDF document.')); return }
    if (file && (file.size > 10 * 1024 * 1024 || !file.name.toLowerCase().endsWith('.pdf'))) { setFailure(new Error('Select a PDF document of at most 10 MB.')); return }
    setPending(true); setFailure(null)
    let saved
    try {
      saved = await service.saveMaterial(program.id, editor.id, { version, title: editor.title, category: editor.category, content: editor.content, referenceUrl: editor.category === 'REFERENCE_LINK' ? editor.referenceUrl : null, programSkillId: editor.programSkillId ? Number(editor.programSkillId) : null })
      setEditor(saved); setVersion(saved.programVersion); onVersion?.(saved.programVersion)
      if (file) saved = await service.uploadDocument(program.id, saved.id, saved.programVersion, file)
      changed(saved.programVersion); setEditor(null)
    } catch (error) { setFailure(error); if (saved) read.retry() } finally { setPending(false) }
  }
  async function remove() {
    if (pending) return
    setPending(true); setFailure(null)
    try { const next = await service.removeMaterial(program.id, removing.id, program.version); changed(next); setRemoving(null) } catch (error) { setFailure(error) } finally { setPending(false) }
  }
  async function download(material) {
    if (pending) return
    setPending(true); setFailure(null)
    try {
      const blob = await service.downloadDocument(program.id, material.id)
      const url = URL.createObjectURL(blob), link = document.createElement('a')
      link.href = url; link.download = material.documentName || 'theory.pdf'; link.click(); setTimeout(() => URL.revokeObjectURL(url), 60000)
    } catch (error) { setFailure(error) } finally { setPending(false) }
  }
  return <div className="stack">
    <div className="row training-pagination"><p>Theory and supplementary reference only. Practical coaching takes place face-to-face.</p>{editable && <Button onClick={() => open()}>Add Training Material</Button>}</div>
    {failure && !editor && !removing && <Alert tone="error">{failure.message}</Alert>}
    <ReadState read={read} label="Loading theoretical materials">{read.data && <>
      {read.data.length === 0 && <EmptyState title="No training materials yet" description="Theoretical notes, reference links and PDF documents will appear here." />}
      {read.data.map(material => <Card key={material.id} title={material.title} description={`${labels[material.category]} · ${material.programSkillId == null ? 'Program overview' : program.skills.find(skill => skill.linkId === material.programSkillId)?.name ?? 'Linked competency'}`}><div className="training-material-actions"><Button variant="secondary" onClick={() => setViewing(material)}>View Material</Button>{material.category === 'REFERENCE_LINK' && /^https:\/\//i.test(material.referenceUrl ?? '') && <Button to={material.referenceUrl} target="_blank" rel="noopener noreferrer">Open Reference</Button>}{material.category === 'PDF_DOCUMENT' && (material.documentAvailable ? <Button variant="secondary" disabled={pending} onClick={() => download(material)}>Download PDF</Button> : <span className="text-muted">Document not yet available</span>)}{editable && <><Button variant="ghost" onClick={() => open(material)}>Edit Material</Button><Button variant="ghost" onClick={() => { setRemoving(material); setFailure(null) }}>Remove Material</Button></>}</div></Card>)}
    </>}</ReadState>
    <Dialog open={Boolean(editor)} title={editor?.id ? 'Edit Training Material' : 'Add Training Material'} onClose={() => { if (!pending) setEditor(null) }} footer={<><Button variant="secondary" disabled={pending} onClick={() => setEditor(null)}>Cancel Material</Button><Button type="submit" form={`material-${program.id}`} loading={pending}>Save Material</Button></>}>
      {editor && <form id={`material-${program.id}`} className="stack" onSubmit={save}><fieldset disabled={pending} className="training-form-fields stack"><Input label="Material Title" required maxLength={200} value={editor.title} onChange={event => setEditor({ ...editor, title: event.target.value })} /><Select label="Material Category" disabled={Boolean(editor.id)} value={editor.category} onChange={event => setEditor({ ...editor, category: event.target.value })}>{Object.entries(labels).map(([key,label]) => <option key={key} value={key}>{label}</option>)}</Select><Select label="Material competency" value={editor.programSkillId ?? ''} onChange={event => setEditor({ ...editor, programSkillId: event.target.value })}><option value="">Program overview</option>{program.skills.map(skill => <option key={skill.linkId} value={skill.linkId}>{skill.name}</option>)}</Select>{editor.category === 'REFERENCE_LINK' && <Input label="Reference URL" required type="url" maxLength={2048} value={editor.referenceUrl ?? ''} onChange={event => setEditor({ ...editor, referenceUrl: event.target.value })} hint="HTTPS reference links only." />}<Textarea label={editor.category === 'THEORY_NOTE' ? 'Theoretical Knowledge' : 'Reference description'} required={editor.category === 'THEORY_NOTE'} maxLength={20000} rows={8} value={editor.content} onChange={event => setEditor({ ...editor, content: event.target.value })} />{editor.category === 'PDF_DOCUMENT' && <Input label="PDF Theory Document" type="file" accept="application/pdf,.pdf" onChange={event => setFile(event.target.files?.[0] ?? null)} hint="Static, unencrypted PDF; maximum 10 MB and 100 pages. No forms, scripts or attachments." />}</fieldset>{failure && <Alert tone="error"><p>{failure.message}</p><p>Review the saved materials if the outcome is uncertain. A saved PDF entry may still need its document.</p></Alert>}</form>}
    </Dialog>
    <Dialog open={Boolean(viewing)} title={viewing?.title ?? 'Training Material'} onClose={() => setViewing(null)} footer={<Button onClick={() => setViewing(null)}>Close Material</Button>}>{viewing && <div className="stack"><p>{labels[viewing.category]}</p><p className="training-material-content">{viewing.content || 'Supplementary theory reference.'}</p>{viewing.referenceUrl && /^https:\/\//i.test(viewing.referenceUrl) && <Button to={viewing.referenceUrl} target="_blank" rel="noopener noreferrer">Open Reference</Button>}{viewing.documentAvailable && <Button disabled={pending} onClick={() => download(viewing)}>Download PDF</Button>}</div>}</Dialog>
    <Dialog open={Boolean(removing)} title="Remove Training Material?" onClose={() => { if (!pending) setRemoving(null) }} footer={<><Button variant="secondary" disabled={pending} onClick={() => setRemoving(null)}>Keep Material</Button><Button variant="danger" loading={pending} onClick={remove}>Confirm Removal</Button></>}><p>Remove “{removing?.title}” from this program? Other programs and their document copies remain available.</p>{failure && <Alert tone="error">{failure.message}</Alert>}</Dialog>
  </div>
}
