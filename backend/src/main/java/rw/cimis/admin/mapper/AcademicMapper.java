package rw.cimis.admin.mapper;

import rw.cimis.academic.domain.AcademicYear;
import rw.cimis.academic.domain.CalendarBreak;
import rw.cimis.academic.domain.Grade;
import rw.cimis.academic.domain.Subject;
import rw.cimis.academic.domain.Term;
import rw.cimis.admin.dto.AcademicYearDto;
import rw.cimis.admin.dto.CalendarBreakDto;
import rw.cimis.admin.dto.GradeDto;
import rw.cimis.admin.dto.SubjectDto;
import rw.cimis.admin.dto.TermDto;

public final class AcademicMapper {

    private AcademicMapper() {
        throw new UnsupportedOperationException("This class should never be instantiated");
    }

    public static AcademicYearDto toDto(final AcademicYear y) {
        return new AcademicYearDto(y.getId(), y.getName(), y.getStartDate(), y.getEndDate(), y.getStatus(),
                y.isActive());
    }

    public static TermDto toDto(final Term t) {
        return new TermDto(t.getId(), t.getAcademicYearId(), t.getTermNo(), t.getName(), t.getStartDate(),
                t.getEndDate(), t.isActive());
    }

    public static CalendarBreakDto toDto(final CalendarBreak b) {
        return new CalendarBreakDto(b.getId(), b.getTermId(), b.getName(), b.getStartDate(), b.getEndDate(),
                b.isActive());
    }

    public static GradeDto toDto(final Grade g, final String levelName) {
        return new GradeDto(g.getId(), g.getCode(), g.getName(), g.getLevelId(), levelName, g.getLevelBand(),
                g.getSortOrder(), g.isActive());
    }

    public static SubjectDto toDto(final Subject s) {
        return new SubjectDto(s.getId(), s.getCode(), s.getName(), s.isActive());
    }
}
