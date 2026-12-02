package rw.cimis.organization.domain;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** One of Rwanda's 30 districts. */
@Entity
@Table(name = "district")
@Getter
@Setter
public class District extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "code", nullable = false, length = 16)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "province", nullable = false, length = 50)
    private String province;
}
