package rw.cimis.document.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.common.dto.PageResponseDto;
import rw.cimis.common.util.PageRequestUtils;
import rw.cimis.document.domain.EDocumentStatus;
import rw.cimis.document.domain.EDocumentType;
import rw.cimis.document.dto.DocumentDto;
import rw.cimis.document.repository.PedagogicalDocumentRepository;
import rw.cimis.security.model.CurrentUserContext;

/**
 * My Documents. Listing only in this skeleton.
 *
 * <p>Next: the Document Generation Engine - build a scheme of work / lesson plan from the
 * syllabus topics and the teacher's assignment, render DOCX (Apache POI) and PDF (openhtmltopdf,
 * already on the classpath), store the file and keep its key in {@code storage_key}.
 */
@Service
@RequiredArgsConstructor
public class DocumentService {

    private final PedagogicalDocumentRepository documentRepository;

    @Transactional(readOnly = true)
    public PageResponseDto<DocumentDto> mine(final CurrentUserContext caller, final EDocumentType type,
            final int page, final int size) {
        return PageResponseDto.from(documentRepository.findForOwner(caller.userId(),
                type == null ? null : type.name(), PageRequestUtils.unsortedClamped(page, size)), v -> {
                    final EDocumentType docType = EDocumentType.valueOf(v.getDocType());
                    return new DocumentDto(v.getId(), docType, docType.getLabel(), v.getTitle(),
                            EDocumentStatus.valueOf(v.getStatus()), v.getUpdatedAt(), v.getSubjectName(),
                            v.getClassGroupName());
                });
    }
}
