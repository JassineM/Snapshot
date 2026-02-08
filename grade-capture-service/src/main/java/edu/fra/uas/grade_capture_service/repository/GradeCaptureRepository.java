package edu.fra.uas.grade_capture_service.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import edu.fra.uas.grade_capture_service.model.GradeCaptureEntity;

@Repository
public interface GradeCaptureRepository extends JpaRepository<GradeCaptureEntity, Long> {
    List<GradeCaptureEntity> findByStudentId(Long studentId);
}
