package rw.cimis.academic.domain;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** A school year, e.g. "2026/2027". */
@Entity
@Table(name = "academic_year")
@Getter
@Setter
public class AcademicYear extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "name", nullable = false, length = 20)
    private String name;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    /** PLANNED until an administrator opens it; only CURRENT and CLOSED years can be selected. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 24)
    private EYearStatus status = EYearStatus.PLANNED;

    public boolean isSelectable() {
        return isActive() && status != EYearStatus.PLANNED;
    }
}
