package edu.hcmute.brewskill.training.service;

import edu.hcmute.brewskill.training.dto.*;
import java.util.List;

public interface TrainingMaterialService {
    List<MaterialView> list(Long programId);

    MaterialView save(Long programId, Long materialId, MaterialInput input);

    long remove(Long programId, Long materialId, long version);

    MaterialView upload(
            Long programId, Long materialId, long version, String filename, byte[] bytes);

    Document download(Long programId, Long materialId);

    ProgramView duplicate(Long programId, ProgramCommands.Duplicate input);

    record Document(String filename, byte[] bytes) {}
}
