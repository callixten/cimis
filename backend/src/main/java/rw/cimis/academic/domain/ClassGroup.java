package rw.cimis.academic.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** A stream of learners in one school, grade and year: "P5 A". */
@Entity
@Table(name = "class_group")
@Getter
@Setter
public class ClassGroup extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "school_id", nullable = false)
    private UUID schoolId;

    @Column(name = "academic_year_id", nullable = false)
    private UUID academicYearId;

    @Column(name = "grade_id", nullable = false)
    private UUID gradeId;

    @Column(name = "name", nullable = false, length = 40)
    private String name;

    /** The combination an A-Level or TVET class follows; null at the other levels. */
    @Column(name = "combination_id")
    private UUID combinationId;
}
