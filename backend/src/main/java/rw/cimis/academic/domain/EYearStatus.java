package rw.cimis.academic.domain;

/**
 * Where an academic year is in its life. Only CURRENT and CLOSED years can be selected; an
 * administrator prepares a PLANNED year and then opens it, which closes the previous one.
 */
public enum EYearStatus {
    PLANNED,
    CURRENT,
    CLOSED
}
