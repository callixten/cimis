package rw.cimis.planning.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** A lesson placed in a week of a scheme of work. */
@Entity
@Table(name = "planned_lesson")
@Getter
@Setter
public class PlannedLesson extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "scheme_of_work_id", nullable = false)
    private UUID schemeOfWorkId;

    @Column(name = "topic_id", nullable = false)
    private UUID topicId;

    @Column(name = "week_no", nullable = false)
    private Short weekNo;

    @Column(name = "periods", nullable = false)
    private Short periods;

    @Column(name = "title", nullable = false, length = 200)
    private String title;
}
