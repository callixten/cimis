package rw.cimis.organization.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** A sector within a district. */
@Entity
@Table(name = "sector")
@Getter
@Setter
public class Sector extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "district_id", nullable = false)
    private UUID districtId;

    @Column(name = "code", nullable = false, length = 16)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;
}
