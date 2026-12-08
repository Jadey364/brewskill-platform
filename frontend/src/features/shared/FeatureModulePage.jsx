import { useMemo, useState } from 'react'
import { useOutletContext, useParams } from 'react-router-dom'
import { Alert, Badge, Button, Card, EmptyState, Input, PageHeader, Select, Table, Textarea } from '../../components/ui/index.js'
import { featureModules } from '../moduleRegistry.js'
import BackButton from '../../app/components/BackButton.jsx'

const statuses = { ACTIVE: 'success', ISSUED: 'success', ASSESSED: 'success', IN_PROGRESS: 'info', PENDING: 'warning', DRAFT: 'neutral', INACTIVE: 'neutral', LOCKED: 'error', REVIEW_REQUIRED: 'warning', SUGGESTED: 'info', AVAILABLE: 'success' }
const EMPTY_ROWS = []
const displayValue = value => Array.isArray(value) ? value.join(', ') : value === null || value === undefined || value === '' ? 'Not set' : String(value)
const fillPath = (template, row = {}) => template.replace(/:([A-Za-z]+)/g, (_, key) => encodeURIComponent(row[key] ?? row.id ?? ''))
const findRecord = (rows, recordId) => rows?.find(row => Object.values(row).some(value => String(value) === String(recordId)))

function StatusValue({ value }) {
  const text = displayValue(value)
  return <Badge tone={statuses[String(value).toUpperCase()] ?? 'neutral'}>{text.replaceAll('_', ' ')}</Badge>
}
function DataValue({ value, format }) { return format === 'status' ? <StatusValue value={value} /> : <span>{displayValue(value)}</span> }

function ModuleList({ page, role }) {
  const [query, setQuery] = useState('')
  const rows = page.rows ?? EMPTY_ROWS
  const visibleRows = useMemo(() => {
    const normalized = query.trim().toLowerCase()
    return normalized ? rows.filter(row => Object.values(row).some(value => displayValue(value).toLowerCase().includes(normalized))) : rows
  }, [query, rows])
  const base = `/workspace/${role.toLowerCase()}/`
  const columns = (page.columns ?? []).map(column => ({ key: column.key, header: column.label, render: row => <DataValue value={row[column.key]} format={column.format} /> }))
  if (page.detailPath) columns.push({ key: 'actions', layout: 'actions', header: 'Details', render: row => <Button variant="ghost" to={`${base}${fillPath(page.detailPath, row)}`}>View details</Button> })
  return <>
    <div className="module-toolbar"><Input label="Search sample records" type="search" value={query} onChange={event => setQuery(event.target.value)} />{page.createPath && <Button to={`${base}${page.createPath}`}>Create {page.entityLabel}</Button>}</div>
    {visibleRows.length ? <Table caption={`${page.title} sample records`} columns={columns} rows={visibleRows} emptyMessage="No matching sample records." /> : <EmptyState title={page.emptyTitle ?? 'No sample records'} description="This list is ready for the module owner to connect to an approved service." />}
  </>
}

function FormField({ field, value, onChange }) {
  if (field.type === 'textarea') return <Textarea label={field.label} name={field.name} required={field.required} hint={field.hint} value={value ?? ''} onChange={onChange} />
  if (field.type === 'select') return <Select label={field.label} name={field.name} required={field.required} hint={field.hint} value={value ?? ''} onChange={onChange}><option value="">Choose an option</option>{(field.options ?? []).map(option => typeof option === 'string' ? <option key={option} value={option}>{option}</option> : <option key={option.value} value={option.value}>{option.label}</option>)}</Select>
  return <Input label={field.label} type={field.type ?? 'text'} name={field.name} required={field.required} hint={field.hint} accept={field.accept} value={field.type === 'file' ? undefined : value ?? ''} onChange={onChange} />
}

function ModuleForm({ page, row, role }) {
  const [values, setValues] = useState(() => Object.fromEntries((page.fields ?? []).map(field => [field.name, field.type === 'file' ? undefined : displayValue(row?.[field.name]) === 'Not set' ? '' : displayValue(row?.[field.name])])))
  const [notice, setNotice] = useState('')
  const upload = page.kind === 'upload'
  function update(event) {
    const { name, value, files } = event.target
    setValues(current => ({ ...current, [name]: files?.[0] ?? value }))
    setNotice('')
  }
  function submit(event) {
    event.preventDefault()
    setNotice(upload ? 'Local submission preview only. No evidence was uploaded or saved.' : 'Form preview only. No changes were saved.')
  }
  return <div className="module-form-layout">
    {notice && <Alert tone="info">{notice}</Alert>}{page.notice && <Alert tone="warning">{page.notice}</Alert>}
    <Card title={page.kind === 'assessment' ? 'Criteria and feedback' : upload ? 'Evidence and notes' : `${page.entityLabel ?? 'Record'} details`}>
      <form className="module-form" onSubmit={submit}>
        {page.fields?.map(field => <FormField key={field.name} field={field} value={values[field.name]} onChange={update} />)}
        {upload && values.evidence && <p className="text-small text-muted">Selected file: {values.evidence.name} (local preview only)</p>}
        {page.kind === 'assessment' && <div className="module-weight-summary"><strong>Weighted score summary</strong><p className="text-small text-muted">Scoring scale and criterion weights are supplied by the competency model; no calculation is performed here.</p></div>}
        <div className="row"><Button type="submit">{upload ? 'Check submission fields' : page.kind === 'assessment' ? 'Check assessment fields' : 'Check fields'}</Button><Button variant="secondary" to={`/workspace/${role.toLowerCase()}/${page.cancelPath ?? page.basePath}`}>Cancel</Button></div>
      </form>
    </Card>
  </div>
}

function ModuleDetail({ page, row, role }) {
  if (!row) return <EmptyState title="Record not found in sample data" description="This detail route is ready for the module service to load a record." />
  const base = `/workspace/${role.toLowerCase()}/`
  const editTo = page.editPath ? `${base}${fillPath(page.editPath, row)}` : null
  return <>
    <Card title={page.fields?.[0] ? displayValue(row[page.fields[0].key]) : 'Details'} actions={editTo && <Button variant="secondary" to={editTo}>Edit</Button>}>
      <dl className="module-detail-list">{page.fields?.map(field => <div key={field.key}><dt>{field.label}</dt><dd><DataValue value={row[field.key]} format={field.format} /></dd></div>)}</dl>
    </Card>
    {page.sections?.map(section => <Card key={section.title} title={section.title} description={section.description}>
      {section.rows ? <Table caption={`${section.title} sample records`} columns={[...section.columns.map(column => ({ key: column.key, header: column.label, render: item => <DataValue value={item[column.key]} format={column.format} /> })), ...(section.linkPath ? [{ key: 'details', layout: 'actions', header: 'Details', render: item => <Button variant="ghost" to={`${base}${fillPath(section.linkPath, item)}`}>View details</Button> }] : [])]} rows={section.rows} /> : <EmptyState title="Details unavailable" description={section.description} />}
    </Card>)}
    {page.primaryPath && <div className="row"><Button to={`${base}${fillPath(page.primaryPath, row)}`}>{page.primaryLabel}</Button></div>}
  </>
}

function CertificateView({ page, row, role }) {
  if (!row) return <ModuleDetail page={page} row={row} role={role} />
  return <>
    <Card className="certificate-preview" title="Certificate layout" description="Illustrative certificate only. Issuance, verification and eligibility are not connected.">
      <div className="certificate-preview-content">
        <p className="text-small text-muted">BREWSKILL · CERTIFICATE</p>
        <h2>{row.name}</h2>
        <p>Presented to</p>
        <strong>{row.barista}</strong>
        <p className="text-small text-muted">{row.issuedAt ? `Sample issue date: ${row.issuedAt}` : 'Issue date is not set.'}</p>
      </div>
    </Card>
    <ModuleDetail page={page} row={row} role={role} />
  </>
}

function AnalyticsView({ page }) {
  return <>
    <Alert tone="info" title="Illustrative values">{page.description}</Alert>
    <div className="analytics-grid">
      <Card title="Skill score comparison" description="Sample values shown for chart layout only."><div className="analytics-bars">{page.rows.map(item => <div className="analytics-bar-row" key={item.id}><div className="analytics-bar-label"><span>{item.skill}</span><span>{item.score}% / sample target {item.target}%</span></div><div className="analytics-track"><span style={{ width: `${item.score}%` }} /></div></div>)}</div></Card>
      <Card title="Progress history" description="Sample periods; no assessment history is connected."><div className="analytics-history">{page.history.map(item => <div key={item.period}><span>{item.period}</span><strong>{item.score}%</strong></div>)}</div></Card>
    </div>
    <Card title="Skill gaps and target comparison" description="Thresholds and gap rules are not configured."><Table caption="Illustrative skill gap comparison" columns={[{ key: 'skill', layout: 'text', header: 'Skill', rowHeader: true }, { key: 'score', layout: 'number', header: 'Sample score', render: row => `${row.score}%` }, { key: 'target', layout: 'number', header: 'Illustrative target', render: row => `${row.target}%` }, { key: 'status', layout: 'nowrap', header: 'Comparison', render: row => <StatusValue value={row.score < row.target ? 'REVIEW_REQUIRED' : 'AVAILABLE'} /> }]} rows={page.rows} /></Card>
  </>
}

export default function FeatureModulePage({ pageKey }) {
  const { role, label } = useOutletContext()
  const params = useParams()
  const entry = featureModules.flatMap(feature => feature.pages.map(page => ({ feature, page }))).find(item => item.page.key === pageKey)
  if (!entry) return <EmptyState title="Module page not found" />
  const { feature, page } = entry
  const recordId = params.recordId
  const row = page.fixedRecordId ? findRecord(page.rows, page.fixedRecordId) : findRecord(page.rows, recordId)
  return <>
    <PageHeader title={role === 'BARISTA' && page.key === 'analytics-overview' ? 'My Competency Profile' : page.title} eyebrow={`${label} workspace · ${feature.title}`} description={page.description} actions={<><BackButton fallbackTo={`/workspace/${role.toLowerCase()}`} /><Badge tone="info">Sample data</Badge></>} />
    {page.kind === 'list' && <ModuleList page={page} role={role} />}
    {page.kind === 'detail' && <ModuleDetail page={page} row={row} role={role} />}
    {['form', 'upload', 'assessment'].includes(page.kind) && <ModuleForm page={page} row={row} role={role} />}
    {page.kind === 'analytics' && <AnalyticsView page={page} />}
    {page.kind === 'certificate' && <CertificateView page={page} row={row} role={role} />}
  </>
}
