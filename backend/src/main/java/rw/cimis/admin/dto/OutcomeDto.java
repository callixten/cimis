package rw.cimis.admin.dto;

import java.util.UUID;

import rw.cimis.curriculum.domain.EOutcomeKind;

public record OutcomeDto(UUID id, UUID topicId, Short seqNo, EOutcomeKind kind, String description,
        boolean active) {
}
