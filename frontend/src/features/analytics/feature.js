import { baristaProfiles, competencySamples, progressHistory } from './fixtures.js'
export const analyticsFeature = {
  id: 'analytics', title: 'Competency Analytics', owner: 'Trần Nguyễn Minh Cường · UC-06',
  pages: [
    { key: 'analytics-overview', path: 'analytics', title: 'Competency Overview', kind: 'analytics', rows: competencySamples, history: progressHistory, description: 'Sample score comparison, skill gaps and progress history. Illustrative values are not approved targets or scoring policy.' },
    { key: 'analytics-people', path: 'analytics/baristas', title: 'Barista Progress', kind: 'list', rows: baristaProfiles, detailPath: 'analytics/baristas/:id', columns: [{ key: 'name', label: 'Barista' }, { key: 'program', label: 'Training program' }, { key: 'status', label: 'Progress', format: 'status' }] },
    { key: 'analytics-barista', path: 'analytics/baristas/:recordId', title: 'Individual Competency Profile', kind: 'analytics', rows: competencySamples, history: progressHistory, description: 'Individual sample profile with current values, comparison placeholders and progress history.' },
  ],
}
