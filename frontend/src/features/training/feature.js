export const trainingFeature = {
  id: 'training', title: 'Training Management', owner: 'Vo Nguyen Ngoc Bich · UC-03',
  pages: [
    { key: 'training-programs', path: 'training/programs', title: 'Training Programs', kind: 'list' },
    { key: 'training-program-new', path: 'training/programs/new', title: 'Create Training Program', kind: 'form' },
    { key: 'training-program-detail', path: 'training/programs/:recordId', title: 'Training Program Details', kind: 'detail' },
    { key: 'training-program-edit', path: 'training/programs/:recordId/edit', title: 'Edit Training Program', kind: 'form' },
    { key: 'learning-library', path: 'training/learning-resources', title: 'Learning Resource Library', kind: 'list' },
    { key: 'learning-resource', path: 'training/learning-resources/:recordId', title: 'Resource Details', kind: 'detail' },
    { key: 'training-assigned-programs', path: 'training/assigned-programs', title: 'My Training Programs', kind: 'list' },
    { key: 'training-assigned-detail', path: 'training/assigned-programs/:recordId', title: 'My Program Details', kind: 'detail' },
    { key: 'barista-learning', path: 'training/assigned-programs/:recordId/learning/:usageId', title: 'Online Learning', kind: 'detail' },
    { key: 'training-tasks', path: 'training/tasks', title: 'Training Tasks', kind: 'deferred' },
    { key: 'training-task-detail', path: 'training/tasks/:recordId', title: 'Training Task', kind: 'deferred' },
    { key: 'training-assignments', path: 'training/assignments', title: 'Barista Assignments', kind: 'redirect' },
  ],
}
