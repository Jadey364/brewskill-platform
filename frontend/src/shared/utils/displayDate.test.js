import { expect, it } from 'vitest'
import { formatDisplayDate } from './displayDate.js'

it('keeps date-only values on their original calendar day in every display timezone', () => {
  expect(formatDisplayDate('2026-01-01', { timeZone: 'America/Los_Angeles' })).toBe('01 Jan 2026')
  expect(formatDisplayDate('2026-01-01', { timeZone: 'Asia/Ho_Chi_Minh' })).toBe('01 Jan 2026')
})

it('formats instants in the requested timezone without changing the source value', () => {
  const instant = '2026-01-01T00:30:00Z'
  expect(formatDisplayDate(instant, { withTime: true, timeZone: 'UTC' })).toBe('01 Jan 2026, 00:30')
  expect(formatDisplayDate(instant, { withTime: true, timeZone: 'America/Los_Angeles' })).toBe('31 Dec 2025, 16:30')
  expect(instant).toBe('2026-01-01T00:30:00Z')
})

it('keeps local timestamps in the existing browser timezone and handles missing values', () => {
  const instant = '2026-12-08T03:00:00Z'
  expect(formatDisplayDate(instant, { withTime: true })).toBe(formatDisplayDate(instant, { withTime: true, timeZone: Intl.DateTimeFormat().resolvedOptions().timeZone }))
  expect(formatDisplayDate(null)).toBe('—')
  expect(formatDisplayDate('not a date')).toBe('—')
})
