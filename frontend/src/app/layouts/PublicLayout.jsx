import { Link, NavLink } from 'react-router-dom'
import Brand from '../../components/Brand.jsx'

export default function PublicLayout({ children }) {
  return <div className="public-layout"><a className="skip-link" href="#main">Skip to content</a><header className="public-header"><div className="public-header-inner"><Brand /><nav aria-label="Public navigation"><NavLink to="/ui" end>UI library</NavLink><NavLink to="/ui/dashboard">Workspace preview <span aria-hidden="true">↗</span></NavLink></nav></div></header><main id="main" className="public-content">{children}</main><footer className="public-footer"><div><p>BrewSkill</p><p className="text-small text-muted">Built for Baristas, Trainers, and Managers.</p></div><Link to="/ui">Made for thoughtful progress <span aria-hidden="true">↗</span></Link></footer></div>
}
