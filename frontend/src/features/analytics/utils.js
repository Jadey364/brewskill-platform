export const score = (value) => (value == null ? "—" : value.toFixed(1));

export const utcDate = (value) =>
  value ? new Date(value).toISOString().slice(0, 10) : "—";
