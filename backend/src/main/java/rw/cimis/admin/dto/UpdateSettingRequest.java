package rw.cimis.admin.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateSettingRequest(@NotBlank(message = "Enter a value") String value) {
}
