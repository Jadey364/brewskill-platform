import { useNavigate } from 'react-router-dom'
import Button from '../../components/ui/Button.jsx'
import Icon from '../../components/ui/Icon.jsx'

export default function BackButton({ fallbackTo, to, disabled = false }) {
  const navigate = useNavigate()

  function goBack() {
    const index = window.history.state?.idx
    if (Number.isInteger(index) && index > 0) {
      navigate(-1)
      return
    }
    navigate(fallbackTo, { replace: true })
  }

  return <Button variant="secondary" icon={<Icon name="arrow-left" />} to={to} disabled={disabled} onClick={to ? undefined : goBack}>Back</Button>
}
