package io.github.saharshpoddarorg.personaldigitalplatform.study;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.UUID;

/** A user-visible decision bound to one exact source and proposed copy. */
public record EnhancementReview(@NotNull Status status, @NotNull String id, @NotNull String version)
{
    public enum Status
    {
        REVIEWED, APPROVED, REJECTED, APPLIED
    }

    public EnhancementReview
    {
        Objects.requireNonNull(status);
        if (!id.matches("[0-9a-f]{16}") || !version.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Invalid review identity");
        }
    }

    static EnhancementReview start(String version)
    {
        String id = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        return new EnhancementReview(Status.REVIEWED, id, version);
    }

    EnhancementReview withStatus(Status next)
    {
        return new EnhancementReview(next, id, version);
    }
}
