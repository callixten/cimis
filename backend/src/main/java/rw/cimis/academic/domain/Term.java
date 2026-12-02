package rw.cimis.academic.domain;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** One of the three terms of an academic year. */
@Entity
@Table(name = "term")
@Getter
@Setter
public class Term extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "academic_year_id", nullable = false)
    private UUID academicYearId;

    @Column(name = "term_no", nullable = false)
    private Short termNo;

    @Column(name = "name", nullable = false, length = 40)
    private String name;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;
}
