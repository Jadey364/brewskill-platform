const active = row => (row.status ?? 'ACTIVE') === 'ACTIVE'
export const effectiveActive = (skill, group) => active(skill) && active(group)
export function libraryView(groups, skills, { query = '', status = 'ALL', scale = 'ALL', sort = 'NAME_ASC' }) {
  const search = query.trim().toLocaleLowerCase('en')
  const compare = (a, b) => {
    if (sort === 'CREATED' || sort === 'UPDATED') {
      const key = sort === 'CREATED' ? 'createdAt' : 'updatedAt'
      return (Date.parse(b[key]) || 0) - (Date.parse(a[key]) || 0) || a.id - b.id
    }
    return (sort === 'NAME_DESC' ? -1 : 1) * a.name.localeCompare(b.name, 'en', { sensitivity: 'base' }) || a.id - b.id
  }
  return groups.map(group => {
    const groupMatches = group.name.toLocaleLowerCase('en').includes(search)
    const rows = skills.filter(skill => skill.groupId === group.id
      && (status === 'ALL' || effectiveActive(skill, group) === (status === 'ACTIVE'))
      && (scale === 'ALL' || skill.scoringScale === scale)
      && (groupMatches || skill.name.toLocaleLowerCase('en').includes(search))).sort(compare)
    const emptyMatch = groupMatches && scale === 'ALL' && (status === 'ALL' || active(group) === (status === 'ACTIVE'))
    return { ...group, visibleSkills: rows, visible: rows.length > 0 || emptyMatch }
  }).filter(group => group.visible).sort(compare)
}
