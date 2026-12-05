package rw.cimis.school.dto;

import java.util.List;
import java.util.UUID;

/**
 * The national catalogue grouped by level, then pathway, with what the caller's school offers.
 * {@code schoolOffersLevel} mirrors the "levels offered" ticks of the school profile.
 * Only levels with combinations appear.
 */
public record SchoolCombinationsDto(List<LevelGroup> levels) {

    public record LevelGroup(UUID levelId, String name, boolean schoolOffersLevel,
            List<PathwayGroup> pathways) {
    }

    public record PathwayGroup(UUID id, String code, String name, List<CombinationItem> combinations) {
    }

    /** {@code classes}: the school's active classes following it, which block removing it. */
    public record CombinationItem(UUID id, String code, String name, boolean offered, long classes) {
    }
}
