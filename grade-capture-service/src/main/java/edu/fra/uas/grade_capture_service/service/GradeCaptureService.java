package edu.fra.uas.grade_capture_service.service;

import java.util.List;
import org.springframework.stereotype.Service;

import edu.fra.uas.grade_capture_service.model.GradeCaptureEntity;
import edu.fra.uas.grade_capture_service.repository.GradeCaptureRepository;

@Service
public class GradeCaptureService {
    private final GradeCaptureRepository repo;

    public GradeCaptureService(GradeCaptureRepository repo) {
        this.repo = repo;
    }

    public GradeCaptureEntity saveGrade(GradeCaptureEntity grade) {
        return repo.save(grade);
    }

    public List<GradeCaptureEntity> getGradesByStudent(Long studentId) {
        return repo.findByStudentId(studentId);
    }
}
