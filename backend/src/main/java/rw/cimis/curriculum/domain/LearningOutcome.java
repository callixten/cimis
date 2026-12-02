package rw.cimis.curriculum.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** An expected learning outcome of a topic. */
@Entity
@Table(name = "learning_outcome")
@Getter
@Setter
public class LearningOutcome extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "topic_id", nullable = false)
    private UUID topicId;

    @Column(name = "seq_no", nullable = false)
    private Short seqNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false, length = 24)
    private EOutcomeKind kind;

    @Column(name = "description", nullable = false, length = 500)
    private String description;
}
