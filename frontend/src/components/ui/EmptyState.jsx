import Icon from './Icon.jsx'

export default function EmptyState({ title, description, action, icon = <Icon name="box" /> }) {
  return <div className="empty-state"><span className="empty-state-icon" aria-hidden="true">{icon}</span><div className="stack empty-state-copy"><h3>{title}</h3>{description && <p className="text-muted">{description}</p>}</div>{action}</div>
}
