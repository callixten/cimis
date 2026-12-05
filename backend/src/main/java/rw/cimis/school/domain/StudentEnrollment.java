package rw.cimis.school.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** A student's class in one academic year. A move archives this row and adds a new one. */
@Entity
@Table(name = "student_enrollment")
@Getter
@Setter
public class StudentEnrollment extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "student_id", nullable = false)
    private UUID studentId;

    @Column(name = "class_group_id", nullable = false)
    private UUID classGroupId;

    @Column(name = "academic_year_id", nullable = false)
    private UUID academicYearId;
}
