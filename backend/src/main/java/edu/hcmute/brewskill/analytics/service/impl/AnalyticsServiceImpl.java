package edu.hcmute.brewskill.analytics.service.impl;

import static edu.hcmute.brewskill.analytics.domain.AnalyticsValidation.positive;
import static edu.hcmute.brewskill.analytics.domain.AnalyticsValidation.queryPattern;
import static edu.hcmute.brewskill.analytics.domain.AnalyticsValidation.range;

import edu.hcmute.brewskill.analytics.dao.AnalyticsQueries;
import edu.hcmute.brewskill.analytics.dao.AnalyticsQueries.AssessmentCount;
import edu.hcmute.brewskill.analytics.dao.AnalyticsQueries.CriterionValue;
import edu.hcmute.brewskill.analytics.dao.AnalyticsQueries.HistoryPoint;
import edu.hcmute.brewskill.analytics.dao.AnalyticsQueries.IdPage;
import edu.hcmute.brewskill.analytics.dao.AnalyticsQueries.LatestAssessment;
import edu.hcmute.brewskill.analytics.dao.AnalyticsQueries.ProgramRef;
import edu.hcmute.brewskill.analytics.dao.AnalyticsQueries.SkillRef;
import edu.hcmute.brewskill.analytics.domain.CompetencyScoring;
import edu.hcmute.brewskill.analytics.dto.AnalyticsPage;
import edu.hcmute.brewskill.analytics.dto.BaristaProgressRow;
import edu.hcmute.brewskill.analytics.dto.CompetencyProfileView;
import edu.hcmute.brewskill.analytics.dto.CompetencyProfileView.GroupScore;
import edu.hcmute.brewskill.analytics.dto.CompetencyProfileView.ProgressPoint;
import edu.hcmute.brewskill.analytics.dto.CompetencyProfileView.SkillGap;
import edu.hcmute.brewskill.analytics.dto.CompetencyProfileView.SkillScore;
import edu.hcmute.brewskill.analytics.dto.StoreOverviewView;
import edu.hcmute.brewskill.analytics.service.AnalyticsFailure;
import edu.hcmute.brewskill.analytics.service.AnalyticsService;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.dto.CurrentIdentity;
import edu.hcmute.brewskill.identity.dto.TrainingIdentityRef;
import edu.hcmute.brewskill.identity.service.CurrentIdentityFacade;
import edu.hcmute.brewskill.identity.service.TrainingIdentityCatalog;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AnalyticsServiceImpl implements AnalyticsService {
    private static final int HISTORY_LIMIT = 24;

    private final AnalyticsQueries queries;
    private final CurrentIdentityFacade identities;
    private final TrainingIdentityCatalog accounts;

    public AnalyticsServiceImpl(
            AnalyticsQueries queries,
            CurrentIdentityFacade identities,
            TrainingIdentityCatalog accounts) {
        this.queries = queries;
        this.identities = identities;
        this.accounts = accounts;
    }

    private CurrentIdentity actor(Role... roles) {
        var actor = identities.requireCurrentIdentity();
        if (actor.activeRoles().size() != 1
                || Collections.disjoint(actor.activeRoles(), Set.of(roles)))
            throw new AnalyticsFailure(403, "FORBIDDEN", "Access is denied.");
        return actor;
    }

    private Long trainerScope(CurrentIdentity actor) {
        return actor.activeRoles().contains(Role.TRAINER) ? actor.userId() : null;
    }

    private AnalyticsFailure notFound() {
        return new AnalyticsFailure(404, "NOT_FOUND", "The competency profile was not found.");
    }

    private AnalyticsFailure programNotFound() {
        return new AnalyticsFailure(
                404, "PROGRAM_NOT_FOUND", "The training program was not found.");
    }

    @Override
    public CompetencyProfileView myProfile(LocalDate from, LocalDate to, Long programId) {
        var actor = actor(Role.BARISTA);
        range(from, to);
        List<Long> skillSet = resolveProgramFilter(actor, programId, actor.userId());
        return profile(actor.userId(), actor.fullName(), from, to, skillSet);
    }

    @Override
    public CompetencyProfileView baristaProfile(
            long baristaId, LocalDate from, LocalDate to, Long programId) {
        var actor = actor(Role.TRAINER, Role.MANAGER);
        positive(baristaId);
        range(from, to);
        requireBaristaInScope(actor, baristaId);
        TrainingIdentityRef ref = accounts.readReferences(List.of(baristaId)).get(baristaId);
        if (ref == null || ref.role() != Role.BARISTA) throw notFound();
        List<Long> skillSet = resolveProgramFilter(actor, programId, baristaId);
        return profile(baristaId, ref.fullName(), from, to, skillSet);
    }

    @Override
    public AnalyticsPage<BaristaProgressRow> baristas(String search, int page, int size) {
        var actor = actor(Role.TRAINER, Role.MANAGER);
        String pattern = queryPattern(search, page, size);
        IdPage slice = queries.baristaPage(trainerScope(actor), pattern, page, size);
        int totalPages = (int) Math.ceil((double) slice.total() / size);
        if (slice.ids().isEmpty())
            return new AnalyticsPage<>(List.of(), page, size, slice.total(), totalPages);

        Map<Long, TrainingIdentityRef> refs = accounts.readReferences(slice.ids());
        Map<Long, Aggregate> aggregates = batchAggregates(slice.ids());
        Map<Long, AssessmentCount> counts = new HashMap<>();
        queries.assessmentCounts(slice.ids()).forEach(c -> counts.put(c.baristaId(), c));

        List<BaristaProgressRow> rows = new ArrayList<>();
        for (Long id : slice.ids()) {
            TrainingIdentityRef ref = refs.get(id);
            if (ref == null) continue;
            Aggregate aggregate = aggregates.get(id);
            AssessmentCount count = counts.get(id);
            long assessments = count == null ? 0 : count.count();
            Instant last = count == null ? null : count.last();
            Double overall = aggregate == null ? null : aggregate.overall();
            long gaps = aggregate == null ? 0 : aggregate.gaps().size();
            String status =
                    aggregate == null ? "NO_DATA" : gaps > 0 ? "NEEDS_PRACTICE" : "ON_TRACK";
            rows.add(
                    new BaristaProgressRow(
                            id,
                            ref.fullName(),
                            ref.email(),
                            overall,
                            aggregate == null ? 0 : aggregate.skills().size(),
                            gaps,
                            assessments,
                            last,
                            status));
        }
        return new AnalyticsPage<>(rows, page, size, slice.total(), totalPages);
    }

    @Override
    public StoreOverviewView overview() {
        var actor = actor(Role.TRAINER, Role.MANAGER);
        List<Long> ids = queries.scopedBaristaIds(trainerScope(actor));
        if (ids.isEmpty())
            return new StoreOverviewView(0, 0, null, 0, CompetencyScoring.TARGET_SCORE);
        // Bounded by the single store dataset; all aggregation uses batched queries.
        Map<Long, Aggregate> aggregates = batchAggregates(ids);
        List<Double> overalls = new ArrayList<>();
        long gaps = 0;
        for (Aggregate aggregate : aggregates.values()) {
            overalls.add(aggregate.overall());
            gaps += aggregate.gaps().size();
        }
        Double average =
                overalls.isEmpty()
                        ? null
                        : CompetencyScoring.round2(CompetencyScoring.mean(overalls));
        return new StoreOverviewView(
                ids.size(), overalls.size(), average, gaps, CompetencyScoring.TARGET_SCORE);
    }

    private void requireBaristaInScope(CurrentIdentity actor, long baristaId) {
        boolean visible =
                actor.activeRoles().contains(Role.TRAINER)
                        ? queries.trainerScopeContains(actor.userId(), baristaId)
                        : queries.isBarista(baristaId);
        if (!visible) throw notFound();
    }

    /**
     * Program filter restricts the profile to the program's active linked skills. V11 evidence
     * stores no program reference (recorded integration gap INT-03), so assessments are selected by
     * skill set, not by an evidence-to-program join.
     */
    private List<Long> resolveProgramFilter(CurrentIdentity actor, Long programId, long baristaId) {
        if (programId == null) return null;
        positive(programId);
        ProgramRef program = queries.program(programId).orElseThrow(this::programNotFound);
        if (!"ACTIVE".equals(program.status())) throw programNotFound();
        if (actor.activeRoles().contains(Role.TRAINER) && program.trainerId() != actor.userId())
            throw programNotFound();
        if (actor.activeRoles().contains(Role.BARISTA)
                && !queries.activeEnrollment(programId, baristaId)) throw programNotFound();
        return queries.programSkillIds(programId);
    }

    private CompetencyProfileView profile(
            long baristaId, String name, LocalDate from, LocalDate to, List<Long> skillSet) {
        Instant fromInstant = from == null ? null : from.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant toInstant =
                to == null ? null : to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        List<LatestAssessment> latest =
                queries.latestAssessments(List.of(baristaId), fromInstant, toInstant, skillSet);
        if (latest.isEmpty())
            return new CompetencyProfileView(
                    baristaId,
                    name,
                    false,
                    null,
                    CompetencyScoring.TARGET_SCORE,
                    0,
                    0,
                    0,
                    null,
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of());

        Aggregate aggregate = aggregate(latest, loadValues(latest), loadSkills(latest));
        List<HistoryPoint> points =
                queries.history(List.of(baristaId), fromInstant, toInstant, skillSet);
        List<ProgressPoint> history = history(points);
        Instant last =
                points.stream()
                        .map(HistoryPoint::assessedAt)
                        .max(Comparator.naturalOrder())
                        .orElse(null);
        return new CompetencyProfileView(
                baristaId,
                name,
                true,
                aggregate.overall(),
                CompetencyScoring.TARGET_SCORE,
                aggregate.skills().size(),
                aggregate.gaps().size(),
                points.size(),
                last,
                aggregate.groups(),
                aggregate.skills(),
                aggregate.gaps(),
                history);
    }

    private Map<Long, Aggregate> batchAggregates(List<Long> baristaIds) {
        List<LatestAssessment> latest = queries.latestAssessments(baristaIds, null, null, null);
        if (latest.isEmpty()) return Map.of();
        Map<Long, List<Double>> values = loadValues(latest);
        Map<Long, SkillRef> skills = loadSkills(latest);
        Map<Long, List<LatestAssessment>> byBarista = new LinkedHashMap<>();
        latest.forEach(
                row -> byBarista.computeIfAbsent(row.baristaId(), k -> new ArrayList<>()).add(row));
        Map<Long, Aggregate> result = new LinkedHashMap<>();
        byBarista.forEach((id, rows) -> result.put(id, aggregate(rows, values, skills)));
        return result;
    }

    private Map<Long, List<Double>> loadValues(List<LatestAssessment> latest) {
        List<Long> assessmentIds = latest.stream().map(LatestAssessment::assessmentId).toList();
        Map<Long, List<Double>> values = new HashMap<>();
        for (CriterionValue value : queries.criterionValues(assessmentIds))
            values.computeIfAbsent(value.assessmentId(), k -> new ArrayList<>()).add(value.value());
        return values;
    }

    private Map<Long, SkillRef> loadSkills(List<LatestAssessment> latest) {
        List<Long> skillIds = latest.stream().map(LatestAssessment::skillId).distinct().toList();
        Map<Long, SkillRef> skills = new HashMap<>();
        queries.skillRefs(skillIds).forEach(ref -> skills.put(ref.skillId(), ref));
        return skills;
    }

    private record Aggregate(
            double overall,
            List<GroupScore> groups,
            List<SkillScore> skills,
            List<SkillGap> gaps) {}

    /** Locked policy: equal weights at every level; unassessed skills never contribute zero. */
    private Aggregate aggregate(
            List<LatestAssessment> latest,
            Map<Long, List<Double>> values,
            Map<Long, SkillRef> skills) {
        List<SkillScore> skillScores = new ArrayList<>();
        for (LatestAssessment row : latest) {
            SkillRef skill = skills.get(row.skillId());
            List<Double> raw = values.get(row.assessmentId());
            if (skill == null || raw == null || raw.isEmpty()) continue;
            double normalized =
                    CompetencyScoring.round2(
                            CompetencyScoring.mean(
                                    raw.stream()
                                            .map(v -> CompetencyScoring.normalize(v, skill.scale()))
                                            .toList()));
            skillScores.add(
                    new SkillScore(
                            skill.skillId(),
                            skill.groupId(),
                            skill.groupName(),
                            skill.skillName(),
                            normalized,
                            CompetencyScoring.TARGET_SCORE,
                            CompetencyScoring.isGap(normalized),
                            row.assessedAt()));
        }
        skillScores.sort(
                Comparator.comparing(SkillScore::groupName).thenComparing(SkillScore::skillName));

        Map<Long, List<SkillScore>> byGroup = new TreeMap<>();
        skillScores.forEach(
                s -> byGroup.computeIfAbsent(s.groupId(), k -> new ArrayList<>()).add(s));
        List<GroupScore> groups = new ArrayList<>();
        byGroup.forEach(
                (groupId, members) ->
                        groups.add(
                                new GroupScore(
                                        groupId,
                                        members.get(0).groupName(),
                                        CompetencyScoring.round2(
                                                CompetencyScoring.mean(
                                                        members.stream()
                                                                .map(SkillScore::score)
                                                                .toList())),
                                        members.size())));
        groups.sort(Comparator.comparing(GroupScore::groupName));

        double overall =
                CompetencyScoring.round2(
                        CompetencyScoring.mean(groups.stream().map(GroupScore::score).toList()));

        List<SkillGap> gaps = new ArrayList<>();
        skillScores.stream()
                .filter(SkillScore::gap)
                .forEach(
                        s ->
                                gaps.add(
                                        new SkillGap(
                                                s.skillId(),
                                                s.groupId(),
                                                s.groupName(),
                                                s.skillName(),
                                                s.score(),
                                                s.target(),
                                                CompetencyScoring.round2(s.target() - s.score()))));
        gaps.sort(
                Comparator.comparing(SkillGap::gap).reversed().thenComparing(SkillGap::skillName));
        return new Aggregate(overall, groups, skillScores, gaps);
    }

    private List<ProgressPoint> history(List<HistoryPoint> points) {
        Map<YearMonth, List<Double>> byMonth = new TreeMap<>();
        Map<YearMonth, Long> counts = new TreeMap<>();
        for (HistoryPoint point : points) {
            YearMonth month = YearMonth.from(point.assessedAt().atZone(ZoneOffset.UTC));
            byMonth.computeIfAbsent(month, k -> new ArrayList<>())
                    .add(CompetencyScoring.normalize(point.avgScore(), point.scale()));
            counts.merge(month, 1L, Long::sum);
        }
        List<ProgressPoint> result = new ArrayList<>();
        byMonth.forEach(
                (month, values) ->
                        result.add(
                                new ProgressPoint(
                                        month.toString(),
                                        CompetencyScoring.round2(CompetencyScoring.mean(values)),
                                        counts.get(month))));
        int from = Math.max(0, result.size() - HISTORY_LIMIT);
        return List.copyOf(result.subList(from, result.size()));
    }
}
