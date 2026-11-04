export default function PageHeader({ title, eyebrow, description, actions, headingLevel = 1 }) {
  const Heading = `h${headingLevel}`
  return <div className="page-header"><div className="stack page-header-copy">{eyebrow && <p className="eyebrow">{eyebrow}</p>}<Heading className="text-page">{title}</Heading>{description && <p className="lead">{description}</p>}</div>{actions && <div className="page-header-actions">{actions}</div>}</div>
}
