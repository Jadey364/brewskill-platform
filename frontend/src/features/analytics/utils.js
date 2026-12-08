import { formatDisplayDate } from '../../shared/utils/displayDate.js';

export const score = (value) => (value == null ? "—" : value.toFixed(1));

export const utcDate = (value) =>
  formatDisplayDate(value, { timeZone: "UTC" });
