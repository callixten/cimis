package rw.cimis.organization.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** A school. District is reached through its sector. */
@Entity
@Table(name = "school")
@Getter
@Setter
public class School extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "sector_id", nullable = false)
    private UUID sectorId;

    @Column(name = "code", nullable = false, length = 16)
    private String code;

    @Column(name = "name", nullable = false, length = 150)
    private String name;
}
