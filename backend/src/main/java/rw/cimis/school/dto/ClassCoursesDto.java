package rw.cimis.school.dto;

import java.util.List;
import java.util.UUID;

/**
 * One class and every course it follows (its grade's common courses plus its combination's),
 * with the teacher allocated to each (or none).
 */
public record ClassCoursesDto(UUID classGroupId, String className, String gradeName, String combinationCode,
        List<CourseRowDto> courses) {

    public record CourseRowDto(UUID syllabusId, String subjectCode, String subjectName, short periodsPerWeek,
            UUID assignmentId, UUID teacherId, String teacherName) {
    }
}
