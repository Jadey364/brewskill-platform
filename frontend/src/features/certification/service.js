import { createModuleService } from '../shared/moduleService.js'
export const certificationService = createModuleService('Certification management', ['list', 'getById', 'listEligible', 'prepareIssuance'])
