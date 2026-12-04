package rw.cimis.admin.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Create or edit a district, sector or school (provinces are fixed reference data).
 *
 * @param parentId the province of a district, the district of a sector, the sector of a school
 */
public record OrgUnitRequest(
        @NotBlank(message = "Enter a code") @Size(max = 16, message = "Use at most 16 characters") String code,
        @NotBlank(message = "Enter a name") @Size(max = 150, message = "Use at most 150 characters") String name,
        UUID parentId) {
}
