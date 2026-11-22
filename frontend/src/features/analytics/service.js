import { createModuleService } from '../shared/moduleService.js'
export const analyticsService = createModuleService('Competency analytics', ['getOverview', 'getBaristaProfile', 'getProgressHistory'])
