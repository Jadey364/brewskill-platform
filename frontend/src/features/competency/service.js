import { createModuleService } from '../shared/moduleService.js'
export const competencyService = createModuleService('Competency management', ['listGroups', 'getGroup', 'listSkills', 'saveGroup', 'saveSkill'])
