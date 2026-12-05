package rw.cimis.school.dto;

import java.util.List;
import java.util.UUID;

/** Everything the school screens' pickers need, in one call. */
public record SchoolLookupsDto(UUID currentYearId, List<Option> years, List<LevelOption> levels,
        List<GradeOption> grades, List<Option> teachers, List<CombinationOption> combinations) {

    public record Option(UUID id, String code, String name) {
    }

    /** An active education level, in display order. */
    public record LevelOption(UUID id, String code, String name, boolean hasCombinations) {
    }

    public record GradeOption(UUID id, String code, String name, UUID levelId) {
    }

    /** A combination the school offers, for the class form. */
    public record CombinationOption(UUID id, String code, String name, String pathwayName, UUID levelId) {
    }
}
