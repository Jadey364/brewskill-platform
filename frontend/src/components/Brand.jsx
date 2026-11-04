import { Link } from 'react-router-dom'
import Icon from './ui/Icon.jsx'

export default function Brand() {
  return <Link to="/" className="brand" aria-label="BrewSkill home"><span className="brand-mark"><Icon name="cup" /></span><span>BrewSkill<span className="brand-caption">Training & competency</span></span></Link>
}
