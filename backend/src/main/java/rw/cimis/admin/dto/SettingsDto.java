package rw.cimis.admin.dto;

import java.util.List;

public record SettingsDto(List<SettingDto> settings, RuntimeInfoDto runtime) {
}
