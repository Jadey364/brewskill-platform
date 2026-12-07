package edu.hcmute.brewskill.analytics.service;

import edu.hcmute.brewskill.analytics.dto.AnalyticsPage;
import edu.hcmute.brewskill.analytics.dto.BaristaProgressRow;
import edu.hcmute.brewskill.analytics.dto.CompetencyProfileView;
import edu.hcmute.brewskill.analytics.dto.StoreOverviewView;
import java.time.LocalDate;

/**
 * Public UC-06 facade. Every operation derives the actor from the authenticated identity and
 * enforces scope: BARISTA reads only self; TRAINER only baristas in their active programs; MANAGER
 * the single store dataset. Also consumed by the recommendation module.
 */
public interface AnalyticsService {
    CompetencyProfileView myProfile(LocalDate from, LocalDate to, Long programId);

    AnalyticsPage<BaristaProgressRow> baristas(String search, int page, int size);

    CompetencyProfileView baristaProfile(
            long baristaId, LocalDate from, LocalDate to, Long programId);

    StoreOverviewView overview();
}
