package edu.fra.uas.grade_calculation.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Data Transfer Object for Module information.
 * Contains grade, weight, and thesis indicator for grade calculations.
 */
public class ModuleDTO {

    @NotBlank(message = "Module name is required")
    private String moduleName;

    @NotNull(message = "Grade (note) is required")
    @DecimalMin(value = "1.0", message = "Grade must be between 1.0 and 5.0")
    @DecimalMax(value = "5.0", message = "Grade must be between 1.0 and 5.0")
    private Double note;

    @NotNull(message = "Weight (gewichtung) is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Weight must be greater than 0")
    private Double gewichtung;

    @NotNull(message = "Master thesis indicator is required")
    private Boolean isMasterThesis;

    private String description;

    // Constructors
    public ModuleDTO() {
    }

    public ModuleDTO(String moduleName, Double note, Double gewichtung, Boolean isMasterThesis) {
        this.moduleName = moduleName;
        this.note = note;
        this.gewichtung = gewichtung;
        this.isMasterThesis = isMasterThesis;
    }

    public ModuleDTO(String moduleName, Double note, Double gewichtung, Boolean isMasterThesis, String description) {
        this(moduleName, note, gewichtung, isMasterThesis);
        this.description = description;
    }

    // Getters and Setters
    public String getModuleName() {
        return moduleName;
    }

    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }

    public Double getNote() {
        return note;
    }

    public void setNote(Double note) {
        this.note = note;
    }

    public Double getGewichtung() {
        return gewichtung;
    }

    public void setGewichtung(Double gewichtung) {
        this.gewichtung = gewichtung;
    }

    public Boolean getIsMasterThesis() {
        return isMasterThesis;
    }

    public void setIsMasterThesis(Boolean isMasterThesis) {
        this.isMasterThesis = isMasterThesis;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
