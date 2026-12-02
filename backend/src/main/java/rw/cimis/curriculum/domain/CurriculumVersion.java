package rw.cimis.curriculum.domain;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** An official curriculum release (e.g. CBC 2015, revised 2025). */
@Entity
@Table(name = "curriculum_version")
@Getter
@Setter
public class CurriculumVersion extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "code", nullable = false, length = 24)
    private String code;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 24)
    private ECurriculumStatus status;
}
