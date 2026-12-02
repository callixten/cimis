package rw.cimis.planning.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** A term plan for one assignment (Planning Engine). */
@Entity
@Table(name = "scheme_of_work")
@Getter
@Setter
public class SchemeOfWork extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "assignment_id", nullable = false)
    private UUID assignmentId;

    @Column(name = "term_id", nullable = false)
    private UUID termId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 24)
    private EPlanStatus status;
}
