package rw.cimis.curriculum.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** A combination (or TVET trade) under one pathway, e.g. MPC. Set by administrators. */
@Entity
@Table(name = "combination")
@Getter
@Setter
public class Combination extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "pathway_id", nullable = false)
    private UUID pathwayId;

    @Column(name = "code", nullable = false, length = 16)
    private String code;

    @Column(name = "name", nullable = false, length = 150)
    private String name;
}
