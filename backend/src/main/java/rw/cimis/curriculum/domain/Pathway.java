package rw.cimis.curriculum.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** A route through one education level, e.g. General Education or TVET. Set by administrators. */
@Entity
@Table(name = "pathway")
@Getter
@Setter
public class Pathway extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "code", nullable = false, length = 16)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "level_id", nullable = false)
    private UUID levelId;

    @Column(name = "sort_order", nullable = false)
    private Short sortOrder;
}
