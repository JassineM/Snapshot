package edu.fra.uas.grade_calculation.service;

import org.springframework.stereotype.Service;
import java.util.List;
import edu.fra.uas.grade_calculation.dto.ModuleDTO;

@Service
public class GradeCalculationService {

    /**
     * Calculation for Architecture [cite: 3, 4]
     * Formula: Sum(Grade * Weight) / Sum(Weights) [cite: 12, 23]
     */
    public double calculateArchitectureFromDTO(List<ModuleDTO> modules) {
        if (modules == null || modules.isEmpty()) return 0.0;

        double sumProducts = modules.stream()
                .mapToDouble(m -> m.getNote() * m.getGewichtung())
                .sum();

        double sumWeights = modules.stream()
                .mapToDouble(ModuleDTO::getGewichtung)
                .sum();

        return sumWeights > 0 ? sumProducts / sumWeights : 0.0;
    }

    /**
     * Calculation for Suchttherapie [cite: 36]
     * Formula: (Sum Modules + 3 * Thesis) / (Count + 3) [cite: 37, 38, 47]
     */
    public double calculateSuchttherapieFromDTO(List<ModuleDTO> modules) {
        if (modules == null || modules.isEmpty()) return 0.0;

        double sumGrades = 0;
        int weightedCount = 0;

        for (ModuleDTO m : modules) {
            if (m.getIsMasterThesis()) {
                sumGrades += (m.getNote() * 3);
                weightedCount += 3;
            } else {
                sumGrades += m.getNote();
                weightedCount += 1;
            }
        }

        if (weightedCount == 0) return 0.0;
        
        double rawGrade = sumGrades / weightedCount;
        double gAb = Math.floor(rawGrade * 100) / 100.0;
        return Math.floor(gAb * 10) / 10.0;
    }

    // Helper method for rounding to specified decimal places
    public double formatGrade(double rawGrade, int precision) {
        double factor = Math.pow(10, precision);
        return Math.floor(rawGrade * factor) / factor;
    }

}




