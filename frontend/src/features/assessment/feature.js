import { pendingAssessments, rubricCriteria } from './fixtures.js'
const scoringFields = rubricCriteria.map(item => ({ name: item.id, label: item.description, type: 'number', hint: 'Use the scoring scale defined by the competency model.' }))
scoringFields.push({ name: 'feedback', label: 'Trainer feedback', type: 'textarea' })
export const assessmentFeature = {
  id: 'assessment', title: 'Assessment Management', owner: 'Trần Nguyễn Minh Cường · UC-05',
  pages: [
    { key: 'pending-assessments', path: 'assessments/pending', title: 'Pending Assessments', kind: 'list', rows: pendingAssessments, detailPath: 'assessments/submissions/:id', columns: [{ key: 'barista', label: 'Barista' }, { key: 'skill', label: 'Skill' }, { key: 'submittedAt', label: 'Submitted' }, { key: 'status', label: 'Status', format: 'status' }] },
    { key: 'assessment-submission', path: 'assessments/submissions/:recordId', title: 'Submission review', kind: 'detail', rows: pendingAssessments, fields: [{ key: 'barista', label: 'Barista' }, { key: 'skill', label: 'Skill' }, { key: 'submittedAt', label: 'Submitted' }, { key: 'status', label: 'Status', format: 'status' }], sections: [{ title: 'Evidence preview', description: 'Sample media is not included. Secure evidence preview is not connected.' }, { title: 'Assessment criteria', rows: rubricCriteria, columns: [{ key: 'description', label: 'Criterion' }, { key: 'maxScore', label: 'Maximum score' }] }], primaryPath: 'assessments/submissions/:id/score', primaryLabel: 'Prepare assessment' },
    { key: 'assessment-score', path: 'assessments/submissions/:recordId/score', title: 'Assessment criteria and feedback', kind: 'assessment', rows: pendingAssessments, entityLabel: 'Assessment', basePath: 'assessments/submissions', cancelPath: 'assessments/pending', fields: scoringFields },
    { key: 'assessment-history', path: 'assessments/history', title: 'Assessment History', kind: 'list', rows: pendingAssessments.map(item => ({ ...item, status: 'ASSESSED' })), columns: [{ key: 'barista', label: 'Barista' }, { key: 'skill', label: 'Skill' }, { key: 'submittedAt', label: 'Assessment date' }, { key: 'status', label: 'Status', format: 'status' }] },
  ],
}
