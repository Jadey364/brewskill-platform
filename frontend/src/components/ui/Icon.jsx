const paths = {
  cup: 'M4 8h12v7a5 5 0 0 1-5 5H9a5 5 0 0 1-5-5V8Zm12 1h2a3 3 0 0 1 0 6h-2M8 4V2m5 2V2',
  menu: 'M4 6h16M4 12h16M4 18h16',
  close: 'm6 6 12 12M18 6 6 18',
  arrow: 'M4 12h16m-6-6 6 6-6 6',
  'arrow-left': 'M20 12H4m6 6-6-6 6-6',
  grid: 'M3 3h7v7H3V3Zm11 0h7v7h-7V3ZM3 14h7v7H3v-7Zm11 0h7v7h-7v-7Z',
  layers: 'm12 3 9 5-9 5-9-5 9-5Zm-9 9 9 5 9-5M3 16l9 5 9-5',
  palette: 'M12 3a9 9 0 1 0 0 18h2a2 2 0 0 0 0-4h-1a2 2 0 0 1 0-4h4a4 4 0 0 0 4-4c0-3-4-6-9-6ZM7 8h.01M11 6h.01M16 7h.01M6 13h.01',
  check: 'm5 12 4 4L19 6',
  chevron: 'm8 10 4 4 4-4',
  info: 'M12 16v-4m0-4h.01M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0Z',
  box: 'm12 3 9 5v9l-9 5-9-5V8l9-5Zm0 10v9M3 8l9 5 9-5',
  panel: 'M3 4h18v16H3V4Zm6 0v16',
  book: 'M4 5c3-1 5-1 8 1 3-2 5-2 8-1v14c-3-1-5-1-8 1-3-2-5-2-8-1V5Zm8 1v14',
  upload: 'M4 16v4h16v-4M12 16V3m-5 5 5-5 5 5',
  chart: 'M4 19V5m0 14h16M8 15l4-5 4 3 4-7',
  target: 'M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0Zm-4 0a5 5 0 1 1-10 0 5 5 0 0 1 10 0Zm-4 0a1 1 0 1 1-2 0 1 1 0 0 1 2 0Z',
  award: 'M18 9a6 6 0 1 1-12 0 6 6 0 0 1 12 0ZM8 14l-2 7 6-3 6 3-2-7',
  users: 'M12 8a3 3 0 1 1-6 0 3 3 0 0 1 6 0ZM3 20v-3a6 6 0 0 1 12 0v3M17 5a3 3 0 0 1 0 6m1 3c3 1 3 3 3 6',
  profile: 'M16 8a4 4 0 1 1-8 0 4 4 0 0 1 8 0ZM4 21v-2a8 8 0 0 1 16 0v2',
  clipboard: 'M9 5V3h6v2M9 5H5v16h14V5h-4m-6 8 2 2 4-4',
  history: 'M3 11a9 9 0 1 1 2 7M3 4v7h7m2-4v5l3 2',
}

export default function Icon({ name, className = '' }) {
  return <svg className={`icon ${className}`} width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d={paths[name] ?? paths.info} /></svg>
}
