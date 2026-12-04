package rw.cimis.admin.dto;

import java.util.List;

/** A syllabus with its units, their topics and the topics' outcomes, in teaching order. */
public record SyllabusTreeDto(SyllabusDto syllabus, List<UnitNode> units) {

    public record UnitNode(UnitDto unit, List<TopicNode> topics) {
    }

    public record TopicNode(TopicDto topic, List<OutcomeDto> outcomes) {
    }
}
