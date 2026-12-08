import { Link, NavLink } from 'react-router-dom'
import Brand from '../../components/Brand.jsx'

export default function PublicLayout({ children }) {
  return <div className="public-layout">
    <a className="skip-link" href="#main">Skip to content</a>
    <aside className="auth-hero" aria-label="BrewSkill — The Art of Mastery">
      <Brand />
      <div className="auth-hero-copy"><p className="eyebrow">The art of mastery</p><p className="auth-editorial">Master the craft.<br /><em>Measure the growth.</em></p><p className="auth-hero-description">Build expertise, one skill at a time. Your barista competency journey starts here.</p></div>
      <p className="auth-hero-footer">BrewSkill / Train · Practice · Assess</p>
    </aside>
    <div className="auth-panel">
      <header className="public-header"><div className="public-header-inner"><nav aria-label="Public navigation"><NavLink to="/">Workspace</NavLink><NavLink to="/login">Sign in</NavLink></nav></div></header>
      <main id="main" className="public-content">{children}</main>
      <footer className="public-footer"><div><p>BrewSkill</p><p className="text-small text-muted">The Art of Mastery.</p></div><Link to="/">Open workspace</Link></footer>
    </div>
  </div>
}
