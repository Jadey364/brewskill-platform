import { useEffect, useId, useRef, useState } from 'react'
import { createPortal } from 'react-dom'
import { cn } from '../../shared/utils/cn.js'

function tooltipPosition(element) {
  const rect = element.getBoundingClientRect()
  const width = Math.min(320, window.innerWidth - 32)
  const above = rect.bottom > window.innerHeight / 2
  return { left: Math.max(16, Math.min(rect.left, window.innerWidth - width - 16)), top: above ? rect.top - 8 : rect.bottom + 8, width, above, host: element.closest('dialog[open]') ?? document.body }
}

export default function TruncatedText({ value, className }) {
  const id = useId()
  const anchor = useRef(null)
  const hideTimer = useRef(null)
  const [position, setPosition] = useState(null)
  const text = String(value ?? '')
  useEffect(() => {
    if (!position) return undefined
    const reposition = () => setPosition(tooltipPosition(anchor.current))
    window.addEventListener('scroll', reposition, true)
    window.addEventListener('resize', reposition)
    return () => { window.removeEventListener('scroll', reposition, true); window.removeEventListener('resize', reposition); clearTimeout(hideTimer.current) }
  }, [position])
  function show() {
    clearTimeout(hideTimer.current)
    setPosition(tooltipPosition(anchor.current))
  }
  function hide() { hideTimer.current = setTimeout(() => setPosition(null), 150) }
  if (!text) return null
  return <>
    <span ref={anchor} className={cn('truncated-text', className)} tabIndex={0} title={text} aria-describedby={position ? id : undefined}
      onMouseEnter={show} onMouseLeave={hide} onFocus={show} onBlur={() => setPosition(null)} onKeyDown={event => { if (event.key === 'Escape') setPosition(null) }}>{text}</span>
    {position && createPortal(<span role="tooltip" id={id} className="value-tooltip" onMouseEnter={() => clearTimeout(hideTimer.current)} onMouseLeave={hide} style={{ left: position.left, top: position.top, width: position.width, transform: position.above ? 'translateY(-100%)' : undefined }}>{text}</span>, position.host)}
  </>
}
