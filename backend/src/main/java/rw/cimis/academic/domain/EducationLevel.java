package rw.cimis.academic.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/**
 * An education level (Nursery, Primary, O-Level, A-Level, TVET...), maintained by administrators.
 * Grades and pathways belong to one; a school offers some. When {@code hasCombinations} is set,
 * every class at this level follows one combination (or trade).
 */
@Entity
@Table(name = "education_level")
@Getter
@Setter
public class EducationLevel extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "code", nullable = false, length = 16)
    private String code;

    @Column(name = "name", nullable = false, length = 60)
    private String name;

    @Column(name = "sort_order", nullable = false)
    private Short sortOrder;

    @Column(name = "has_combinations", nullable = false)
    private Boolean hasCombinations = Boolean.FALSE;

    public boolean usesCombinations() {
        return Boolean.TRUE.equals(hasCombinations);
    }
}
