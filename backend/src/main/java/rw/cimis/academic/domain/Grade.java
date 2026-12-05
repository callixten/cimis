package rw.cimis.academic.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** P1..P6, S1..S6, or any grade an administrator adds; belongs to one education level. */
@Entity
@Table(name = "grade")
@Getter
@Setter
public class Grade extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "code", nullable = false, length = 8)
    private String code;

    @Column(name = "name", nullable = false, length = 40)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "level_band", nullable = false, length = 24)
    private ELevelBand levelBand;

    @Column(name = "sort_order", nullable = false)
    private Short sortOrder;

    @Column(name = "level_id", nullable = false)
    private UUID levelId;
}
