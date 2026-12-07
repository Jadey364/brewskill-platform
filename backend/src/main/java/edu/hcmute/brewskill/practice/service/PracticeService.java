package edu.hcmute.brewskill.practice.service;

import edu.hcmute.brewskill.practice.dto.*;
import java.util.List;

public interface PracticeService {
    PracticeEvidenceView submitEvidence(
            long programId, long skillId, String notes, MediaUpload file);

    PracticeEvidenceView saveDraft(long programId, long skillId, String notes, MediaUpload file);

    List<PracticeEvidenceView> listDrafts();

    PracticeEvidenceView updateDraft(long id, String notes, MediaUpload file);

    PracticeEvidenceView submitDraft(long id, long programId);

    void deleteDraft(long id);

    List<PracticeEvidenceView> listHistory();

    EvidenceMedia media(long id);

    List<PendingEvidenceView> listPendingEvidence();

    PendingEvidenceView getPendingEvidenceWithCriteria(Long id);

    PendingEvidenceView requireAssessmentEvidence(Long id);

    void markAsAssessed(Long id);
}
