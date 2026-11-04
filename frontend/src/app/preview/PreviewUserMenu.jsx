import { Link } from 'react-router-dom'
import { Icon } from '../../components/ui/index.js'

export default function PreviewUserMenu() {
  return <details className="user-menu" onBlur={event => { if (event.relatedTarget && !event.currentTarget.contains(event.relatedTarget)) event.currentTarget.open = false }} onKeyDown={event => { if (event.key === 'Escape') { event.currentTarget.open = false; event.currentTarget.querySelector('summary').focus() } }}><summary aria-label="Open preview user menu"><span className="avatar" aria-hidden="true">BS</span><span className="user-menu-label">Preview workspace</span><Icon name="chevron" /></summary><div className="user-menu-panel"><p className="text-small text-muted">Layout preview · no account</p><Link to="/ui">Component library</Link><Link to="/">Public page</Link></div></details>
}
