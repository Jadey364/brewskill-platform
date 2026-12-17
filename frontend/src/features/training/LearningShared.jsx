import { useEffect, useRef, useState } from 'react'
import { Alert, Badge, Button, DateTime, Select } from '../../components/ui/index.js'
import { useLearningAction } from './learningService.js'
import { readable } from './learningFormat.js'
import './learning.css'

const tones = { APPROVED: 'success', PUBLISHED: 'success', SUCCEEDED: 'success', REJECTED: 'error',
  FAILED: 'error', REVISION_REQUESTED: 'warning', TRAINER_REVIEW: 'info', MANAGER_APPROVAL: 'info' }

export function LearningStatus({ value }) {
  return <Badge tone={tones[value] ?? 'neutral'}>{readable(value)}</Badge>
}

export function LearningError({ error }) {
  return error && <Alert tone="error">{error}</Alert>
}

export function SourceReferences({ sources }) {
  return <details><summary>Source references</summary><ul>
    {sources.map(({ page, quote }, index) => <li key={index}>PDF page {page} · <q>{quote}</q></li>)}
  </ul></details>
}

export function LearningAudit({ entries }) {
  return entries.length > 0 && <ol className="learning-audit">
    {entries.map((entry, index) => <li key={index}>
      <strong>{readable(entry.decision)}</strong> by {readable(entry.role)} #{entry.reviewerId} · <DateTime value={entry.decidedAt} />
      {entry.comments && <p>{entry.comments}</p>}
    </li>)}
  </ol>
}

export function LearningMedia({ load, filename, video, practical = false, initialPosition = 0, onActivity }) {
  const action = useLearningAction()
  const [assets, setAssets] = useState(null)
  const [captionsOn, setCaptionsOn] = useState(true)
  const player = useRef(null)
  useEffect(() => {
    if (!assets) return
    const tracks = player.current.textTracks
    const synchronize = () => setCaptionsOn(tracks[0]?.mode === 'showing')
    tracks.addEventListener('change', synchronize)
    return () => tracks.removeEventListener('change', synchronize)
  }, [assets])
  useEffect(() => () => {
    if (assets) {
      URL.revokeObjectURL(assets.video)
      URL.revokeObjectURL(assets.captions)
    }
  }, [assets])
  function download() {
    action.run(() => load('source'), pdf => {
      const url = URL.createObjectURL(pdf)
      const link = document.createElement('a')
      link.href = url
      link.download = filename || 'source.pdf'
      link.click()
      window.setTimeout(() => URL.revokeObjectURL(url), 1000)
    })
  }
  function play() {
    action.run(() => Promise.all([load('video'), load('captions'),
      practical ? load('chapters').then(file => file.text()).then(JSON.parse) : []])
      .then(async ([clip, track, chapters]) => ({
        clip, track, chapters, transcript: (await track.text()).trim().split(/\r?\n\s*\r?\n/)
          .slice(1).map(cue => cue.split(/\r?\n/).filter(line => !line.includes(' --> ')).join(' ').trim()
            .replaceAll('&lt;', '<').replaceAll('&gt;', '>').replaceAll('&amp;', '&'))
          .filter(Boolean),
      })), ({ clip, track, chapters, transcript }) =>
      setAssets({ video: URL.createObjectURL(clip), captions: URL.createObjectURL(track), chapters, transcript }))
  }
  return <div className="stack">
    <div className="row">
      <Button variant="secondary" loading={action.busy} onClick={download}>Download source PDF</Button>
      {video && !assets && <Button variant="secondary" disabled={action.busy} onClick={play}>Load video</Button>}
    </div>
    <LearningError error={action.error} />
    {assets && <>
      <p className="learning-note">This video uses synthesized narration.</p>
      {assets.chapters.length > 0 && <Select label="Jump to chapter" value=""
        onChange={event => { if (event.target.value !== '') player.current.currentTime = Number(event.target.value) / 1000 }}>
        <option value="">Choose a chapter</option>
        {assets.chapters.map(chapter => <option key={chapter.startMs} value={chapter.startMs}>{chapter.title}</option>)}
      </Select>}
      <video ref={player} className="learning-video" controls preload="metadata" src={assets.video}
        onLoadedMetadata={event => { if (initialPosition < event.currentTarget.duration) event.currentTarget.currentTime = initialPosition }}
        onPause={event => { if (!event.currentTarget.ended) onActivity?.(Math.floor(event.currentTarget.currentTime), false) }}
        onEnded={event => onActivity?.(Math.floor(event.currentTarget.currentTime), true)}>
        <track kind="captions" src={assets.captions} srcLang="en" label="English" default />
      </video>
      <label><input type="checkbox" checked={captionsOn} onChange={event => {
        const showing = event.target.checked
        setCaptionsOn(showing)
        player.current.textTracks[0].mode = showing ? 'showing' : 'hidden'
      }} /> English captions</label>
      {assets.transcript.length > 0 && <details><summary>Video transcript</summary>
        <ol className="stack">{assets.transcript.map((cue, index) => <li key={index}>{cue}</li>)}</ol>
      </details>}
    </>}
  </div>
}
