package rw.cimis.admin.service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.AcademicYear;
import rw.cimis.academic.domain.EYearStatus;
import rw.cimis.academic.domain.CalendarBreak;
import rw.cimis.academic.domain.ELevelBand;
import rw.cimis.academic.domain.EducationLevel;
import rw.cimis.academic.domain.Grade;
import rw.cimis.academic.domain.Subject;
import rw.cimis.academic.domain.Term;
import rw.cimis.academic.repository.AcademicYearRepository;
import rw.cimis.academic.repository.CalendarBreakRepository;
import rw.cimis.academic.repository.EducationLevelRepository;
import rw.cimis.academic.repository.GradeRepository;
import rw.cimis.academic.repository.SubjectRepository;
import rw.cimis.academic.repository.TermRepository;
import rw.cimis.admin.dto.AcademicYearDto;
import rw.cimis.admin.dto.AcademicYearRequest;
import rw.cimis.admin.dto.CalendarBreakDto;
import rw.cimis.admin.dto.CalendarBreakRequest;
import rw.cimis.admin.dto.GradeDto;
import rw.cimis.admin.dto.GradeRequest;
import rw.cimis.admin.dto.SubjectDto;
import rw.cimis.admin.dto.SubjectRequest;
import rw.cimis.admin.dto.TermDto;
import rw.cimis.admin.dto.TermRequest;
import rw.cimis.admin.mapper.AcademicMapper;
import rw.cimis.audit.service.AuditService;
import rw.cimis.common.domain.BaseEntity;
import rw.cimis.common.domain.EEntityState;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.security.model.CurrentUserContext;

/**
 * The academic calendar (years, terms, breaks) and the grade and subject catalogues.
 *
 * <p>Teaching time is counted in teaching days inside a term minus its breaks
 * ({@code TeachingCalendar}), so every term or break change moves pace and forecast figures on
 * the next read; nothing stored needs recomputing. Rows are deactivated, never deleted.
 *
 * <p>Every list here is bounded by construction: a handful of years, three terms a year, a few
 * breaks a term, twelve grades, and a national subject catalogue of a few dozen.
 */
@Service
@RequiredArgsConstructor
public class AdminAcademicService {

    /** The kinds {@link #setActive} accepts, as they appear in the URL. */
    public enum Kind { YEARS, TERMS, BREAKS, GRADES, SUBJECTS }

    private final AcademicYearRepository yearRepository;
    private final TermRepository termRepository;
    private final CalendarBreakRepository breakRepository;
    private final GradeRepository gradeRepository;
    private final SubjectRepository subjectRepository;
    private final EducationLevelRepository levelRepository;
    private final AuditService auditService;

    // ---------------------------------------------------------------- reads

    @Transactional(readOnly = true)
    public List<AcademicYearDto> years() {
        return yearRepository.findAllByOrderByStartDateDesc().stream().map(AcademicMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<TermDto> terms(final UUID academicYearId) {
        return termRepository.findByAcademicYearIdOrderByTermNo(academicYearId).stream()
                .map(AcademicMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<CalendarBreakDto> breaks(final UUID termId) {
        return breakRepository.findByTermIdOrderByStartDate(termId).stream().map(AcademicMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<GradeDto> grades() {
        final Map<UUID, EducationLevel> levels = levelRepository.findAll().stream()
                .collect(Collectors.toMap(BaseEntity::getId, Function.identity()));
        final Comparator<Grade> byLevel = Comparator.comparing(g -> levels.get(g.getLevelId()).getSortOrder());
        return gradeRepository.findAllByOrderBySortOrderAscCodeAsc().stream()
                .sorted(byLevel.thenComparing(Grade::getSortOrder).thenComparing(Grade::getCode))
                .map(g -> AcademicMapper.toDto(g, levels.get(g.getLevelId()).getName())).toList();
    }

    @Transactional(readOnly = true)
    public List<SubjectDto> subjects() {
        return subjectRepository.findAllByOrderByNameAsc().stream().map(AcademicMapper::toDto).toList();
    }

    // ---------------------------------------------------------------- writes

    @Transactional
    public AcademicYearDto saveYear(final CurrentUserContext caller, final UUID id, final AcademicYearRequest r) {
        requireOrder(r.startDate(), r.endDate(), false);
        final AcademicYear year = id == null ? new AcademicYear() : load(yearRepository.findById(id), "Academic year", id);
        year.setName(r.name().trim());
        year.setStartDate(r.startDate());
        year.setEndDate(r.endDate());
        yearRepository.saveAndFlush(year);
        audit(caller, id, "ACADEMIC_YEAR", "academic_year", year.getId(), year.getName());
        return AcademicMapper.toDto(year);
    }

    /**
     * Opens a year as the one everyone works in. The previous current year becomes CLOSED: still
     * selectable and editable, but no longer the default.
     */
    @Transactional
    public AcademicYearDto openYear(final CurrentUserContext caller, final UUID id) {
        final AcademicYear year = load(yearRepository.findById(id), "Academic year", id);
        if (!year.isActive()) {
            throw new BusinessRuleException("Activate " + year.getName() + " before opening it.");
        }
        if (year.getStatus() == EYearStatus.CURRENT) {
            throw new BusinessRuleException(year.getName() + " is already the current year.");
        }
        final String previous = yearRepository.findFirstByStatusAndState(EYearStatus.CURRENT, EEntityState.ACTIVE)
                .map(current -> {
                    current.setStatus(EYearStatus.CLOSED);
                    yearRepository.saveAndFlush(current);
                    return current.getName();
                })
                .orElse(null);
        year.setStatus(EYearStatus.CURRENT);
        yearRepository.saveAndFlush(year);
        auditService.record(caller.userId(), "ACADEMIC_YEAR_OPENED", "academic_year", id,
                previous == null ? year.getName() : year.getName() + " (closed " + previous + ")");
        return AcademicMapper.toDto(year);
    }

    @Transactional
    public TermDto saveTerm(final CurrentUserContext caller, final UUID id, final TermRequest r) {
        requireOrder(r.startDate(), r.endDate(), false);
        final AcademicYear year = load(yearRepository.findById(r.academicYearId()), "Academic year", r.academicYearId());
        requireWithin(r.startDate(), r.endDate(), year.getStartDate(), year.getEndDate(),
                "The term must fall inside the " + year.getName() + " academic year.");
        termRepository.findByAcademicYearIdOrderByTermNo(year.getId()).stream()
                .filter(t -> t.isActive() && !t.getId().equals(id))
                .filter(t -> !r.startDate().isAfter(t.getEndDate()) && !r.endDate().isBefore(t.getStartDate()))
                .findFirst()
                .ifPresent(t -> {
                    throw new BusinessRuleException("These dates overlap " + t.getName() + ". Terms cannot overlap.");
                });

        final Term term = id == null ? new Term() : load(termRepository.findById(id), "Term", id);
        term.setAcademicYearId(year.getId());
        term.setTermNo(r.termNo());
        term.setName(r.name().trim());
        term.setStartDate(r.startDate());
        term.setEndDate(r.endDate());
        termRepository.saveAndFlush(term);
        audit(caller, id, "TERM", "term", term.getId(), year.getName() + " " + term.getName());
        return AcademicMapper.toDto(term);
    }

    @Transactional
    public CalendarBreakDto saveBreak(final CurrentUserContext caller, final UUID id, final CalendarBreakRequest r) {
        requireOrder(r.startDate(), r.endDate(), true);
        final Term term = load(termRepository.findById(r.termId()), "Term", r.termId());
        requireWithin(r.startDate(), r.endDate(), term.getStartDate(), term.getEndDate(),
                "The break must fall inside " + term.getName() + ".");

        final CalendarBreak row = id == null ? new CalendarBreak() : load(breakRepository.findById(id), "Break", id);
        row.setTermId(term.getId());
        row.setName(r.name().trim());
        row.setStartDate(r.startDate());
        row.setEndDate(r.endDate());
        breakRepository.saveAndFlush(row);
        audit(caller, id, "CALENDAR_BREAK", "calendar_break", row.getId(),
                row.getName() + " " + row.getStartDate() + ".." + row.getEndDate());
        return AcademicMapper.toDto(row);
    }

    @Transactional
    public GradeDto saveGrade(final CurrentUserContext caller, final UUID id, final GradeRequest r) {
        final Grade grade = id == null ? new Grade() : load(gradeRepository.findById(id), "Grade", id);
        final EducationLevel level = load(levelRepository.findById(r.levelId()), "Level", r.levelId());
        if (!level.isActive() && !level.getId().equals(grade.getLevelId())) {
            throw new BusinessRuleException(level.getName() + " has been retired. Choose an active level.");
        }
        requireBandFits(r.levelBand(), level);
        grade.setLevelId(level.getId());
        grade.setCode(r.code().trim().toUpperCase());
        grade.setName(r.name().trim());
        grade.setLevelBand(r.levelBand());
        grade.setSortOrder(r.sortOrder());
        gradeRepository.saveAndFlush(grade);
        audit(caller, id, "GRADE", "grade", grade.getId(), grade.getCode());
        return AcademicMapper.toDto(grade, level.getName());
    }

    @Transactional
    public SubjectDto saveSubject(final CurrentUserContext caller, final UUID id, final SubjectRequest r) {
        final Subject subject = id == null ? new Subject() : load(subjectRepository.findById(id), "Subject", id);
        subject.setCode(r.code().trim().toUpperCase());
        subject.setName(r.name().trim());
        subjectRepository.saveAndFlush(subject);
        audit(caller, id, "SUBJECT", "subject", subject.getId(), subject.getCode());
        return AcademicMapper.toDto(subject);
    }

    /** Archives or restores a row. Deactivating a term or break changes teaching-day counts at once. */
    @Transactional
    public void setActive(final CurrentUserContext caller, final Kind kind, final UUID id, final boolean active) {
        final BaseEntity row = switch (kind) {
            case YEARS -> requireNotCurrent(load(yearRepository.findById(id), "Academic year", id), active);
            case TERMS -> load(termRepository.findById(id), "Term", id);
            case BREAKS -> load(breakRepository.findById(id), "Break", id);
            case GRADES -> load(gradeRepository.findById(id), "Grade", id);
            case SUBJECTS -> load(subjectRepository.findById(id), "Subject", id);
        };
        row.setState(active ? EEntityState.ACTIVE : EEntityState.INACTIVE);
        row.touch();
        final String table = switch (kind) {
            case YEARS -> "academic_year";
            case TERMS -> "term";
            case BREAKS -> "calendar_break";
            case GRADES -> "grade";
            case SUBJECTS -> "subject";
        };
        auditService.record(caller.userId(), table.toUpperCase() + (active ? "_ACTIVATED" : "_DEACTIVATED"), table,
                id, null);
    }

    /**
     * A built-in level (one some band names) takes only its own bands, e.g. Primary takes P1-P3
     * and P4-P6. A level an administrator added has no bands of its own and takes any.
     */
    private static void requireBandFits(final ELevelBand band, final EducationLevel level) {
        final boolean builtIn = Arrays.stream(ELevelBand.values()).anyMatch(b -> b.levelCode().equals(level.getCode()));
        if (builtIn && !band.levelCode().equals(level.getCode())) {
            throw new BusinessRuleException("The " + band.getLabel() + " band is not part of " + level.getName()
                    + ". Choose one of " + level.getName() + "'s bands.");
        }
    }

    private static AcademicYear requireNotCurrent(final AcademicYear year, final boolean active) {
        if (!active && year.getStatus() == EYearStatus.CURRENT) {
            throw new BusinessRuleException(year.getName() + " is the current year. Open another year first.");
        }
        return year;
    }

    private void audit(final CurrentUserContext caller, final UUID existingId, final String action,
            final String table, final UUID rowId, final String detail) {
        auditService.record(caller.userId(), action + (existingId == null ? "_CREATED" : "_UPDATED"), table, rowId,
                detail);
    }

    private static <T> T load(final java.util.Optional<T> row, final String what, final UUID id) {
        return row.orElseThrow(() -> new ResourceNotFoundException(what, "id", id));
    }

    private static void requireOrder(final LocalDate start, final LocalDate end, final boolean sameDayAllowed) {
        if (sameDayAllowed ? end.isBefore(start) : !end.isAfter(start)) {
            throw new BusinessRuleException("The last day must come after the first day.");
        }
    }

    private static void requireWithin(final LocalDate start, final LocalDate end, final LocalDate outerStart,
            final LocalDate outerEnd, final String message) {
        if (start.isBefore(outerStart) || end.isAfter(outerEnd)) {
            throw new BusinessRuleException(message);
        }
    }
}
