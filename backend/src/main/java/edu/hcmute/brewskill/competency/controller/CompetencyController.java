package edu.hcmute.brewskill.competency.controller;

import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.competency.dto.*;
import edu.hcmute.brewskill.competency.service.CompetencyService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/competency")
public class CompetencyController {
    private final CompetencyService competency;

    public CompetencyController(CompetencyService competency) {
        this.competency = competency;
    }

    @GetMapping("/groups")
    public ApiResponse<List<GroupView>> groups() {
        return ApiResponse.success(competency.listGroups());
    }

    @PostMapping("/groups")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<GroupView> createGroup(@RequestBody GroupInput input) {
        return ApiResponse.success(competency.createGroup(input));
    }

    @PutMapping("/groups/{id}")
    public ApiResponse<GroupView> updateGroup(
            @PathVariable long id, @RequestBody GroupInput input) {
        return ApiResponse.success(competency.updateGroup(id, input));
    }

    @GetMapping("/groups/{id}/skills")
    public ApiResponse<List<SkillView>> skills(@PathVariable long id) {
        return ApiResponse.success(competency.listSkills(id));
    }

    @GetMapping("/skills")
    public ApiResponse<List<SkillView>> allSkills() {
        return ApiResponse.success(competency.listAllSkills());
    }

    @PostMapping("/groups/{id}/skills")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<SkillView> createSkill(
            @PathVariable long id, @RequestBody SkillInput input) {
        return ApiResponse.success(competency.createSkill(id, input));
    }

    @PutMapping("/skills/{id}")
    public ApiResponse<SkillView> updateSkill(
            @PathVariable long id, @RequestBody SkillInput input) {
        return ApiResponse.success(competency.updateSkill(id, input));
    }

    @DeleteMapping("/skills/{id}")
    public ApiResponse<Void> deleteSkill(@PathVariable long id, @RequestParam long version) {
        competency.deleteSkill(id, version);
        return ApiResponse.success(null);
    }
}
