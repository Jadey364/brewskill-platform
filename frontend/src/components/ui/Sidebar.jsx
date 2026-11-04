import { NavLink } from 'react-router-dom'
import Brand from '../Brand.jsx'
import Icon from './Icon.jsx'

export default function Sidebar({ items, onNavigate, showBrand = true, label = 'Workspace', support, footer }) {
  return <aside className="sidebar" aria-label="Workspace sidebar">
    {showBrand && <div className="sidebar-brand"><Brand /></div>}
    <div className="sidebar-content"><p className="sidebar-label">{label}</p><nav aria-label="Workspace navigation"><ul>{items.map(item => <li key={item.to}><NavLink to={item.to} end={item.end ?? true} onClick={onNavigate} className={({ isActive }) => isActive ? 'sidebar-link is-active' : 'sidebar-link'}><Icon name={item.icon ?? 'grid'} />{item.label}</NavLink></li>)}</ul></nav>{support}</div>
    {footer && <div className="sidebar-footer">{footer}</div>}
  </aside>
}
