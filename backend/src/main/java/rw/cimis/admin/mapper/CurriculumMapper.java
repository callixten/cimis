package rw.cimis.admin.mapper;

import rw.cimis.admin.dto.CurriculumVersionDto;
import rw.cimis.admin.dto.OutcomeDto;
import rw.cimis.admin.dto.SyllabusDto;
import rw.cimis.admin.dto.TopicDto;
import rw.cimis.admin.dto.UnitDto;
import rw.cimis.curriculum.domain.CurriculumUnit;
import rw.cimis.curriculum.domain.CurriculumVersion;
import rw.cimis.curriculum.domain.LearningOutcome;
import rw.cimis.curriculum.domain.Syllabus;
import rw.cimis.curriculum.domain.Topic;

public final class CurriculumMapper {

    private CurriculumMapper() {
        throw new UnsupportedOperationException("This class should never be instantiated");
    }

    public static CurriculumVersionDto toDto(final CurriculumVersion v) {
        return new CurriculumVersionDto(v.getId(), v.getCode(), v.getName(), v.getEffectiveFrom(), v.getStatus(),
                v.isActive());
    }

    public static SyllabusDto toDto(final Syllabus s, final String gradeName, final String subjectName,
            final String combinationCode) {
        return new SyllabusDto(s.getId(), s.getCurriculumVersionId(), s.getGradeId(), gradeName, s.getSubjectId(),
                subjectName, s.getPeriodsPerWeek(), s.getCombinationId(), combinationCode, s.isActive());
    }

    public static UnitDto toDto(final CurriculumUnit u) {
        return new UnitDto(u.getId(), u.getSyllabusId(), u.getUnitNo(), u.getTitle(), u.getKeyCompetence(),
                u.isActive());
    }

    public static TopicDto toDto(final Topic t) {
        return new TopicDto(t.getId(), t.getUnitId(), t.getTopicNo(), t.getTitle(), t.getPlannedPeriods(),
                t.getPlannedTermNo(), t.isActive());
    }

    public static OutcomeDto toDto(final LearningOutcome o) {
        return new OutcomeDto(o.getId(), o.getTopicId(), o.getSeqNo(), o.getKind(), o.getDescription(),
                o.isActive());
    }
}
