package rw.cimis.curriculum.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** A topic within a unit. {@code plannedPeriods} is the denominator of every completion figure. */
@Entity
@Table(name = "topic")
@Getter
@Setter
public class Topic extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "unit_id", nullable = false)
    private UUID unitId;

    @Column(name = "topic_no", nullable = false)
    private Short topicNo;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "planned_periods", nullable = false)
    private Short plannedPeriods;

    @Column(name = "planned_term_no", nullable = false)
    private Short plannedTermNo;
}
