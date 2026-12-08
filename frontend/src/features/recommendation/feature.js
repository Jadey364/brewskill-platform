export const recommendationFeature = {
  id: 'recommendation', title: 'Training Recommendations', owner: 'Trần Nguyễn Minh Cường · UC-06 support',
  pages: [
    { key: 'recommendations', path: 'recommendations', title: 'Recommended Training', kind: 'list' },
    { key: 'recommendation-detail', path: 'recommendations/:recordId', title: 'Recommendation details', kind: 'detail' },
  ],
}
