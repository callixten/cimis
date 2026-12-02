package rw.cimis.academic.service;

import rw.cimis.academic.domain.AcademicYear;
import rw.cimis.academic.domain.Term;

/** The term in force, its year and its teaching calendar. */
public record TermCalendar(AcademicYear academicYear, Term term, TeachingCalendar calendar) {
}
