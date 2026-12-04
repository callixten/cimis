package rw.cimis.organization.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** One of Rwanda's 30 districts, in its province. */
@Entity
@Table(name = "district")
@Getter
@Setter
public class District extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "province_id", nullable = false)
    private UUID provinceId;

    @Column(name = "code", nullable = false, length = 16)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;
}
