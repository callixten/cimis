package rw.cimis.assignment.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** Who teaches which syllabus to which class. One ACTIVE row per class and syllabus. */
@Entity
@Table(name = "teaching_assignment")
@Getter
@Setter
public class TeachingAssignment extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "teacher_user_id", nullable = false)
    private UUID teacherUserId;

    @Column(name = "class_group_id", nullable = false)
    private UUID classGroupId;

    @Column(name = "syllabus_id", nullable = false)
    private UUID syllabusId;
}
