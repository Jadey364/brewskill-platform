package edu.hcmute.brewskill.competency.service;

import edu.hcmute.brewskill.competency.dto.*;
import java.util.List;

public interface CompetencyService {
    CompetencyWorkspace workspace();

    void deleteGroup(long id, long version);

    GroupView changeGroupStatus(long id, LifecycleInput input);

    SkillView changeSkillStatus(long id, LifecycleInput input);

    SkillView duplicateSkill(long id, DefinitionAction input);

    GroupView duplicateGroup(long id, DefinitionAction input);

    List<GroupView> listGroups();

    GroupView createGroup(GroupInput input);

    GroupView updateGroup(long id, GroupInput input);

    List<SkillView> listSkills(long groupId);

    List<SkillView> listAllSkills();

    SkillView createSkill(long groupId, SkillInput input);

    SkillView updateSkill(long id, SkillInput input);

    void deleteSkill(long id, long version);
}
