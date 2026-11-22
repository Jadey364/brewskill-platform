/** Illustration data only. It is not persisted and defines no thresholds. */
export const dashboardSamples = {
  BARISTA: {
    metrics: [
      { label: 'Competency overview', value: '78%', detail: 'Illustrative score' },
      { label: 'Training progress', value: '4 of 6', detail: 'Sample program tasks' },
      { label: 'Completed skills', value: '5', detail: 'Sample profile' },
      { label: 'Pending tasks', value: '2', detail: 'Sample assignments' },
    ],
    items: [
      { label: 'Milk texturing', detail: 'Skill gap example', status: 'Needs practice', tone: 'warning' },
      { label: 'Espresso extraction', detail: 'Recent assessment example', status: 'Reviewed', tone: 'success' },
      { label: 'Latte art basics', detail: 'Recommended training example', status: 'Suggested', tone: 'info' },
    ],
  },
  TRAINER: {
    metrics: [
      { label: 'Baristas', value: '18', detail: 'Sample count' },
      { label: 'Training completion', value: '72%', detail: 'Illustrative progress' },
      { label: 'Average assessment', value: '81%', detail: 'Illustrative score' },
      { label: 'Pending assessments', value: '6', detail: 'Sample queue' },
    ],
    items: [
      { label: 'Espresso preparation', detail: 'Competency distribution example', status: 'In progress', tone: 'info' },
      { label: 'Milk texturing', detail: 'Sample assessment queue', status: '6 pending', tone: 'warning' },
      { label: 'Barista progress', detail: 'Sample team overview', status: '18 profiles', tone: 'neutral' },
    ],
  },
  MANAGER: {
    metrics: [
      { label: 'Users', value: '32', detail: 'Sample count' },
      { label: 'Active programs', value: '7', detail: 'Sample count' },
      { label: 'Competency groups', value: '5', detail: 'Sample count' },
      { label: 'Certificates', value: '12', detail: 'Sample count' },
    ],
    items: [
      { label: 'User overview', detail: 'Illustrative role distribution', status: 'Sample data', tone: 'info' },
      { label: 'Training overview', detail: 'Program activity placeholder', status: 'Sample data', tone: 'neutral' },
      { label: 'Certification overview', detail: 'Eligibility rules not configured', status: 'Review needed', tone: 'warning' },
    ],
  },
}
