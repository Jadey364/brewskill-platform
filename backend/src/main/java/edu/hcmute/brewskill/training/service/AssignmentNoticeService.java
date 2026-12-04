package edu.hcmute.brewskill.training.service;

import edu.hcmute.brewskill.training.dto.*;

public interface AssignmentNoticeService {
    TrainingPage<AssignmentNoticeView> listMine(int page, int size);
}
