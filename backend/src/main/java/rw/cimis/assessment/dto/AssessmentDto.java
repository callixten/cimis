package rw.cimis.assessment.dto;

import java.time.LocalDate;
import java.util.UUID;

import rw.cimis.assessment.domain.EAssessmentKind;

/** {@code classGroupName}/{@code subjectName} null means all classes / all subjects. */
public record AssessmentDto(
        UUID id,
        EAssessmentKind kind,
        String kindLabel,
        String title,
        LocalDate scheduledOn,
        long daysLeft,
        int preparationPercent,
        String classGroupName,
        String subjectName) {
}
