/** Display contracts mirrored from the conceptual POSE class diagram. */
/** @typedef {'BARISTA'|'TRAINER'|'MANAGER'} UserRole */
/** @typedef {'ACTIVE'|'INACTIVE'|'LOCKED'} UserStatus */
/** @typedef {'PENDING'|'ASSESSED'} EvidenceStatus */
/** @typedef {{ id: string, name: string, email: string, role: UserRole, status: UserStatus }} UserSummary */
/** @typedef {{ id: string, name: string, description: string }} CompetencyGroup */
/** @typedef {{ id: string, name: string, scale: string, groupId: string }} Skill */
/** @typedef {{ id: string, description: string, maxScore: number|null, skillId: string }} AssessmentCriteria */
/** @typedef {{ id: string, name: string, description: string, targetDate: string, createdById: string, baristaIds: string[], skillIds: string[] }} TrainingProgram */
/** @typedef {{ id: string, programId: string, skillId: string, title: string }} TrainingTask */
/** @typedef {{ id: string, programId: string, skillId: string, fileName: string, fileType: string, notes: string, submittedAt: string, status: EvidenceStatus }} PracticeEvidence */
/** @typedef {{ id: string, evidenceId: string, trainerId: string, totalScore: number|null, feedback: string, assessedAt: string|null }} Assessment */
/** @typedef {{ id: string, assessmentId: string, criteriaId: string, scoreValue: number|null }} CriterionScore */
/** @typedef {{ id: string, baristaId: string, issuedById: string, issuedAt: string, comments: string }} Certificate */
