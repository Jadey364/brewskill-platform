import { useId } from 'react'
import { cn } from '../../shared/utils/cn.js'

export default function Card({ as: Container = 'section', title, description, actions, footer, children, className, headingLevel = 3, ...props }) {
  const titleId = useId()
  const Heading = `h${headingLevel}`
  return <Container {...props} className={cn('card', className)} aria-labelledby={title ? titleId : props['aria-labelledby']}>
    {(title || actions) && <div className="card-header"><div className="stack card-heading">{title && <Heading className="text-card" id={titleId}>{title}</Heading>}{description && <p className="text-muted text-small">{description}</p>}</div>{actions}</div>}
    <div className="card-body">{children}</div>
    {footer && <div className="card-footer">{footer}</div>}
  </Container>
}
