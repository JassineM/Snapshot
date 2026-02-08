package edu.fra.uas.grade_capture_service.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.fra.uas.grade_capture_service.model.GradeCaptureEntity;
import edu.fra.uas.grade_capture_service.service.GradeCaptureService;

@RestController
@RequestMapping("/grades")
public class GradeCaptureController {
    private final GradeCaptureService gradeService;

    public GradeCaptureController(GradeCaptureService gradeService) {
        this.gradeService = gradeService;
    }

    // 1. Grundlegende CRUD-Operationen
    @PostMapping
    public GradeCaptureEntity createGrade(@RequestBody GradeCaptureEntity grade) {
        return gradeService.saveGrade(grade);
    }

    @GetMapping
    public ResponseEntity<?> getAllGrades() { return null; }

    @GetMapping("/{id}")
    public ResponseEntity<?> getGradeById(@PathVariable Long id) { return null; }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateGrade(@PathVariable Long id, @RequestBody Object gradeDto) { return null; }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteGrade(@PathVariable Long id) { return null; }

    // 2. Spezifische Abfragen für das Hochschulsystem
    @GetMapping("/student/{studentId}")
    public List<GradeCaptureEntity> getGradesByStudent(@PathVariable Long studentId) {
        return gradeService.getGradesByStudent(studentId);
    }

    @GetMapping("/module/{moduleCode}")
    public ResponseEntity<?> getGradesByModule(@PathVariable String moduleCode) { return null; }

    // 3. Validierung und Versuche
    @PostMapping("/validate")
    public ResponseEntity<?> validateGrade(@RequestBody Object gradeDto) { return null; }

    @GetMapping("/student/{studentId}/attempts/{moduleCode}")
    public ResponseEntity<?> getAttemptsForModule(@PathVariable Long studentId, @PathVariable String moduleCode) { return null; }

    // 4. Audit Trail (Nachverfolgbarkeit)
    @GetMapping("/{id}/history")
    public ResponseEntity<?> getGradeHistory(@PathVariable Long id) { return null; }

}
