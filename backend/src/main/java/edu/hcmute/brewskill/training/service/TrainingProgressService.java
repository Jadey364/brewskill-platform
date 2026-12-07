package edu.hcmute.brewskill.training.service;

import edu.hcmute.brewskill.training.dto.ProgramProgress;

public interface TrainingProgressService {
    edu.hcmute.brewskill.training.dto.TrainingPage<
                    edu.hcmute.brewskill.training.dto.MyProgramSummary>
            listMine(String search, int page, int size, String status);

    ProgramProgress get(Long programId);

    edu.hcmute.brewskill.training.dto.TrainingPage<
                    edu.hcmute.brewskill.training.dto.MyProgramSummary>
            listMine(String search, int page, int size);
}
