package rw.cimis.school.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** A combination a school offers. Dropping it archives this row. */
@Entity
@Table(name = "school_combination")
@Getter
@Setter
public class SchoolCombination extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "school_id", nullable = false)
    private UUID schoolId;

    @Column(name = "combination_id", nullable = false)
    private UUID combinationId;
}
