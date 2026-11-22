/** Evidence rows mirror the conceptual EvidenceStatus values only. */
export const assignments = [
  { id: 'assignment-1', programId: 'program-espresso', program: 'Espresso Foundations', taskId: 'task-dose', task: 'Prepare a consistent dose', skill: 'Dosing', status: 'IN_PROGRESS' },
  { id: 'assignment-2', programId: 'program-milk', program: 'Milk Texturing Practice', taskId: 'task-microfoam', task: 'Prepare microfoam', skill: 'Microfoam', status: 'PENDING' },
]
export const evidenceHistory = [
  { id: 'evidence-1', task: 'Espresso extraction', program: 'Espresso Foundations', fileName: 'sample-video.mp4', fileType: 'Video', submittedAt: '2026-11-16', status: 'PENDING' },
  { id: 'evidence-2', task: 'Dose preparation', program: 'Espresso Foundations', fileName: 'sample-photo.jpg', fileType: 'Image', submittedAt: '2026-11-12', status: 'ASSESSED' },
]
