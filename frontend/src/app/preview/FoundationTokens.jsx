import { Card } from '../../components/ui/index.js'

const palette = [
  ['Espresso brown', 'primary'], ['Dark espresso', 'primary-hover'], ['Coffee caramel', 'secondary'],
  ['Warm cream', 'background'], ['White surface', 'surface'], ['Light beige', 'surface-alt'],
  ['Dark charcoal', 'text-primary'], ['Warm gray', 'text-secondary'], ['Soft border', 'border'],
  ['Muted green', 'success'], ['Amber', 'warning'], ['Muted red', 'error'],
]
const scale = [[1, 4], [2, 8], [3, 12], [4, 16], [6, 24], [8, 32], [12, 48], [16, 64]]

export default function FoundationTokens() {
  return <section className="section-block" id="tokens" aria-labelledby="tokens-title"><div className="section-heading"><div><p className="eyebrow">01 / Foundations</p><h2 id="tokens-title">Warmth, with clarity.</h2><p>A restrained palette, a readable type scale, and room to breathe.</p></div><span className="text-small text-muted">12 core color tokens</span></div>
    <div className="palette-grid">{palette.map(([name, token]) => <div className="swatch" key={token}><div className={`swatch-color swatch--${token}`} aria-hidden="true" /><div className="swatch-label"><strong>{name}</strong><code>--color-{token}</code></div></div>)}</div>
    <div className="grid-two"><Card title="Typography" description="Inter · designed for everyday reading"><div className="stack"><div className="type-sample"><p className="text-page">A clear direction</p><span className="text-small text-muted">Page heading · 30px / 700</span></div><div className="type-sample"><p className="text-section">One step at a time</p><span className="text-small text-muted">Section heading · 24px / 600</span></div><div className="type-sample"><p className="text-card">Considered details</p><span className="text-small text-muted">Card heading · 18px / 600</span></div><div className="type-sample"><p>Consistent, readable, and approachable.</p><span className="text-small text-muted">Body · 15px / 400 · responsive headings</span></div></div></Card>
      <Card title="Spacing" description="A consistent rhythm across every screen"><div className="space-scale">{scale.map(([token, pixels]) => <div key={token} className="space-sample"><code>{pixels}px</code><span className={`space-size-${token}`} aria-hidden="true" /></div>)}</div><p className="text-small text-muted">Cards use 24px padding. Controls share a 44px minimum height and 8px radius.</p></Card></div>
  </section>
}
