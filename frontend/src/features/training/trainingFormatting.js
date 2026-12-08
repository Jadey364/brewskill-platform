import { formatDisplayDate } from '../../shared/utils/displayDate.js'

export function formatAssignmentTime(value) { return formatDisplayDate(value, { withTime: true }) }
