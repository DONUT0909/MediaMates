package model;

import java.util.List;

public final class MediaValidation {

    // Prevents instantiation of the validation utility class
    private MediaValidation() {
    }

    // Validates that a required text attribute is not null or blank
    public static String requireText(String value, String fieldName) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be null or blank.");
        }

        return value;
    }

    // Validates a required list and returns an immutable copy
    public static List<String> requireList(
            List<String> values, String fieldName) {

        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException(
                    fieldName + " must contain at least one value.");
        }

        for (String value : values) {
            requireText(value, fieldName);
        }

        return List.copyOf(values);
    }

    // Validates that a media ID matches its type and contains an identifier
    public static String requireMediaId(String mediaId, MediaType mediaType) {

        requireText(mediaId, "Media ID");

        if (mediaType == null) {
            throw new IllegalArgumentException(
                    "Media type cannot be null.");
        }

        String prefix = mediaType.name() + "_";

        if (!mediaId.startsWith(prefix)) {
            throw new IllegalArgumentException(
                    "Media ID does not match its media type.");
        }

        if (mediaId.substring(prefix.length()).isBlank()) {
            throw new IllegalArgumentException(
                    "Media ID must contain an identifier after its prefix.");
        }

        return mediaId;
    }

    // Validates that a required integer is greater than zero
    public static Integer requirePositive(
            Integer value, String fieldName) {

        if (value == null || value <= 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be greater than zero.");
        }

        return value;
    }

    // Validates an optional integer when a value is provided
    public static Integer optionalPositive(
            Integer value, String fieldName) {

        if (value == null) {
            return null;
        }

        return requirePositive(value, fieldName);
    }

    // Validates that a required release year is within a valid range
    public static Integer requireYear(Integer year) {

        if (year == null || year < 1 || year > 9999) {
            throw new IllegalArgumentException(
                    "Release year must be between 1 and 9999.");
        }

        return year;
    }

    // Validates an optional release year when provided
    public static Integer optionalYear(Integer year) {

        if (year == null) {
            return null;
        }

        return requireYear(year);
    }
}