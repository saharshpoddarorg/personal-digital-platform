package io.github.saharshpoddarorg.personaldigitalplatform.study;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

/** A user-visible decision bound to one exact source and proposed copy. */
public record EnhancementReview(@NotNull Status status, @NotNull String id, @NotNull String version)
{

    private static final int REVIEW_ID_LENGTH = 16;
    private static final int REVIEW_VERSION_LENGTH = 64;
    private static final String UUID_SEPARATOR = "-";
    private static final String UUID_SEPARATOR_REPLACEMENT = "";
    private static final Pattern REVIEW_ID_PATTERN = Pattern.compile("[0-9a-f]{" + REVIEW_ID_LENGTH + "}");
    private static final Pattern REVIEW_VERSION_PATTERN = Pattern.compile("[0-9a-f]{" + REVIEW_VERSION_LENGTH + "}");

    public enum Status
    {
        REVIEWED,
        APPROVED,
        REJECTED,
        APPLIED
    }

    public EnhancementReview
    {
        Objects.requireNonNull(status);
        if (!REVIEW_ID_PATTERN.matcher(id).matches() || !REVIEW_VERSION_PATTERN.matcher(version).matches()) {
            throw new IllegalArgumentException("Invalid review identity");
        }
    }

    public static @NotNull EnhancementReview start(String version)
    {
        String id =
                UUID.randomUUID()
                        .toString()
                        .replace(UUID_SEPARATOR, UUID_SEPARATOR_REPLACEMENT)
                        .substring(0, REVIEW_ID_LENGTH);
        return new EnhancementReview(Status.REVIEWED, id, version);
    }
    @NotNull
    public EnhancementReview withStatus(@NotNull Status next)
    {
        return new EnhancementReview(next, id, version);
    }
}
