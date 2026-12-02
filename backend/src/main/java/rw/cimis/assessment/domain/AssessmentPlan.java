package rw.cimis.assessment.domain;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** An assessment planned for a term. Null class/subject means the whole school. */
@Entity
@Table(name = "assessment_plan")
@Getter
@Setter
public class AssessmentPlan extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "school_id", nullable = false)
    private UUID schoolId;

    @Column(name = "term_id", nullable = false)
    private UUID termId;

    @Column(name = "class_group_id")
    private UUID classGroupId;

    @Column(name = "subject_id")
    private UUID subjectId;

    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false, length = 24)
    private EAssessmentKind kind;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "scheduled_on", nullable = false)
    private LocalDate scheduledOn;

    @Column(name = "preparation_pct", nullable = false)
    private Short preparationPct;
}
