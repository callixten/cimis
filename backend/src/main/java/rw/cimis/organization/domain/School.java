package rw.cimis.organization.domain;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/**
 * A school. District is reached through its sector. Code, name and sector are set by an
 * administrator; the profile fields below are kept by the school's Head Teacher.
 */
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

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "po_box", length = 40)
    private String poBox;

    @Column(name = "motto", length = 200)
    private String motto;

    @Enumerated(EnumType.STRING)
    @Column(name = "ownership", length = 24)
    private ESchoolOwnership ownership;

    /** The education levels the school offers (school_level), kept by the Head Teacher. */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "school_level", joinColumns = @JoinColumn(name = "school_id"))
    @Column(name = "level_id", nullable = false)
    private Set<UUID> levelIds = new HashSet<>();
}
