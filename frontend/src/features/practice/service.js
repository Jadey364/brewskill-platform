import { createModuleService } from '../shared/moduleService.js'
export const practiceService = createModuleService('Practice submission', ['listAssignments', 'listHistory', 'submitEvidence', 'saveDraft'])
