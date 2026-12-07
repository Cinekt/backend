package com.jacobo.cinekt.catalog.domain.model.valueobjects;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

import com.jacobo.cinekt.shared.domain.model.exceptions.InvalidRequestException;

public record Slug(String value) {

    public static final int MAX_LENGTH = 160;

    private static final Set<String> RESERVED_VALUES = Set.of("upcoming");

    private static final Pattern NORMALIZED = Pattern.compile("^[a-z0-9]+(-[a-z0-9]+)*$");
    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}+");
    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^a-z0-9]+");
    private static final Pattern SURROUNDING_HYPHENS = Pattern.compile("^-+|-+$");

    public Slug {
        if (value == null || value.length() > MAX_LENGTH || !NORMALIZED.matcher(value).matches()) {
            throw new IllegalArgumentException("A slug must be lowercase alphanumeric words joined by single hyphens,"
                    + " at most " + MAX_LENGTH + " characters long, but was: " + value);
        }
    }

    public static Slug from(String title) {
        if (title == null || title.isBlank()) {
            throw new InvalidRequestException("A title is required to derive a public URL");
        }
        var withoutDiacritics = DIACRITICS.matcher(Normalizer.normalize(title, Normalizer.Form.NFD)).replaceAll("");
        var hyphenated = NON_ALPHANUMERIC.matcher(withoutDiacritics.toLowerCase(Locale.ROOT)).replaceAll("-");
        var normalized = trimHyphens(hyphenated);
        if (normalized.isEmpty()) {
            throw new InvalidRequestException("The title does not contain any character usable in a public URL");
        }
        return new Slug(shortenTo(normalized, MAX_LENGTH));
    }

    public Slug withSuffix(String suffix) {
        if (suffix == null || suffix.isBlank()) {
            throw new IllegalArgumentException("A slug suffix cannot be empty");
        }
        var room = MAX_LENGTH - suffix.length() - 1;
        if (room < 1) {
            throw new IllegalArgumentException(
                    "The suffix " + suffix + " leaves no room for a slug of at most " + MAX_LENGTH + " characters");
        }
        return new Slug(shortenTo(this.value, room) + "-" + suffix);
    }

    public boolean isReserved() {
        return RESERVED_VALUES.contains(this.value);
    }

    private static String shortenTo(String slug, int length) {
        return slug.length() <= length ? slug : trimHyphens(slug.substring(0, length));
    }

    private static String trimHyphens(String slug) {
        return SURROUNDING_HYPHENS.matcher(slug).replaceAll("");
    }
}
