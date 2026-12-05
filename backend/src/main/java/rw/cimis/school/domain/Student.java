package rw.cimis.school.domain;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** A learner on a school's roster. Students do not sign in. */
@Entity
@Table(name = "student")
@Getter
@Setter
public class Student extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "school_id", nullable = false)
    private UUID schoolId;

    @Column(name = "student_code", nullable = false, length = 20)
    private String studentCode;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    /** "M" or "F" (ck_student_sex). */
    @Column(name = "sex", nullable = false, length = 1)
    private String sex;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "guardian_phone", length = 20)
    private String guardianPhone;
}
