package rw.cimis.progress.dto;

import java.util.List;

/** The Syllabus Tracker screen: one assignment's summary and its topics in teaching order. */
public record SyllabusProgressDto(
        String termName,
        AssignmentProgressDto summary,
        List<TopicProgressDto> topics) {
}
