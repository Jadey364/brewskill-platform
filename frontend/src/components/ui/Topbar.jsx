import { Link } from 'react-router-dom'
import Button from './Button.jsx'
import Icon from './Icon.jsx'

export default function Topbar({ breadcrumbs = [], onMenuClick, navigationId, navigationExpanded = false, userMenu }) {
  return <header className="topbar"><div className="topbar-context">{onMenuClick && <Button variant="ghost" className="icon-button navigation-toggle" aria-label="Open navigation" aria-haspopup="dialog" aria-expanded={navigationExpanded} aria-controls={navigationExpanded ? navigationId : undefined} onClick={onMenuClick} icon={<Icon name="menu" />} />}<nav aria-label="Breadcrumb"><ol className="breadcrumbs">{breadcrumbs.map((crumb, index) => <li key={crumb.label}>{index > 0 && <span aria-hidden="true">/</span>}{crumb.to ? <Link to={crumb.to}>{crumb.label}</Link> : <span aria-current={index === breadcrumbs.length - 1 ? 'page' : undefined}>{crumb.label}</span>}</li>)}</ol></nav></div>{userMenu}</header>
}
