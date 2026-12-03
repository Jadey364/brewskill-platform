package edu.hcmute.brewskill.competency.service;

import edu.hcmute.brewskill.competency.dto.*;
import java.util.List;

public interface CompetencyService {
    List<GroupView> listGroups();

    GroupView createGroup(GroupInput input);

    GroupView updateGroup(long id, GroupInput input);

    List<SkillView> listSkills(long groupId);

    List<SkillView> listAllSkills();

    SkillView createSkill(long groupId, SkillInput input);

    SkillView updateSkill(long id, SkillInput input);

    void deleteSkill(long id, long version);
}
