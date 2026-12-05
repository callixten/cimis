package rw.cimis.school.dto;

/** A stored logo, served back as the image it is. */
public record LogoImage(String contentType, byte[] data) {
}
