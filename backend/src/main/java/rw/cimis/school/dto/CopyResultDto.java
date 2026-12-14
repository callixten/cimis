package rw.cimis.school.dto;

/**
 * What "Copy from last year" did: {@code copied} rows were brought into {@code toYear} from
 * {@code fromYear}; {@code skipped} were already there or can no longer be copied.
 */
public record CopyResultDto(String fromYear, String toYear, int copied, int skipped) {
}
