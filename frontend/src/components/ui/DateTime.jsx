import { formatDisplayDate } from '../../shared/utils/displayDate.js'

export default function DateTime({ value, withTime = false, timeZone, empty = '—' }) {
  if (!value) return <span className="date-time">{empty}</span>
  return <time className="date-time" dateTime={value} title={value}>{formatDisplayDate(value, { withTime, timeZone })}</time>
}
