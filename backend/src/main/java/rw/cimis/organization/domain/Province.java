package rw.cimis.organization.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** One of Rwanda's five provinces (the City of Kigali counts as one). Reference data, from V3. */
@Entity
@Table(name = "province")
@Getter
@Setter
public class Province extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "code", nullable = false, length = 16)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;
}
