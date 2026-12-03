package edu.hcmute.brewskill.practice.service;

import edu.hcmute.brewskill.practice.dto.*;
import java.util.List;

public interface PracticeService {
    PracticeEvidenceView submitEvidence(PracticeEvidenceInput input);

    List<PendingEvidenceView> listPendingEvidence();

    PendingEvidenceView getPendingEvidenceWithCriteria(Long id);

    void markAsAssessed(Long id);
}
