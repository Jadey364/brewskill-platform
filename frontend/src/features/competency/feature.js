import { competencyGroups, skills } from './fixtures.js'
const groupFields = [{ name: 'name', label: 'Group name', required: true }, { name: 'description', label: 'Description', type: 'textarea' }]
const skillFields = [{ name: 'name', label: 'Skill name', required: true }, { name: 'groupId', label: 'Competency group', type: 'select', options: competencyGroups.map(group => ({ value: group.id, label: group.name })) }, { name: 'scale', label: 'Scoring scale', hint: 'Configure the scale with the competency owner.' }, { name: 'criteria', label: 'Assessment criteria', type: 'textarea', hint: 'One criterion per line.' }]

export const competencyFeature = {
  id: 'competency', title: 'Competency Management', owner: 'Võ Nguyễn Ngọc Bích · UC-02',
  pages: [
    { key: 'competency-groups', path: 'competencies/groups', title: 'Competency Groups', kind: 'list', rows: competencyGroups, entityLabel: 'Competency group', createPath: 'competencies/groups/new', detailPath: 'competencies/groups/:id', columns: [{ key: 'name', label: 'Group' }, { key: 'description', label: 'Description' }, { key: 'skillCount', label: 'Skills' }] },
    { key: 'competency-group-new', path: 'competencies/groups/new', title: 'Create competency group', kind: 'form', entityLabel: 'Competency group', basePath: 'competencies/groups', fields: groupFields },
    { key: 'competency-group-detail', path: 'competencies/groups/:recordId', title: 'Competency group details', kind: 'detail', rows: competencyGroups, fields: [{ key: 'name', label: 'Group name' }, { key: 'description', label: 'Description' }], editPath: 'competencies/groups/:id/edit', sections: [{ title: 'Skills in this group', rows: skills, columns: [{ key: 'name', label: 'Skill' }, { key: 'scale', label: 'Scoring scale' }, { key: 'criteria', label: 'Assessment criteria' }], linkPath: 'competencies/skills/:id' }] },
    { key: 'competency-group-edit', path: 'competencies/groups/:recordId/edit', title: 'Edit competency group', kind: 'form', entityLabel: 'Competency group', basePath: 'competencies/groups', rows: competencyGroups, fields: groupFields },
    { key: 'competency-skills', path: 'competencies/skills', title: 'Skills', kind: 'list', rows: skills, entityLabel: 'Skill', createPath: 'competencies/skills/new', detailPath: 'competencies/skills/:id', columns: [{ key: 'name', label: 'Skill' }, { key: 'groupId', label: 'Group' }, { key: 'scale', label: 'Scoring scale' }, { key: 'criteria', label: 'Criteria' }] },
    { key: 'competency-skill-new', path: 'competencies/skills/new', title: 'Create skill', kind: 'form', entityLabel: 'Skill', basePath: 'competencies/skills', fields: skillFields },
    { key: 'competency-skill-detail', path: 'competencies/skills/:recordId', title: 'Skill details', kind: 'detail', rows: skills, fields: [{ key: 'name', label: 'Skill name' }, { key: 'groupId', label: 'Competency group' }, { key: 'scale', label: 'Scoring scale' }, { key: 'criteria', label: 'Assessment criteria' }] },
  ],
}
