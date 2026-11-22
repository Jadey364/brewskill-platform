import { createModuleService } from '../shared/moduleService.js'
export const userService = createModuleService('User management', ['list', 'getById', 'create', 'update'])
