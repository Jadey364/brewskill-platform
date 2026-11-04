import { useId, useRef, useState } from 'react'

export default function Tabs({ label, items, value, defaultValue, onValueChange }) {
  const id = useId()
  const refs = useRef({})
  const [internalValue, setInternalValue] = useState(defaultValue ?? items.find(item => !item.disabled)?.value)
  const enabled = items.filter(item => !item.disabled)
  const selected = value ?? internalValue
  function activate(next) {
    if (value === undefined) setInternalValue(next)
    onValueChange?.(next)
  }
  function keyboard(event, current) {
    const position = enabled.findIndex(item => item.value === current)
    const positions = { ArrowRight: (position + 1) % enabled.length, ArrowLeft: (position - 1 + enabled.length) % enabled.length, Home: 0, End: enabled.length - 1 }
    if (!(event.key in positions)) return
    event.preventDefault()
    const next = enabled[positions[event.key]]?.value
    if (next) { activate(next); refs.current[next]?.focus() }
  }
  return <div className="tabs"><div className="tab-list" role="tablist" aria-label={label}>
    {items.map(item => <button ref={node => { refs.current[item.value] = node }} key={item.value} type="button" role="tab" id={`${id}-tab-${item.value}`} aria-controls={`${id}-panel-${item.value}`} aria-selected={selected === item.value} tabIndex={selected === item.value ? 0 : -1} disabled={item.disabled} onKeyDown={event => keyboard(event, item.value)} onClick={() => activate(item.value)}>{item.label}</button>)}
  </div>{items.map(item => <div key={item.value} role="tabpanel" id={`${id}-panel-${item.value}`} aria-labelledby={`${id}-tab-${item.value}`} tabIndex={0} hidden={selected !== item.value} className="tab-panel">{item.content}</div>)}</div>
}
