import { recommendations } from './fixtures.js'
export const recommendationFeature = {
  id: 'recommendation', title: 'Training Recommendations', owner: 'Trần Nguyễn Minh Cường · UC-06 support',
  pages: [
    { key: 'recommendations', path: 'recommendations', title: 'Recommended Training', kind: 'list', rows: recommendations, detailPath: 'recommendations/:id', columns: [{ key: 'title', label: 'Training' }, { key: 'skill', label: 'Related skill' }, { key: 'reason', label: 'Recommendation reason' }, { key: 'status', label: 'Status', format: 'status' }] },
    { key: 'recommendation-detail', path: 'recommendations/:recordId', title: 'Recommendation details', kind: 'detail', rows: recommendations, fields: [{ key: 'title', label: 'Recommended training' }, { key: 'skill', label: 'Related skill' }, { key: 'reason', label: 'Why this is recommended' }, { key: 'status', label: 'Status', format: 'status' }] },
  ],
}
