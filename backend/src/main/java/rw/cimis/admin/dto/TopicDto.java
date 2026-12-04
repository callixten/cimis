package rw.cimis.admin.dto;

import java.util.UUID;

public record TopicDto(UUID id, UUID unitId, Short topicNo, String title, Short plannedPeriods,
        Short plannedTermNo, boolean active) {
}
