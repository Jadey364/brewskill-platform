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

    public CompetencyServiceImpl(
            CompetencyGroupRepository groups,
            SkillRepository skills,
            CompetencyMapper mapper,
            CurrentIdentityFacade identities) {
        this.groups = groups;
        this.skills = skills;
        this.mapper = mapper;
        this.identities = identities;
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
        return groups.listWithCounts();
    }

    @Override
    public GroupView createGroup(GroupInput input) {
        requireManager();
        group(input);
        newVersion(input.version());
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
        return skills.listWithCriteria(groupId).stream().map(mapper::skill).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkillView> listAllSkills() {
        requireSkillCatalogAccess();

        return skills.listAllWithCriteria().stream().map(mapper::skill).toList();
    }

    @Override
    public SkillView createSkill(long groupId, SkillInput input) {
        requireManager();
        var scale = skill(input);
        newVersion(input.version());
        var group = lockedGroup(groupId);
        if (input.criteria().stream().anyMatch(c -> c.id() != null))
            throw invalid("New criteria must not contain IDs.");
        var skill = new Skill(group, name(input.name(), "Skill Name is required."), scale);
        applyCriteria(skill, input.criteria());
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
        applyCriteria(skill, input.criteria());
        skill.update(name(input.name(), "Skill Name is required."), scale);
        flushSkills();
        return mapper.skill(skill);
    }

    private void applyCriteria(Skill skill, List<CriterionInput> inputs) {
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
