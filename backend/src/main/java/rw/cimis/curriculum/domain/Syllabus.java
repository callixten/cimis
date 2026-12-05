package rw.cimis.curriculum.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** The syllabus of one subject in one grade under one curriculum version. */
@Entity
@Table(name = "syllabus")
@Getter
@Setter
public class Syllabus extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "curriculum_version_id", nullable = false)
    private UUID curriculumVersionId;

    @Column(name = "grade_id", nullable = false)
    private UUID gradeId;

    @Column(name = "subject_id", nullable = false)
    private UUID subjectId;

    @Column(name = "periods_per_week", nullable = false)
    private Short periodsPerWeek;

    /** Null: common to every class of the grade. Set: only classes following this combination. */
    @Column(name = "combination_id")
    private UUID combinationId;
}
