package edu.hcmute.brewskill.recommendation.service.impl;

import edu.hcmute.brewskill.analytics.dto.CompetencyProfileView;
import edu.hcmute.brewskill.analytics.dto.CompetencyProfileView.SkillGap;
import edu.hcmute.brewskill.analytics.service.AnalyticsService;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.service.CurrentIdentityFacade;
import edu.hcmute.brewskill.recommendation.dto.RecommendationListView;
import edu.hcmute.brewskill.recommendation.dto.TrainingRecommendation;
import edu.hcmute.brewskill.recommendation.service.RecommendationFailure;
import edu.hcmute.brewskill.recommendation.service.RecommendationService;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RecommendationServiceImpl implements RecommendationService {
    private final AnalyticsService analytics;
    private final CurrentIdentityFacade identities;

    public RecommendationServiceImpl(AnalyticsService analytics, CurrentIdentityFacade identities) {
        this.analytics = analytics;
        this.identities = identities;
    }

    private void require(Role... roles) {
        var actor = identities.requireCurrentIdentity();
        if (actor.activeRoles().size() != 1
                || Collections.disjoint(actor.activeRoles(), Set.of(roles)))
            throw new RecommendationFailure(403, "FORBIDDEN", "Access is denied.");
    }

    @Override
    public RecommendationListView myRecommendations() {
        require(Role.BARISTA);
        return map(analytics.myProfile(null, null, null));
    }

    @Override
    public RecommendationListView forBarista(long baristaId) {
        require(Role.TRAINER, Role.MANAGER);
        return map(analytics.baristaProfile(baristaId, null, null, null));
    }

    private RecommendationListView map(CompetencyProfileView profile) {
        List<TrainingRecommendation> items =
                profile.gaps().stream().map(this::recommendation).toList();
        return new RecommendationListView(
                profile.baristaId(),
                profile.baristaName(),
                profile.hasData(),
                profile.targetScore(),
                items);
    }

    private TrainingRecommendation recommendation(SkillGap gap) {
        String priority = gap.gap() >= 20 ? "HIGH" : gap.gap() >= 10 ? "MEDIUM" : "LOW";
        String reason =
                String.format(
                        Locale.ROOT,
                        "%s scored %.1f, which is %.1f below the required %.1f.",
                        gap.skillName(),
                        gap.score(),
                        gap.gap(),
                        gap.target());
        String action =
                String.format(
                        Locale.ROOT,
                        "Review the assessment criteria for %s in %s, practice the weakest"
                                + " criteria, and submit new practice evidence for trainer assessment.",
                        gap.skillName(),
                        gap.groupName());
        return new TrainingRecommendation(
                gap.skillId(),
                gap.groupId(),
                gap.skillName(),
                gap.groupName(),
                gap.score(),
                gap.target(),
                gap.gap(),
                priority,
                reason,
                action);
    }
}
