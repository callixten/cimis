package rw.cimis.curriculum.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** A unit of a syllabus. */
@Entity
@Table(name = "curriculum_unit")
@Getter
@Setter
public class CurriculumUnit extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "syllabus_id", nullable = false)
    private UUID syllabusId;

    @Column(name = "unit_no", nullable = false)
    private Short unitNo;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "key_competence", length = 500)
    private String keyCompetence;
}
