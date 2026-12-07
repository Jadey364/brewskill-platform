package edu.hcmute.brewskill.training.service.impl;

import static edu.hcmute.brewskill.training.domain.TrainingValidation.*;

import edu.hcmute.brewskill.competency.service.TrainingSkillCatalog;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.service.CurrentIdentityFacade;
import edu.hcmute.brewskill.training.dao.*;
import edu.hcmute.brewskill.training.dto.*;
import edu.hcmute.brewskill.training.entity.*;
import edu.hcmute.brewskill.training.service.*;
import edu.hcmute.brewskill.training.storage.PrivateTrainingDocuments;
import java.time.Clock;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
@Transactional
public class TrainingMaterialServiceImpl implements TrainingMaterialService {
    private final TrainingProgramService training;
    private final TrainingParticipationFacade participation;
    private final CurrentIdentityFacade identities;
    private final TrainingProgramRepository programs;
    private final TrainingMaterialRepository materials;
    private final PrivateTrainingDocuments documents;
    private final TrainingSkillCatalog skills;
    private final Clock clock;

    public TrainingMaterialServiceImpl(
            TrainingProgramService training,
            TrainingParticipationFacade participation,
            CurrentIdentityFacade identities,
            TrainingProgramRepository programs,
            TrainingMaterialRepository materials,
            PrivateTrainingDocuments documents,
            TrainingSkillCatalog skills,
            Clock clock) {
        this.training = training;
        this.participation = participation;
        this.identities = identities;
        this.programs = programs;
        this.materials = materials;
        this.documents = documents;
        this.skills = skills;
        this.clock = clock;
    }

    private void readScope(Long id) {
        if (identities.requireCurrentIdentity().activeRoles().contains(Role.BARISTA))
            participation.readMyProgram(id);
        else training.get(id);
    }

    private TrainingProgram edit(Long id, Long version) {
        if (version == null || version < 0) throw invalid("A current version is required.");
        training.requireManagementScope(id, version);
        var program = programs.findById(id).orElseThrow(this::missing);
        program.requireEditable();
        return program;
    }

    private TrainingFailure missing() {
        return new TrainingFailure(
                404, "MATERIAL_NOT_FOUND", "The training material was not found.");
    }

    private TrainingMaterial material(Long program, Long id) {
        positive(id);
        return materials.findByIdAndProgramId(id, program).orElseThrow(this::missing);
    }

    private void touch(TrainingProgram program) {
        program.updateInformation(
                program.getName(),
                program.getDescription(),
                program.getTargetDate(),
                program.getAssignedTrainerId(),
                clock.instant());
        programs.flush();
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public List<MaterialView> list(Long id) {
        readScope(id);
        return materials.findByProgramIdOrderById(id).stream().map(TrainingMaterial::view).toList();
    }

    @Override
    public MaterialView save(Long id, Long materialId, MaterialInput input) {
        if (input == null) throw invalid("Material information is required.");
        var program = edit(id, input.version());
        if (input.programSkillId() != null
                && program.getSkills().stream()
                        .noneMatch(
                                link ->
                                        link.isActive()
                                                && link.getId().equals(input.programSkillId())))
            throw invalid("Select a competency currently linked to this program.");
        if (materialId == null && materials.findByProgramIdOrderById(id).size() >= 200)
            throw invalid("A program may contain at most 200 reference materials.");
        var row =
                materialId == null
                        ? new TrainingMaterial(id, input, clock.instant())
                        : material(id, materialId);
        if (materialId != null) row.update(input, clock.instant());
        materials.saveAndFlush(row);
        touch(program);
        return row.view().withVersion(program.getVersion());
    }

    @Override
    public long remove(Long id, Long materialId, long version) {
        var program = edit(id, version);
        var row = material(id, materialId);
        String key = row.getDocumentKey();
        materials.delete(row);
        materials.flush();
        touch(program);
        documents.deleteAfterCommit(key);
        return program.getVersion();
    }

    @Override
    public MaterialView upload(
            Long id, Long materialId, long version, String filename, byte[] bytes) {
        var program = edit(id, version);
        var row = material(id, materialId);
        filename = PrivateTrainingDocuments.filename(filename);
        String key = documents.store(bytes), old = row.getDocumentKey();
        row.attach(key, filename, clock.instant());
        materials.flush();
        touch(program);
        documents.deleteAfterCommit(old);
        return row.view().withVersion(program.getVersion());
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Document download(Long id, Long materialId) {
        readScope(id);
        var row = material(id, materialId);
        if (row.getDocumentKey() == null) throw missing();
        return new Document(row.getDocumentName(), documents.read(row.getDocumentKey()));
    }

    @Override
    public ProgramView duplicate(Long id, ProgramCommands.Duplicate input) {
        if (input == null || input.version() == null || input.version() < 0)
            throw invalid("A current version is required.");
        training.requireManagementScope(id, input.version());
        var source = training.get(id);
        var available =
                skills
                        .readReferences(
                                source.skills().stream()
                                        .map(ProgramView.LinkedSkill::skillId)
                                        .toList())
                        .stream()
                        .filter(ref -> ref.available())
                        .map(ref -> ref.id())
                        .toList();
        if (available.size() != source.skills().size())
            throw invalid(
                    "Some source competencies are unavailable. Review the source program before duplicating.");
        var target =
                training.create(
                        new ProgramInput(
                                input.name(),
                                source.description(),
                                null,
                                source.assignedTrainer().id(),
                                available,
                                List.of(),
                                null,
                                null,
                                true));
        var linkIds = new HashMap<Long, Long>();
        for (var link : source.skills())
            target.skills().stream()
                    .filter(t -> t.skillId().equals(link.skillId()))
                    .findFirst()
                    .ifPresent(t -> linkIds.put(link.linkId(), t.linkId()));
        for (var row : materials.findByProgramIdOrderById(id)) {
            var copy =
                    new TrainingMaterial(
                            target.id(),
                            row.copyInput(
                                    row.getProgramSkillId() == null
                                            ? null
                                            : linkIds.get(row.getProgramSkillId())),
                            clock.instant());
            if (row.getProgramSkillId() != null && !linkIds.containsKey(row.getProgramSkillId()))
                throw invalid(
                        "A source material refers to a retired competency. Review it before duplicating.");
            if (row.getDocumentKey() != null)
                copy.attach(
                        documents.copy(row.getDocumentKey()),
                        row.getDocumentName(),
                        clock.instant());
            materials.save(copy);
        }
        materials.flush();
        return training.get(target.id());
    }
}
