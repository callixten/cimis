package rw.cimis.school.dto;

/** Head counts for the Head Teacher's dashboard, in the current academic year. */
public record SchoolSummaryDto(long teachers, long classes, long students, long unassignedCourses) {
}
