import { createModuleService } from '../shared/moduleService.js'
export const assessmentService = createModuleService('Assessment management', ['listPending', 'getSubmission', 'saveDraft', 'submitAssessment', 'listHistory'])
