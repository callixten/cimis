package rw.cimis.school.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** One staff member on a school's roster for one academic year. Leaving archives this row. */
@Entity
@Table(name = "school_staff_year")
@Getter
@Setter
public class SchoolStaffYear extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "school_id", nullable = false)
    private UUID schoolId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "academic_year_id", nullable = false)
    private UUID academicYearId;
}
