package edu.hcmute.brewskill.training.dto;

import java.time.LocalDate;
import java.util.List;

public record MyProgramView(
        Long id,
        String name,
        String description,
        LocalDate targetDate,
        String status,
        long competencyCount,
        ProgramView.Person assignedTrainer,
        MyProgramSummary.OwnAssignment assignment,
        List<RequiredSkill> skills) {
    public MyProgramView {
        skills = List.copyOf(skills);
    }
}
