import { createModuleService } from '../shared/moduleService.js'
export const authService = createModuleService('Authentication', ['signIn', 'getSession', 'signOut'])
