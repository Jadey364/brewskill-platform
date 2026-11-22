/** Sample program/task links reflect the conceptual POSE classes. */
export const programs = [
  { id: 'program-espresso', name: 'Espresso Foundations', description: 'Practice core espresso preparation skills.', targetDate: '2026-12-20', skills: ['Dosing', 'Grinding', 'Extraction'], baristas: ['Linh Nguyen'], status: 'IN_PROGRESS' },
  { id: 'program-milk', name: 'Milk Texturing Practice', description: 'Build a repeatable milk texturing workflow.', targetDate: '2027-01-15', skills: ['Microfoam'], baristas: ['Linh Nguyen', 'An Pham'], status: 'DRAFT' },
]
export const tasks = [
  { id: 'task-dose', programId: 'program-espresso', name: 'Prepare a consistent dose', skill: 'Dosing', status: 'IN_PROGRESS' },
  { id: 'task-grind', programId: 'program-espresso', name: 'Adjust the grinder', skill: 'Grinding', status: 'PENDING' },
  { id: 'task-extract', programId: 'program-espresso', name: 'Observe espresso extraction', skill: 'Extraction', status: 'PENDING' },
]
