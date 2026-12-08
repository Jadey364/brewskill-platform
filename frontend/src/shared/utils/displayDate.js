// Calendar dates stay calendar dates; instants keep the caller's timezone.
export function formatDisplayDate(value, { withTime = false, timeZone } = {}) {
  if (!value) return '—'
  const calendarDate = /^\d{4}-\d{2}-\d{2}$/.test(value)
  const date = new Date(calendarDate ? `${value}T00:00:00Z` : value)
  if (Number.isNaN(date.getTime())) return '—'
  return new Intl.DateTimeFormat('en-GB', {
    day: '2-digit', month: 'short', year: 'numeric',
    ...(withTime && !calendarDate ? { hour: '2-digit', minute: '2-digit', hourCycle: 'h23' } : {}),
    ...(calendarDate ? { timeZone: 'UTC' } : timeZone ? { timeZone } : {}),
  }).format(date)
}
