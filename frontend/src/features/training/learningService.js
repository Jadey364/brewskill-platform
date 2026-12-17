import { useMemo, useState } from 'react'
import { useAuth } from '../auth/useAuth.js'
import { programId } from './service.js'

const json = (body, method = 'POST') => ({
  method, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body),
})
const query = values => new URLSearchParams(Object.entries(values).filter(([, value]) => value != null && value !== ''))
const library = '/learning/library'
const resource = id => `${library}/${programId(id)}`
const usages = program => `/learning/programs/${programId(program)}/usages`
const assigned = program => `/learning/learner/${programId(program)}`
const lesson = (program, usage) => `${assigned(program)}/${programId(usage)}`
const attempts = (program, usage) => `${lesson(program, usage)}/attempts`
const practicalMedia = '/learning/practical-media'
const kindPath = kind => {
  if (!['source', 'video', 'captions', 'chapters'].includes(kind)) throw new TypeError('Select a learning asset.')
  return kind
}
const parts = (details, source, method) => {
  const body = new FormData()
  body.append('details', new Blob([JSON.stringify(details)], { type: 'application/json' }))
  if (source) body.append('source', source)
  return { method, body }
}
const noStore = { cache: 'no-store' }
const blob = { ...noStore, responseType: 'blob' }

export function createLearningService(request) {
  return {
    library: filters => request(`${library}?${query(filters)}`, noStore),
    details: (id, version) => request(`${resource(id)}?${query({ version })}`, noStore),
    create: (details, source) => request(library, parts(details, source, 'POST')),
    edit: (id, details, source) => request(resource(id), parts(details, source, 'PUT')),
    generate: (id, version, retry) => request(`${resource(id)}/generation${retry ? '/retry' : ''}`, json({ version })),
    cancelGeneration: (id, version) => request(`${resource(id)}/generation`, json({ version, action: 'CANCEL' })),
    generatePractical: (id, version) => request(`${resource(id)}/practical-generation`, json({ version })),
    practicalMedia: (search, skill) => request(`${practicalMedia}?${query({ search, skill })}`, noStore),
    uploadPractical: (details, file) => {
      const options = parts(details, null, 'POST')
      options.body.append('file', file)
      return request(practicalMedia, options)
    },
    previewPractical: id => request(`${practicalMedia}/${encodeURIComponent(id)}/file`, blob),
    reviewPractical: (id, body) => request(`${practicalMedia}/${encodeURIComponent(id)}/review`, json(body)),
    review: (id, body) => request(`${resource(id)}/review`, json(body)),
    staffMedia: (id, version, kind) => request(`${resource(id)}/versions/${programId(version)}/media/${kindPath(kind)}`, blob),
    usages: program => request(usages(program), noStore),
    attach: (program, item) => request(usages(program), json({ resourceId: item.id, version: item.latestApprovedVersion })),
    decide: (program, usage, body) => request(`${usages(program)}/${programId(usage)}/decision`, json(body)),
    assigned: program => request(assigned(program), noStore),
    learn: (program, usage) => request(lesson(program, usage), noStore),
    learnerMedia: (program, usage, kind) => request(`${lesson(program, usage)}/media/${kindPath(kind)}`, blob),
    progress: (program, usage, body) => request(`${lesson(program, usage)}/progress`, json(body)),
    start: (program, usage) => request(attempts(program, usage), { method: 'POST' }),
    submit: (program, usage, id, choices) => request(`${attempts(program, usage)}/${programId(id)}/submit`, json({ choices })),
    result: (program, usage, id) => request(`${attempts(program, usage)}/${programId(id)}/result`, noStore),
    history: (program, usage, page) => request(`${attempts(program, usage)}?${query({ page })}`, noStore),
  }
}

export function useLearningService() {
  const { request } = useAuth()
  return useMemo(() => createLearningService(request), [request])
}

export function useLearningAction() {
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(null)
  async function run(operation, onSuccess) {
    setBusy(true)
    setError(null)
    try {
      const result = await operation()
      onSuccess?.(result)
    } catch (failure) {
      setError(failure.message)
    } finally {
      setBusy(false)
    }
  }
  return { busy, error, run }
}
