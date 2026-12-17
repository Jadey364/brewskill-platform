package edu.hcmute.brewskill.competency.service.impl;

import static edu.hcmute.brewskill.competency.domain.CompetencyValidation.*;

import edu.hcmute.brewskill.competency.dao.*;
import edu.hcmute.brewskill.competency.dto.*;
import edu.hcmute.brewskill.competency.entity.*;
import edu.hcmute.brewskill.competency.mapper.CompetencyMapper;
import edu.hcmute.brewskill.competency.service.*;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.service.CurrentIdentityFacade;
import java.util.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
@Transactional
public class CompetencyServiceImpl implements CompetencyService, CompetencyAssessmentCatalog {
    private final CompetencyGroupRepository groups;
    private final SkillRepository skills;
    private final CompetencyMapper mapper;
    private final CurrentIdentityFacade identities;
    private final edu.hcmute.brewskill.training.service.CompetencyUsageCatalog trainingUsage;
    private final edu.hcmute.brewskill.practice.service.CompetencyEvidenceUsage evidenceUsage;
    private final edu.hcmute.brewskill.assessment.service.CompetencyAssessmentUsage assessmentUsage;

    public CompetencyServiceImpl(
            CompetencyGroupRepository groups,
            SkillRepository skills,
            CompetencyMapper mapper,
            CurrentIdentityFacade identities,
            edu.hcmute.brewskill.training.service.CompetencyUsageCatalog trainingUsage,
            edu.hcmute.brewskill.practice.service.CompetencyEvidenceUsage evidenceUsage,
            edu.hcmute.brewskill.assessment.service.CompetencyAssessmentUsage assessmentUsage) {
        this.groups = groups;
        this.skills = skills;
        this.mapper = mapper;
        this.identities = identities;
        this.trainingUsage = trainingUsage;
        this.evidenceUsage = evidenceUsage;
        this.assessmentUsage = assessmentUsage;
    }

    private void requireManager() {
        var roles = identities.requireCurrentIdentity().activeRoles();
        if (!roles.contains(Role.TRAINER) && !roles.contains(Role.MANAGER))
            throw new CompetencyFailure(403, "FORBIDDEN", "Access is denied.");
    }

    private void requireSkillCatalogAccess() {
        var roles = identities.requireCurrentIdentity().activeRoles();

        if (!roles.contains(Role.BARISTA)
                && !roles.contains(Role.TRAINER)
                && !roles.contains(Role.MANAGER)) {
            throw new CompetencyFailure(403, "FORBIDDEN", "Access is denied.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroupView> listGroups() {
        requireManager();
        return groups.listWithCounts().stream()
                .filter(
                        g ->
                                g.status()
                                        == edu.hcmute.brewskill.competency.domain.CompetencyStatus
                                                .ACTIVE)
                .toList();
    }

    @Override
    public GroupView createGroup(GroupInput input) {
        requireManager();
        group(input);
        newVersion(input.version());
        uniqueGroup(input.name(), null);
        var group =
                groups.saveAndFlush(
                        new CompetencyGroup(
                                name(input.name(), "Group Name is required."),
                                description(input.description())));
        return mapper.group(group, 0);
    }

    @Override
    public GroupView updateGroup(long id, GroupInput input) {
        requireManager();
        group(input);
        var group = lockedGroup(id);
        version(input.version(), group.getVersion());
        if (!group.getName().equals(input.name().strip())) uniqueGroup(input.name(), id);
        group.update(
                name(input.name(), "Group Name is required."), description(input.description()));
        groups.flush();
        return mapper.group(group, skills.countByGroupId(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkillView> listSkills(long groupId) {
        requireManager();
        positiveId(groupId);
        if (!groups.existsById(groupId)) throw missing("Competency group");
        return skills.listWithCriteria(groupId).stream()
                .filter(Skill::isEffectivelyActive)
                .map(mapper::skill)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkillView> listAllSkills() {
        requireSkillCatalogAccess();

        return skills.listAllWithCriteria().stream()
                .filter(Skill::isEffectivelyActive)
                .map(mapper::skill)
                .toList();
    }

    @Override
    public SkillView createSkill(long groupId, SkillInput input) {
        requireManager();
        var scale = skill(input);
        newVersion(input.version());
        var group = lockedGroup(groupId);
        requireActive(group);
        uniqueSkill(groupId, input.name(), null);
        if (input.criteria().stream().anyMatch(c -> c.id() != null))
            throw invalid("New criteria must not contain IDs.");
        var skill = new Skill(group, name(input.name(), "Skill Name is required."), scale);
        applyCriteria(skill, input.criteria(), input.scoringScale());
        skills.saveAndFlush(skill);
        return mapper.skill(skill);
    }

    @Override
    public SkillView updateSkill(long id, SkillInput input) {
        requireManager();
        var scale = skill(input);
        var skill = lockedSkill(id);
        editable(skill, false);
        version(input.version(), skill.getVersion());
        if (!skill.getName().equals(input.name().strip()))
            uniqueSkill(skill.getGroupId(), input.name(), id);
        applyCriteria(skill, input.criteria(), input.scoringScale());
        skill.update(name(input.name(), "Skill Name is required."), scale);
        flushSkills();
        return mapper.skill(skill);
    }

    private void applyCriteria(Skill skill, List<CriterionInput> inputs, String currentScale) {
        Map<Long, AssessmentCriterion> existing = new HashMap<>();
        skill.getCriteria().forEach(c -> existing.put(c.getId(), c));
        Set<Long> retained = new HashSet<>();
        for (CriterionInput input : inputs) {
            if (input.id() != null && !existing.containsKey(input.id()))
                throw invalid("An assessment criterion does not belong to this skill.");
            if (input.id() != null) retained.add(input.id());
        }
        skill.getCriteria().removeIf(c -> !retained.contains(c.getId()));
        for (int position = 0; position < inputs.size(); position++) {
            var input = inputs.get(position);
            var criterion =
                    input.id() == null ? new AssessmentCriterion(skill) : existing.get(input.id());
            criterion.update(
                    name(input.name(), "Please fill out all required fields."),
                    description(input.description()),
                    position);
            var guide =
                    input.scoringGuide() == null
                            ? criterion.getScoringGuide()
                            : input.scoringGuide();
            criterion.setScoringGuide(
                    edu.hcmute.brewskill.competency.domain.RubricValidation.validate(
                            guide,
                            edu.hcmute.brewskill.competency.domain.ScoringScale.valueOf(
                                    currentScale)));
            if (input.id() == null) skill.getCriteria().add(criterion);
        }
        // Return the requested ordering immediately as well as on subsequent database reads.
        var ordered = new ArrayList<AssessmentCriterion>();
        int newIndex = 0;
        var added = skill.getCriteria().stream().filter(c -> c.getId() == null).toList();
        for (var input : inputs)
            ordered.add(input.id() == null ? added.get(newIndex++) : existing.get(input.id()));
        skill.getCriteria().clear();
        skill.getCriteria().addAll(ordered);
    }

    @Override
    public void deleteSkill(long id, long suppliedVersion) {
        requireManager();
        var skill = lockedSkill(id);
        editable(skill, true);
        var usage = usage(List.of(skill)).get(0);
        if (!usage.deleteBlockers().isEmpty())
            throw conflict("REFERENCED_RECORD", String.join(" ", usage.deleteBlockers()));
        version(suppliedVersion, skill.getVersion());
        skills.delete(skill);
        flushSkills();
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public SkillView protectForAssessment(long skillId) {
        requireManager();
        var skill = lockedSkill(skillId);
        skill.protectForAssessment();
        flushSkills();
        return mapper.skill(skill);
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public CompetencyWorkspace workspace() {
        requireManager();
        var all = skills.listAllWithCriteria();
        return new CompetencyWorkspace(
                groups.listWithCounts(), all.stream().map(mapper::skill).toList(), usage(all));
    }

    private List<SkillUsage> usage(List<Skill> all) {
        var result = new ArrayList<SkillUsage>();
        for (int offset = 0; offset < all.size(); offset += 1000) {
            var batch = all.subList(offset, Math.min(offset + 1000, all.size()));
            var ids = batch.stream().map(Skill::getId).toList();
            var programs = trainingUsage.readUsage(ids);
            var evidence = evidenceUsage.readUsage(ids);
            Map<Long, List<Long>> criteria = new HashMap<>();
            batch.forEach(
                    s ->
                            criteria.put(
                                    s.getId(),
                                    s.getCriteria().stream()
                                            .map(AssessmentCriterion::getId)
                                            .toList()));
            var assessments = assessmentUsage.readUsage(criteria);
            for (var skill : batch) {
                var p =
                        programs.getOrDefault(
                                skill.getId(),
                                new edu.hcmute.brewskill.training.dto.CompetencyUsage(0, 0));
                var e =
                        evidence.getOrDefault(
                                skill.getId(),
                                new edu.hcmute.brewskill.practice.dto.EvidenceUsage(0, 0));
                var blockers = new ArrayList<String>();
                if (p.activePrograms() > 0) blockers.add("Linked to active Training Programs.");
                if (e.pending() > 0) blockers.add("Pending Practice Evidence requires this skill.");
                var deletion = new ArrayList<String>();
                if (p.programs() > 0)
                    deletion.add(
                            "Training Program history references this skill. Consider archiving it instead.");
                if (p.learningResources() > 0)
                    deletion.add(
                            "Learning resource versions reference this skill. Consider archiving it instead.");
                if (e.total() > 0)
                    deletion.add(
                            "Practice Evidence references this skill. Consider archiving it instead.");
                if (skill.isAssessmentProtected()
                        || assessments.getOrDefault(skill.getId(), 0L) > 0)
                    deletion.add(
                            "Assessment history protects this skill. Duplicate its definition for changes.");
                result.add(
                        new SkillUsage(
                                skill.getId(),
                                skill.getCriteria().size(),
                                p.programs(),
                                p.activePrograms(),
                                e.total(),
                                e.pending(),
                                assessments.getOrDefault(skill.getId(), 0L),
                                skill.isAssessmentProtected(),
                                List.copyOf(blockers),
                                List.copyOf(deletion)));
            }
        }
        return List.copyOf(result);
    }

    @Override
    public void deleteGroup(long id, long suppliedVersion) {
        requireManager();
        var group = lockedGroup(id);
        version(suppliedVersion, group.getVersion());
        if (skills.countByGroupId(id) != 0)
            throw conflict(
                    "GROUP_NOT_EMPTY",
                    "Cannot delete a group containing skills, including archived skills. Consider archiving it instead.");
        groups.delete(group);
        try {
            groups.flush();
        } catch (DataIntegrityViolationException failure) {
            throw conflict("REFERENCED_RECORD", "Existing references prevent deleting this group.");
        }
    }

    private edu.hcmute.brewskill.competency.domain.CompetencyStatus status(LifecycleInput input) {
        if (input == null) throw invalid("A lifecycle status and version are required.");
        try {
            return edu.hcmute.brewskill.competency.domain.CompetencyStatus.valueOf(input.status());
        } catch (IllegalArgumentException | NullPointerException failure) {
            throw invalid("Select Active or Archived.");
        }
    }

    @Override
    public GroupView changeGroupStatus(long id, LifecycleInput input) {
        requireManager();
        var status = status(input);
        var group = lockedGroup(id);
        version(input.version(), group.getVersion());
        var members = skills.listWithCriteria(id);
        members.stream().map(Skill::getId).sorted().forEach(this::lockedSkill);
        if (status == edu.hcmute.brewskill.competency.domain.CompetencyStatus.ARCHIVED) {
            var blockers =
                    usage(members).stream()
                            .flatMap(u -> u.archiveBlockers().stream())
                            .distinct()
                            .toList();
            if (!blockers.isEmpty())
                throw conflict("ACTIVE_DEPENDENCY", String.join(" ", blockers));
        }
        if (group.getStatus() != status) group.changeStatus(status);
        groups.flush();
        return mapper.group(group, members.size());
    }

    @Override
    public SkillView changeSkillStatus(long id, LifecycleInput input) {
        requireManager();
        var status = status(input);
        var skill = lockedSkill(id);
        version(input.version(), skill.getVersion());
        if (status == edu.hcmute.brewskill.competency.domain.CompetencyStatus.ACTIVE)
            requireActive(lockedGroup(skill.getGroupId()));
        else {
            var blockers = usage(List.of(skill)).get(0).archiveBlockers();
            if (!blockers.isEmpty())
                throw conflict("ACTIVE_DEPENDENCY", String.join(" ", blockers));
        }
        if (skill.getStatus() != status) skill.changeStatus(status);
        flushSkills();
        return mapper.skill(skill);
    }

    private void requireActive(CompetencyGroup group) {
        if (group.getStatus() != edu.hcmute.brewskill.competency.domain.CompetencyStatus.ACTIVE)
            throw conflict(
                    "ARCHIVED_GROUP",
                    "Restore the parent Competency Group before using this skill.");
    }

    private void uniqueGroup(String value, Long excluded) {
        skills.lockGroupNames();
        if (groups.duplicateName(name(value, "Group Name is required."), excluded) > 0)
            throw conflict("DUPLICATE_NAME", "A competency group with this name already exists.");
    }

    private void uniqueSkill(long groupId, String value, Long excluded) {
        if (skills.duplicateName(groupId, name(value, "Skill Name is required."), excluded) > 0)
            throw conflict(
                    "DUPLICATE_NAME", "A skill with this name already exists in this group.");
    }

    @Override
    public SkillView duplicateSkill(long id, DefinitionAction input) {
        requireManager();
        if (input == null) throw invalid("A new name and source version are required.");
        var source = lockedSkill(id);
        version(input.version(), source.getVersion());
        var group = lockedGroup(source.getGroupId());
        requireActive(group);
        uniqueSkill(group.getId(), input.name(), null);
        var copy = copySkill(source, group, input.name());
        skills.saveAndFlush(copy);
        return mapper.skill(copy);
    }

    @Override
    public GroupView duplicateGroup(long id, DefinitionAction input) {
        requireManager();
        if (input == null) throw invalid("A new name and source version are required.");
        var source = lockedGroup(id);
        version(input.version(), source.getVersion());
        uniqueGroup(input.name(), null);
        var members = skills.listWithCriteria(id);
        members.stream().map(Skill::getId).sorted().forEach(this::lockedSkill);
        var copy =
                groups.saveAndFlush(
                        new CompetencyGroup(
                                name(input.name(), "Group Name is required."),
                                source.getDescription()));
        long count = 0;
        for (var member : members)
            if (member.getStatus()
                    == edu.hcmute.brewskill.competency.domain.CompetencyStatus.ACTIVE) {
                uniqueSkill(copy.getId(), member.getName(), null);
                skills.saveAndFlush(copySkill(member, copy, member.getName()));
                count++;
            }
        return mapper.group(copy, count);
    }

    private Skill copySkill(Skill source, CompetencyGroup group, String newName) {
        var copy =
                new Skill(
                        group, name(newName, "Skill Name is required."), source.getScoringScale());
        int position = 0;
        for (var c : source.getCriteria()) {
            var criterion = new AssessmentCriterion(copy);
            criterion.update(c.getName(), c.getDescription(), position++);
            criterion.setScoringGuide(c.getScoringGuide());
            copy.getCriteria().add(criterion);
        }
        return copy;
    }

    private CompetencyFailure conflict(String code, String message) {
        return new CompetencyFailure(409, code, message);
    }

    private void flushSkills() {
        try {
            skills.flush();
        } catch (DataIntegrityViolationException failure) {
            throw new CompetencyFailure(
                    409,
                    "REFERENCED_RECORD",
                    "This change is blocked by existing references. Reload the latest data and try again.");
        }
    }

    private CompetencyGroup lockedGroup(long id) {
        positiveId(id);
        return groups.lockById(id).orElseThrow(() -> missing("Competency group"));
    }

    private Skill lockedSkill(long id) {
        positiveId(id);
        var parent = skills.parentId(id).orElseThrow(() -> missing("Skill"));
        lockedGroup(parent);
        return skills.lockById(id).orElseThrow(() -> missing("Skill"));
    }

    private void positiveId(long id) {
        if (id <= 0) throw invalid("A positive record ID is required.");
    }

    private CompetencyFailure missing(String entity) {
        return new CompetencyFailure(404, "NOT_FOUND", entity + " was not found.");
    }

    private void editable(Skill skill, boolean deleting) {
        if (skill.isAssessmentProtected())
            throw new CompetencyFailure(
                    409,
                    "SKILL_IN_USE",
                    deleting
                            ? "Cannot delete skill because it is already linked to existing assessments. Consider archiving it instead."
                            : "Cannot modify skill because it is already linked to existing assessments.");
    }
}
