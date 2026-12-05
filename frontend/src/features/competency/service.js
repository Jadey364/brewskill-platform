export function createCompetencyService(request) {
  const json = (method, body) => ({ method, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })
  return {
    workspace: () => request('/competency/workspace', { cache: 'no-store' }),
    duplicate: (kind, id, input) => request(`/competency/${kind === 'Group' ? 'groups' : 'skills'}/${id}/duplicate`, json('POST', input)),
    changeStatus: (kind, record, status) => request(`/competency/${kind === 'Group' ? 'groups' : 'skills'}/${record.id}/status`, json('PUT', { status, version: record.version })),
    deleteGroup: group => request(`/competency/groups/${group.id}?version=${group.version}`, { method: 'DELETE' }),
    listGroups: () => request('/competency/groups', { cache: 'no-store' }),
    listSkills: groupId => request(`/competency/groups/${groupId}/skills`, { cache: 'no-store' }),
    saveGroup: (group, input) => request(`/competency/groups${group ? `/${group.id}` : ''}`, json(group ? 'PUT' : 'POST', input)),
    saveSkill: (groupId, skill, input) => request(skill ? `/competency/skills/${skill.id}` : `/competency/groups/${groupId}/skills`, json(skill ? 'PUT' : 'POST', input)),
    deleteSkill: skill => request(`/competency/skills/${skill.id}?version=${skill.version}`, { method: 'DELETE' }),
  }
}
