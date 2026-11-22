import { createModuleService } from '../shared/moduleService.js'
export const recommendationService = createModuleService('Training recommendations', ['list', 'getById', 'updateStatus'])
