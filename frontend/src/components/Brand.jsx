import { Link } from 'react-router-dom'
import BrandMark from './BrandMark.jsx'

export default function Brand() {
  return <Link to="/" className="brand" aria-label="BrewSkill home"><span className="brand-mark"><BrandMark /></span><span>BrewSkill<span className="brand-caption">Training & competency</span></span></Link>
}
