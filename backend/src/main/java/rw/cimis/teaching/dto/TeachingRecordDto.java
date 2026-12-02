package rw.cimis.teaching.dto;

import java.time.LocalDate;
import java.time.Instant;
import java.util.UUID;

import rw.cimis.teaching.domain.ETeachingRecordStatus;

public record TeachingRecordDto(
        UUID id,
        UUID assignmentId,
        LocalDate taughtOn,
        int periods,
        String contentCovered,
        String remarks,
        ETeachingRecordStatus status,
        String rejectionReason,
        Instant submittedAt,
        Instant reviewedAt,
        String teacherName,
        String reviewerName,
        String classGroupName,
        String gradeName,
        String subjectName,
        int unitNo,
        int topicNo,
        String topicTitle) {
}
