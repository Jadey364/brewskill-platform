import { useEffect, useState } from 'react'

export default function useUnsavedForm(dirty, busy, onClose) {
  const [confirming, setConfirming] = useState(false)
  useEffect(() => {
    if (!dirty) return
    function beforeUnload(event) { event.preventDefault(); event.returnValue = '' }
    window.addEventListener('beforeunload', beforeUnload)
    return () => window.removeEventListener('beforeunload', beforeUnload)
  }, [dirty])
  return {
    dirty,
    busy,
    confirming,
    requestClose: () => { if (!busy) { if (dirty) setConfirming(true); else onClose() } },
    keepEditing: () => setConfirming(false),
    discard: () => { if (!busy) onClose() },
  }
}
