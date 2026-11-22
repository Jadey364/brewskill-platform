import { createModuleService } from '../shared/moduleService.js'
export const trainingService = createModuleService('Training management', ['listPrograms', 'getProgram', 'listTasks', 'saveProgram', 'assignBaristas'])
