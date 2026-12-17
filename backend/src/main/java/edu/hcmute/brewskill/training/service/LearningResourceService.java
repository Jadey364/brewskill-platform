package edu.hcmute.brewskill.training.service;

import static edu.hcmute.brewskill.training.dto.LearningResources.*;

import java.util.List;
import org.springframework.core.io.Resource;

public interface LearningResourceService {
    int MAX_SOURCE_BYTES = 2 * 1024 * 1024;

    record Upload(String name, byte[] bytes) {}

    record Media(Resource resource, String filename, String type) {}

    List<LibraryItem> library(
            String search, String category, String status, Long skill, boolean reusable, int page);

    ResourceView resource(long id, Integer version);

    ResourceView create(Edit edit, Upload source);

    ResourceView edit(long id, Edit edit, Upload source);

    ResourceView generate(long id, Integer version, boolean retry);

    ResourceView generatePractical(long id, Integer version);

    ResourceView cancelGeneration(long id, Integer version);

    ResourceView review(long id, Command command);

    Media staffMedia(long id, int version, String kind);

    List<Usage> usages(long programId);

    Usage attach(long programId, Attach input);

    Usage usageDecision(long programId, long usageId, Command command);

    List<LearnerUsage> learnerUsages(long programId);

    LearnerResource learn(long programId, long usageId);

    Media learnerMedia(long programId, long usageId, String kind);

    Progress progress(long programId, long usageId, Activity input);

    Attempt startAttempt(long programId, long usageId);

    Attempt attempt(long programId, long usageId, long attemptId);

    AttemptResult submit(long programId, long usageId, long attemptId, Answers input);

    AttemptResult result(long programId, long usageId, long attemptId);

    QuizHistory history(long programId, long usageId, int page);
}
