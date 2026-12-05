package rw.cimis.school.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** A school's logo, kept in the database until the system has file storage. At most 512 KB. */
@Entity
@Table(name = "school_logo")
@Getter
@Setter
public class SchoolLogo {

    @Id
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;

    @Column(name = "content_type", nullable = false, length = 24)
    private String contentType;

    @Column(name = "size_bytes", nullable = false)
    private Integer sizeBytes;

    @Column(name = "data", nullable = false)
    private byte[] data;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Column(name = "updated_by")
    private UUID updatedBy;
}
