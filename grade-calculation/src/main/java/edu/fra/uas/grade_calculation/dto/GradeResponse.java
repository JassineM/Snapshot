package edu.fra.uas.grade_calculation.dto;

import java.time.LocalDateTime;

/**
 * Response object for grade calculations.
 * Contains both the raw calculated grade (gesamt_note) and the formatted certificate grade (zeugnis_note).
 */
public class GradeResponse {

    private Double gesamtNote;
    private Double zeugnisNote;
    private String program;
    private Integer moduleCount;
    private String status;
    private LocalDateTime calculatedAt;
    private String traceId;

    // Constructor
    public GradeResponse() {
    }

    public GradeResponse(Double gesamtNote, Double zeugnisNote, String program, 
                        Integer moduleCount, String status, LocalDateTime calculatedAt, String traceId) {
        this.gesamtNote = gesamtNote;
        this.zeugnisNote = zeugnisNote;
        this.program = program;
        this.moduleCount = moduleCount;
        this.status = status;
        this.calculatedAt = calculatedAt;
        this.traceId = traceId;
    }

    // Getters and Setters
    public Double getGesamtNote() {
        return gesamtNote;
    }

    public void setGesamtNote(Double gesamtNote) {
        this.gesamtNote = gesamtNote;
    }

    public Double getZeugnisNote() {
        return zeugnisNote;
    }

    public void setZeugnisNote(Double zeugnisNote) {
        this.zeugnisNote = zeugnisNote;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public Integer getModuleCount() {
        return moduleCount;
    }

    public void setModuleCount(Integer moduleCount) {
        this.moduleCount = moduleCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCalculatedAt() {
        return calculatedAt;
    }

    public void setCalculatedAt(LocalDateTime calculatedAt) {
        this.calculatedAt = calculatedAt;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }
}
