package edu.fra.uas.grade_calculation.controller;

import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.validation.Valid;
import edu.fra.uas.grade_calculation.dto.ModuleDTO;
import edu.fra.uas.grade_calculation.dto.GradeResponse;
import edu.fra.uas.grade_calculation.service.GradeCalculationService;
import org.slf4j.MDC;

/**
 * REST Controller for Grade Calculation operations.
 */
@RestController
@RequestMapping("/api/v1/calculation")
public class GradeCalculationController {

    @Autowired
    private GradeCalculationService gradeCalculationService;

    // 1. Calculation for Architecture program (Bachelor)
    // Based on: Sum(Grade * Weight) / Sum(Weights) [9, 10]
    @PostMapping("/architecture")
    public ResponseEntity<GradeResponse> calculateArchitectureGrade(@Valid @RequestBody List<ModuleDTO> modules) {
        String traceId = MDC.get("traceId") != null ? MDC.get("traceId") : "N/A";
        
        double gesamtNote = gradeCalculationService.calculateArchitectureFromDTO(modules);
        
        GradeResponse response = new GradeResponse();
        response.setGesamtNote(gesamtNote);
        response.setZeugnisNote(gesamtNote);
        response.setProgram("Architecture (Bachelor)");
        response.setModuleCount(modules.size());
        response.setStatus("SUCCESS");
        response.setCalculatedAt(LocalDateTime.now());
        response.setTraceId(traceId);
        
        return ResponseEntity.ok(response);
    }

    // 2. Calculation for Addiction Therapy (Master)
    // Rule: Thesis counts triple (numerator and denominator) [11, 12]
    @PostMapping("/suchttherapie")
    public ResponseEntity<GradeResponse> calculateSuchttherapieGrade(@Valid @RequestBody List<ModuleDTO> modules) {
        String traceId = MDC.get("traceId") != null ? MDC.get("traceId") : "N/A";
        
        double gesamtNote = gradeCalculationService.calculateSuchttherapieFromDTO(modules);
        
        GradeResponse response = new GradeResponse();
        response.setGesamtNote(gesamtNote);
        response.setZeugnisNote(gesamtNote);
        response.setProgram("Suchttherapie (Master)");
        response.setModuleCount(modules.size());
        response.setStatus("SUCCESS");
        response.setCalculatedAt(LocalDateTime.now());
        response.setTraceId(traceId);
        
        return ResponseEntity.ok(response);
    }

    // 3. Generic calculation via Student-ID
    // Fetches data from Grade-Capture-Service and calculates overall GPA [5, 13, 14]
    @GetMapping("/student/{studentId}")
    public ResponseEntity<GradeResponse> calculateFullTranscript(@PathVariable Long studentId) {
        String traceId = MDC.get("traceId") != null ? MDC.get("traceId") : "N/A";
        
        // Placeholder: In production, fetch modules from Grade-Capture-Service
        GradeResponse response = new GradeResponse();
        response.setGesamtNote(0.0);
        response.setZeugnisNote(0.0);
        response.setProgram("Unknown");
        response.setModuleCount(0);
        response.setStatus("STUDENT_ID_" + studentId + "_LOOKUP_REQUIRED");
        response.setCalculatedAt(LocalDateTime.now());
        response.setTraceId(traceId);
        
        return ResponseEntity.ok(response);
    }

    // 4. Validation of provisional grades (Simulation)
    // Allows students to check what GPA they would have with fictional grades [14]
    @PostMapping("/simulate")
    public ResponseEntity<GradeResponse> simulateGPA(@Valid @RequestBody List<ModuleDTO> currentAndFakeModules) {
        String traceId = MDC.get("traceId") != null ? MDC.get("traceId") : "N/A";
        
        // Assume first module determines program (simplified logic)
        boolean hasThesis = currentAndFakeModules.stream()
            .anyMatch(m -> m.getIsMasterThesis() != null && m.getIsMasterThesis());
        
        double simulatedGrade = hasThesis
            ? gradeCalculationService.calculateSuchttherapieFromDTO(currentAndFakeModules)
            : gradeCalculationService.calculateArchitectureFromDTO(currentAndFakeModules);
        
        GradeResponse response = new GradeResponse();
        response.setGesamtNote(simulatedGrade);
        response.setZeugnisNote(simulatedGrade);
        response.setProgram(hasThesis ? "Suchttherapie (Master)" : "Architecture (Bachelor)");
        response.setModuleCount(currentAndFakeModules.size());
        response.setStatus("SIMULATION");
        response.setCalculatedAt(LocalDateTime.now());
        response.setTraceId(traceId);
        
        return ResponseEntity.ok(response);
    }

    // 5. Health check for monitoring (Standard for microservices) [15, 16]
    @GetMapping("/health")
    public ResponseEntity<String> getHealthStatus() {
        return ResponseEntity.ok("Grade Calculation Service is up and running");
    }

}
