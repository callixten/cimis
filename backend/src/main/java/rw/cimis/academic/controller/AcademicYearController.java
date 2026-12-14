package rw.cimis.academic.controller;

import java.util.EnumSet;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.EYearStatus;
import rw.cimis.academic.repository.AcademicYearRepository;
import rw.cimis.admin.dto.AcademicYearDto;
import rw.cimis.admin.mapper.AcademicMapper;
import rw.cimis.common.domain.EEntityState;

/**
 * The years the header's year switch offers: the current one and earlier, closed ones, newest
 * first. Planned years are left out: users go back in time, never ahead. Every role (route table).
 */
@RestController
@RequestMapping("/api/v1/academic-years")
@RequiredArgsConstructor
public class AcademicYearController {

    private final AcademicYearRepository yearRepository;

    /** Bounded by construction: one row per academic year. */
    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<List<AcademicYearDto>> selectable() {
        return ResponseEntity.ok(yearRepository
                .findByStatusInAndStateOrderByStartDateDesc(EnumSet.of(EYearStatus.CURRENT, EYearStatus.CLOSED),
                        EEntityState.ACTIVE)
                .stream().map(AcademicMapper::toDto).toList());
    }
}
