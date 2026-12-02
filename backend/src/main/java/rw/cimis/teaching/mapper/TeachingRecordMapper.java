package rw.cimis.teaching.mapper;

import rw.cimis.teaching.domain.ETeachingRecordStatus;
import rw.cimis.teaching.dto.TeachingRecordDto;
import rw.cimis.teaching.repository.TeachingRecordRepository.RecordView;

public final class TeachingRecordMapper {

    private TeachingRecordMapper() {
        throw new UnsupportedOperationException("This class should never be instantiated");
    }

    public static TeachingRecordDto toDto(final RecordView v) {
        return new TeachingRecordDto(v.getId(), v.getAssignmentId(), v.getTaughtOn(), v.getPeriods(),
                v.getContentCovered(), v.getRemarks(), ETeachingRecordStatus.valueOf(v.getStatus()),
                v.getRejectionReason(), v.getSubmittedAt(), v.getReviewedAt(), v.getTeacherName(),
                v.getReviewerName(), v.getClassGroupName(), v.getGradeName(), v.getSubjectName(),
                v.getUnitNo(), v.getTopicNo(), v.getTopicTitle());
    }
}
