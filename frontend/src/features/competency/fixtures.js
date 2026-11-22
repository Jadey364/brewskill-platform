/** UI hierarchy follows CompetencyGroup -> Skill -> AssessmentCriteria. */
export const competencyGroups = [
  { id: 'group-espresso', name: 'Espresso Preparation', description: 'Dosing, grinding, extraction and yield control.', skillCount: 3 },
  { id: 'group-milk', name: 'Milk Texturing', description: 'Milk handling and texture skills for espresso drinks.', skillCount: 2 },
]
export const skills = [
  { id: 'skill-dosing', name: 'Dosing', groupId: 'group-espresso', scale: 'Defined by model owner', criteria: ['Consistent dose preparation', 'Clean portafilter workflow'] },
  { id: 'skill-grinding', name: 'Grinding', groupId: 'group-espresso', scale: 'Defined by model owner', criteria: ['Grind adjustment', 'Grounds consistency'] },
  { id: 'skill-extraction', name: 'Extraction', groupId: 'group-espresso', scale: 'Defined by model owner', criteria: ['Extraction setup', 'Yield observation'] },
  { id: 'skill-microfoam', name: 'Microfoam', groupId: 'group-milk', scale: 'Defined by model owner', criteria: ['Milk texture', 'Pour readiness'] },
]
