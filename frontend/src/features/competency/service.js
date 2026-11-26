export function createCompetencyService(request) {
  const json = (method, body) => ({ method, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })
  return {
    listGroups: () => request('/competency/groups', { cache: 'no-store' }),
    listSkills: groupId => request(`/competency/groups/${groupId}/skills`, { cache: 'no-store' }),
    saveGroup: (group, input) => request(`/competency/groups${group ? `/${group.id}` : ''}`, json(group ? 'PUT' : 'POST', input)),
    saveSkill: (groupId, skill, input) => request(skill ? `/competency/skills/${skill.id}` : `/competency/groups/${groupId}/skills`, json(skill ? 'PUT' : 'POST', input)),
    deleteSkill: skill => request(`/competency/skills/${skill.id}?version=${skill.version}`, { method: 'DELETE' }),
  }
}
