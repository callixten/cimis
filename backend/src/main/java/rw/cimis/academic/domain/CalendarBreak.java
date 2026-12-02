package rw.cimis.academic.domain;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** Days inside a term with no teaching (mid-term break, holiday, exam week). */
@Entity
@Table(name = "calendar_break")
@Getter
@Setter
public class CalendarBreak extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "term_id", nullable = false)
    private UUID termId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;
}
