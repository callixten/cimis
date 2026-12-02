package rw.cimis.progress.domain;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** A dated copy of an assignment's progress, for trend charts. Never read as the current figure. */
@Entity
@Table(name = "progress_snapshot")
@Getter
@Setter
public class ProgressSnapshot extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "assignment_id", nullable = false)
    private UUID assignmentId;

    @Column(name = "term_id", nullable = false)
    private UUID termId;

    @Column(name = "taken_on", nullable = false)
    private LocalDate takenOn;

    @Column(name = "planned_periods", nullable = false)
    private Integer plannedPeriods;

    @Column(name = "completed_periods", nullable = false)
    private Integer completedPeriods;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 24)
    private EProgressStatus status;
}
