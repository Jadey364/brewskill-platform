import { Link, NavLink } from 'react-router-dom'
import Brand from '../../components/Brand.jsx'

export default function PublicLayout({ children }) {
  return <div className="public-layout"><a className="skip-link" href="#main">Skip to content</a><header className="public-header"><div className="public-header-inner"><Brand /><nav aria-label="Public navigation"><NavLink to="/workspace/barista">Workspace</NavLink><NavLink to="/login">Sign in</NavLink></nav></div></header><main id="main" className="public-content">{children}</main><footer className="public-footer"><div><p>BrewSkill</p><p className="text-small text-muted">Barista training and competency workspace.</p></div><Link to="/workspace/barista">Open workspace</Link></footer></div>
}
