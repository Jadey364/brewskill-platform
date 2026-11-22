import { programs, tasks } from './fixtures.js'
const programFields = [
  { name: 'name', label: 'Program name', required: true },
  { name: 'description', label: 'Description', type: 'textarea' },
  { name: 'targetDate', label: 'Target completion date', type: 'date' },
  { name: 'skills', label: 'Linked competencies', type: 'textarea', hint: 'Enter skill names to prepare the association UI.' },
  { name: 'baristas', label: 'Barista assignments', type: 'textarea', hint: 'Enter names to prepare the assignment UI.' },
]
export const trainingFeature = {
  id: 'training', title: 'Training Management', owner: 'Võ Nguyễn Ngọc Bích · UC-03',
  pages: [
    { key: 'training-programs', path: 'training/programs', title: 'Training Programs', kind: 'list', rows: programs, entityLabel: 'Training program', createPath: 'training/programs/new', detailPath: 'training/programs/:id', columns: [{ key: 'name', label: 'Program' }, { key: 'targetDate', label: 'Target date' }, { key: 'skills', label: 'Competencies' }, { key: 'baristas', label: 'Assigned Baristas' }, { key: 'status', label: 'Status', format: 'status' }] },
    { key: 'training-program-new', path: 'training/programs/new', title: 'Create training program', kind: 'form', entityLabel: 'Training program', basePath: 'training/programs', fields: programFields },
    { key: 'training-program-detail', path: 'training/programs/:recordId', title: 'Training program details', kind: 'detail', rows: programs, fields: [{ key: 'name', label: 'Program name' }, { key: 'description', label: 'Description' }, { key: 'targetDate', label: 'Target completion date' }, { key: 'status', label: 'Status', format: 'status' }, { key: 'skills', label: 'Competencies' }, { key: 'baristas', label: 'Assigned Baristas' }], editPath: 'training/programs/:id/edit', sections: [{ title: 'Training tasks', rows: tasks, columns: [{ key: 'name', label: 'Task' }, { key: 'skill', label: 'Skill' }, { key: 'status', label: 'Progress', format: 'status' }], linkPath: 'training/tasks/:id' }] },
    { key: 'training-program-edit', path: 'training/programs/:recordId/edit', title: 'Edit training program', kind: 'form', entityLabel: 'Training program', basePath: 'training/programs', rows: programs, fields: programFields },
    { key: 'training-tasks', path: 'training/tasks', title: 'Training Tasks', kind: 'list', rows: tasks, entityLabel: 'Training task', detailPath: 'training/tasks/:id', columns: [{ key: 'name', label: 'Task' }, { key: 'skill', label: 'Skill' }, { key: 'programId', label: 'Program' }, { key: 'status', label: 'Status', format: 'status' }] },
    { key: 'training-task-detail', path: 'training/tasks/:recordId', title: 'Training task details', kind: 'detail', rows: tasks, fields: [{ key: 'name', label: 'Task name' }, { key: 'skill', label: 'Competency skill' }, { key: 'programId', label: 'Training program' }, { key: 'status', label: 'Progress', format: 'status' }] },
    { key: 'training-assignments', path: 'training/assignments', title: 'Barista assignments', kind: 'form', entityLabel: 'Assignment', basePath: 'training/assignments', fields: [{ name: 'program', label: 'Training program', type: 'select', options: programs.map(item => ({ value: item.id, label: item.name })) }, { name: 'baristas', label: 'Baristas', type: 'textarea' }] },
  ],
}
