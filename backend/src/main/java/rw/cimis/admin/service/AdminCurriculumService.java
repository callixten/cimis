package rw.cimis.admin.service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.Grade;
import rw.cimis.academic.domain.Subject;
import rw.cimis.academic.repository.GradeRepository;
import rw.cimis.academic.repository.SubjectRepository;
import rw.cimis.admin.dto.BulkTopicsRequest;
import rw.cimis.admin.dto.CurriculumVersionDto;
import rw.cimis.admin.dto.CurriculumVersionRequest;
import rw.cimis.admin.dto.OutcomeDto;
import rw.cimis.admin.dto.OutcomeRequest;
import rw.cimis.admin.dto.SyllabusDto;
import rw.cimis.admin.dto.SyllabusRequest;
import rw.cimis.admin.dto.SyllabusTreeDto;
import rw.cimis.admin.dto.TopicDto;
import rw.cimis.admin.dto.TopicRequest;
import rw.cimis.admin.dto.UnitDto;
import rw.cimis.admin.dto.UnitRequest;
import rw.cimis.admin.mapper.CurriculumMapper;
import rw.cimis.audit.service.AuditService;
import rw.cimis.common.domain.BaseEntity;
import rw.cimis.common.domain.EEntityState;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.curriculum.domain.Combination;
import rw.cimis.curriculum.domain.CurriculumUnit;
import rw.cimis.curriculum.domain.CurriculumVersion;
import rw.cimis.curriculum.domain.LearningOutcome;
import rw.cimis.curriculum.domain.Syllabus;
import rw.cimis.curriculum.domain.Topic;
import rw.cimis.curriculum.repository.CombinationRepository;
import rw.cimis.curriculum.repository.CurriculumUnitRepository;
import rw.cimis.curriculum.service.CombinationRules;
import rw.cimis.curriculum.repository.CurriculumVersionRepository;
import rw.cimis.curriculum.repository.LearningOutcomeRepository;
import rw.cimis.curriculum.repository.SyllabusRepository;
import rw.cimis.curriculum.repository.TopicRepository;
import rw.cimis.security.model.CurrentUserContext;

/**
 * Curriculum data: versions, syllabi, units, topics and learning outcomes.
 *
 * <p>A topic's {@code plannedPeriods} is the denominator of every completion figure, and only
 * active topics count. Progress is computed on read, so an edit here shows on every dashboard at
 * once and nothing stored needs recomputing. Rows are deactivated, never deleted: teaching
 * records point at topics. A row's parent never changes - create a new row instead.
 */
@Service
@RequiredArgsConstructor
public class AdminCurriculumService {

    /** The kinds {@link #setActive} accepts, as they appear in the URL. */
    public enum Kind { VERSIONS, SYLLABI, UNITS, TOPICS, OUTCOMES }

    /** topic.topic_no allows 1-99 (TopicRequest). */
    private static final int MAX_TOPIC_NO = 99;

    private final CurriculumVersionRepository versionRepository;
    private final SyllabusRepository syllabusRepository;
    private final CurriculumUnitRepository unitRepository;
    private final TopicRepository topicRepository;
    private final LearningOutcomeRepository outcomeRepository;
    private final GradeRepository gradeRepository;
    private final SubjectRepository subjectRepository;
    private final CombinationRepository combinationRepository;
    private final CombinationRules combinationRules;
    private final AuditService auditService;

    // ---------------------------------------------------------------- reads

    /** Bounded by construction: a few official releases. */
    @Transactional(readOnly = true)
    public List<CurriculumVersionDto> versions() {
        return versionRepository.findAllByOrderByEffectiveFromDesc().stream().map(CurriculumMapper::toDto).toList();
    }

    /** Bounded by construction: at most grades x subjects for one version. */
    @Transactional(readOnly = true)
    public List<SyllabusDto> syllabi(final UUID versionId) {
        final Map<UUID, Grade> grades = gradeRepository.findAll().stream()
                .collect(Collectors.toMap(BaseEntity::getId, Function.identity()));
        final Map<UUID, Subject> subjects = subjectRepository.findAll().stream()
                .collect(Collectors.toMap(BaseEntity::getId, Function.identity()));
        final Map<UUID, String> combinations = combinationRepository.findAll().stream()
                .collect(Collectors.toMap(BaseEntity::getId, Combination::getCode));
        return syllabusRepository.findByCurriculumVersionId(versionId).stream()
                .sorted(Comparator.comparing((Syllabus s) -> grades.get(s.getGradeId()).getSortOrder())
                        .thenComparing(s -> subjects.get(s.getSubjectId()).getName()))
                .map(s -> CurriculumMapper.toDto(s, grades.get(s.getGradeId()).getName(),
                        subjects.get(s.getSubjectId()).getName(),
                        s.getCombinationId() == null ? null : combinations.get(s.getCombinationId())))
                .toList();
    }

    /** One syllabus in three queries; bounded by the syllabus (tens of units and topics). */
    @Transactional(readOnly = true)
    public SyllabusTreeDto tree(final UUID syllabusId) {
        final Syllabus syllabus = load(syllabusRepository.findById(syllabusId), "Syllabus", syllabusId);
        final List<CurriculumUnit> units = unitRepository.findBySyllabusIdOrderByUnitNo(syllabusId);
        final List<Topic> topics = units.isEmpty() ? List.of()
                : topicRepository.findByUnitIdInOrderByTopicNo(units.stream().map(BaseEntity::getId).toList());
        final Map<UUID, List<OutcomeDto>> outcomes = topics.isEmpty() ? Map.of()
                : outcomeRepository.findByTopicIdInOrderBySeqNo(topics.stream().map(BaseEntity::getId).toList())
                        .stream().map(CurriculumMapper::toDto)
                        .collect(Collectors.groupingBy(OutcomeDto::topicId));
        final Map<UUID, List<Topic>> topicsByUnit = topics.stream().collect(Collectors.groupingBy(Topic::getUnitId));

        return new SyllabusTreeDto(syllabusDto(syllabus), units.stream()
                .map(u -> new SyllabusTreeDto.UnitNode(CurriculumMapper.toDto(u),
                        topicsByUnit.getOrDefault(u.getId(), List.of()).stream()
                                .map(t -> new SyllabusTreeDto.TopicNode(CurriculumMapper.toDto(t),
                                        outcomes.getOrDefault(t.getId(), List.of())))
                                .toList()))
                .toList());
    }

    // ---------------------------------------------------------------- writes

    @Transactional
    public CurriculumVersionDto saveVersion(final CurrentUserContext caller, final UUID id,
            final CurriculumVersionRequest r) {
        final CurriculumVersion version = id == null ? new CurriculumVersion()
                : load(versionRepository.findById(id), "Curriculum version", id);
        version.setCode(r.code().trim().toUpperCase());
        version.setName(r.name().trim());
        version.setEffectiveFrom(r.effectiveFrom());
        version.setStatus(r.status());
        versionRepository.saveAndFlush(version);
        audit(caller, id, "CURRICULUM_VERSION", "curriculum_version", version.getId(),
                version.getCode() + " " + version.getStatus());
        return CurriculumMapper.toDto(version);
    }

    @Transactional
    public SyllabusDto saveSyllabus(final CurrentUserContext caller, final UUID id, final SyllabusRequest r) {
        load(versionRepository.findById(r.curriculumVersionId()), "Curriculum version", r.curriculumVersionId());
        final Grade grade = load(gradeRepository.findById(r.gradeId()), "Grade", r.gradeId());
        load(subjectRepository.findById(r.subjectId()), "Subject", r.subjectId());
        combinationRules.requireFits(r.combinationId(), grade);
        final Syllabus syllabus;
        if (id == null) {
            syllabus = new Syllabus();
            syllabus.setCurriculumVersionId(r.curriculumVersionId());
            syllabus.setGradeId(r.gradeId());
            syllabus.setSubjectId(r.subjectId());
            syllabus.setCombinationId(r.combinationId());
        } else {
            syllabus = load(syllabusRepository.findById(id), "Syllabus", id);
            if (!syllabus.getCurriculumVersionId().equals(r.curriculumVersionId())
                    || !syllabus.getGradeId().equals(r.gradeId()) || !syllabus.getSubjectId().equals(r.subjectId())
                    || !Objects.equals(syllabus.getCombinationId(), r.combinationId())) {
                throw new BusinessRuleException("A syllabus keeps its version, grade, subject and combination. "
                        + "Create a new syllabus instead.");
            }
        }
        syllabus.setPeriodsPerWeek(r.periodsPerWeek());
        syllabusRepository.saveAndFlush(syllabus);
        audit(caller, id, "SYLLABUS", "syllabus", syllabus.getId(), r.periodsPerWeek() + " periods/week");
        return syllabusDto(syllabus);
    }

    @Transactional
    public UnitDto saveUnit(final CurrentUserContext caller, final UUID id, final UnitRequest r) {
        load(syllabusRepository.findById(r.syllabusId()), "Syllabus", r.syllabusId());
        final CurriculumUnit unit = id == null ? new CurriculumUnit() : load(unitRepository.findById(id), "Unit", id);
        keepParent(id == null ? null : unit.getSyllabusId(), r.syllabusId(), "syllabus");
        unit.setSyllabusId(r.syllabusId());
        unit.setUnitNo(r.unitNo());
        unit.setTitle(r.title().trim());
        unit.setKeyCompetence(r.keyCompetence() == null || r.keyCompetence().isBlank() ? null
                : r.keyCompetence().trim());
        unitRepository.saveAndFlush(unit);
        audit(caller, id, "UNIT", "curriculum_unit", unit.getId(), "Unit " + unit.getUnitNo() + " " + unit.getTitle());
        return CurriculumMapper.toDto(unit);
    }

    @Transactional
    public TopicDto saveTopic(final CurrentUserContext caller, final UUID id, final TopicRequest r) {
        load(unitRepository.findById(r.unitId()), "Unit", r.unitId());
        final Topic topic = id == null ? new Topic() : load(topicRepository.findById(id), "Topic", id);
        keepParent(id == null ? null : topic.getUnitId(), r.unitId(), "unit");
        final Short previousPeriods = topic.getPlannedPeriods();
        topic.setUnitId(r.unitId());
        topic.setTopicNo(r.topicNo());
        topic.setTitle(r.title().trim());
        topic.setPlannedPeriods(r.plannedPeriods());
        topic.setPlannedTermNo(r.plannedTermNo());
        topicRepository.saveAndFlush(topic);
        audit(caller, id, "TOPIC", "topic", topic.getId(), topic.getTitle() + ": "
                + (previousPeriods == null ? "" : previousPeriods + " -> ") + topic.getPlannedPeriods()
                + " periods, term " + topic.getPlannedTermNo());
        return CurriculumMapper.toDto(topic);
    }

    /**
     * Adds several lessons to a unit in one go, numbered after its last one. All are saved or
     * none: a bad line leaves the unit as it was.
     */
    @Transactional
    public List<TopicDto> addTopics(final CurrentUserContext caller, final UUID unitId, final BulkTopicsRequest r) {
        final CurriculumUnit unit = load(unitRepository.findById(unitId), "Unit", unitId);
        int next = topicRepository.findByUnitIdInOrderByTopicNo(List.of(unitId)).stream()
                .mapToInt(Topic::getTopicNo).max().orElse(0) + 1;
        if (next + r.lessons().size() - 1 > MAX_TOPIC_NO) {
            throw new BusinessRuleException("A unit holds at most " + MAX_TOPIC_NO + " lessons. Split them into "
                    + "another unit.");
        }
        final List<Topic> created = new java.util.ArrayList<>();
        for (final BulkTopicsRequest.Lesson lesson : r.lessons()) {
            final Topic topic = new Topic();
            topic.setUnitId(unitId);
            topic.setTopicNo((short) next++);
            topic.setTitle(lesson.title().trim());
            topic.setPlannedPeriods(lesson.plannedPeriods());
            topic.setPlannedTermNo(r.plannedTermNo());
            created.add(topicRepository.save(topic));
        }
        topicRepository.flush();
        auditService.record(caller.userId(), "TOPICS_CREATED", "curriculum_unit", unitId,
                created.size() + " lesson(s) in unit " + unit.getUnitNo() + " " + unit.getTitle() + ", term "
                        + r.plannedTermNo());
        return created.stream().map(CurriculumMapper::toDto).toList();
    }

    @Transactional
    public OutcomeDto saveOutcome(final CurrentUserContext caller, final UUID id, final OutcomeRequest r) {
        load(topicRepository.findById(r.topicId()), "Topic", r.topicId());
        final LearningOutcome outcome = id == null ? new LearningOutcome()
                : load(outcomeRepository.findById(id), "Learning outcome", id);
        keepParent(id == null ? null : outcome.getTopicId(), r.topicId(), "topic");
        outcome.setTopicId(r.topicId());
        outcome.setSeqNo(r.seqNo());
        outcome.setKind(r.kind());
        outcome.setDescription(r.description().trim());
        outcomeRepository.saveAndFlush(outcome);
        audit(caller, id, "OUTCOME", "learning_outcome", outcome.getId(), null);
        return CurriculumMapper.toDto(outcome);
    }

    /** Archives or restores a row. An inactive topic leaves every completion denominator at once. */
    @Transactional
    public void setActive(final CurrentUserContext caller, final Kind kind, final UUID id, final boolean active) {
        final BaseEntity row = switch (kind) {
            case VERSIONS -> load(versionRepository.findById(id), "Curriculum version", id);
            case SYLLABI -> load(syllabusRepository.findById(id), "Syllabus", id);
            case UNITS -> load(unitRepository.findById(id), "Unit", id);
            case TOPICS -> load(topicRepository.findById(id), "Topic", id);
            case OUTCOMES -> load(outcomeRepository.findById(id), "Learning outcome", id);
        };
        row.setState(active ? EEntityState.ACTIVE : EEntityState.INACTIVE);
        row.touch();
        final String table = switch (kind) {
            case VERSIONS -> "curriculum_version";
            case SYLLABI -> "syllabus";
            case UNITS -> "curriculum_unit";
            case TOPICS -> "topic";
            case OUTCOMES -> "learning_outcome";
        };
        auditService.record(caller.userId(), table.toUpperCase() + (active ? "_ACTIVATED" : "_DEACTIVATED"), table,
                id, null);
    }

    private SyllabusDto syllabusDto(final Syllabus s) {
        return CurriculumMapper.toDto(s,
                gradeRepository.findById(s.getGradeId()).map(Grade::getName).orElse(null),
                subjectRepository.findById(s.getSubjectId()).map(Subject::getName).orElse(null),
                s.getCombinationId() == null ? null
                        : combinationRepository.findById(s.getCombinationId()).map(Combination::getCode).orElse(null));
    }

    private void audit(final CurrentUserContext caller, final UUID existingId, final String action,
            final String table, final UUID rowId, final String detail) {
        auditService.record(caller.userId(), action + (existingId == null ? "_CREATED" : "_UPDATED"), table, rowId,
                detail);
    }

    private static void keepParent(final UUID current, final UUID requested, final String parent) {
        if (current != null && !current.equals(requested)) {
            throw new BusinessRuleException("This row cannot move to another " + parent + ". Create a new one there.");
        }
    }

    private static <T> T load(final Optional<T> row, final String what, final UUID id) {
        return row.orElseThrow(() -> new ResourceNotFoundException(what, "id", id));
    }
}
