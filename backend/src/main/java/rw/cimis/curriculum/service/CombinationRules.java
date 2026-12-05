package rw.cimis.curriculum.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.EducationLevel;
import rw.cimis.academic.domain.Grade;
import rw.cimis.academic.repository.EducationLevelRepository;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.curriculum.domain.Combination;
import rw.cimis.curriculum.domain.Pathway;
import rw.cimis.curriculum.repository.CombinationRepository;
import rw.cimis.curriculum.repository.PathwayRepository;

/**
 * Whether a combination fits a grade: only grades at a level with combinations have them, and
 * the combination's pathway must be at the grade's level. Shared by syllabi and classes.
 */
@Service
@RequiredArgsConstructor
public class CombinationRules {

    private final CombinationRepository combinationRepository;
    private final PathwayRepository pathwayRepository;
    private final EducationLevelRepository levelRepository;

    /** The grade's level. */
    @Transactional(readOnly = true)
    public EducationLevel levelOf(final Grade grade) {
        return levelRepository.findById(grade.getLevelId()).orElseThrow();
    }

    /** Null is always allowed here (a common syllabus); classes add their own "required" rule. */
    @Transactional(readOnly = true)
    public Combination requireFits(final UUID combinationId, final Grade grade) {
        if (combinationId == null) {
            return null;
        }
        final EducationLevel level = levelOf(grade);
        if (!level.usesCombinations()) {
            throw new BusinessRuleException(level.getName() + " grades have no combinations. Leave the "
                    + "combination empty.");
        }
        final Combination combination = combinationRepository.findById(combinationId)
                .filter(Combination::isActive)
                .orElseThrow(() -> new BusinessRuleException("That combination does not exist or has been retired."));
        final Pathway pathway = pathwayRepository.findById(combination.getPathwayId()).orElseThrow();
        if (!pathway.getLevelId().equals(level.getId())) {
            final String other = levelRepository.findById(pathway.getLevelId()).map(EducationLevel::getName)
                    .orElse("another level's");
            throw new BusinessRuleException(combination.getCode() + " is a " + other + " combination, so it cannot "
                    + "be used for " + grade.getCode() + " (" + level.getName() + ").");
        }
        return combination;
    }
}
