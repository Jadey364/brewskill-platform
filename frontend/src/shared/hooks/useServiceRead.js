import { useEffect, useState } from 'react'

/** Keyed reads ignore stale responses and expose an explicit retry. */
export function useServiceRead(service, method, args) {
  const input = JSON.stringify(args)
  const [revision, setRevision] = useState(0)
  const [result, setResult] = useState(null)
  const key = JSON.stringify([method, input, revision])

  useEffect(() => {
    let active = true
    Promise.resolve()
      .then(() => service[method](...JSON.parse(input)))
      .then(data => { if (active) setResult({ key, data }) })
      .catch(error => { if (active) setResult({ key, error }) })
    return () => { active = false }
  }, [service, method, input, key])

  const current = result?.key === key ? result : null
  return {
    data: current?.data,
    error: current?.error,
    loading: !current,
    retry: () => setRevision(value => value + 1),
  }
}
