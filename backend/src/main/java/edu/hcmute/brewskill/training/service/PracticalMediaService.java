package edu.hcmute.brewskill.training.service;

import edu.hcmute.brewskill.training.dto.LearningResources.*;
import edu.hcmute.brewskill.training.service.LearningResourceService.Media;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;

public interface PracticalMediaService {
    long MAX_BYTES = 10L * 1024 * 1024;

    List<PracticalMedia> list(Long skill, String search);

    PracticalMedia upload(PracticalMediaInput details, String mime, long size, InputStream data);

    PracticalMedia review(UUID id, Command decision);

    Media read(UUID id);
}
