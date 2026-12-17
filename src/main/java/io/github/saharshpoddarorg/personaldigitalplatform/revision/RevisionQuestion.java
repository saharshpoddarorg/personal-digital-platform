package io.github.saharshpoddarorg.personaldigitalplatform.revision;

import org.jetbrains.annotations.NotNull;

/** One authored self-check. Guidance is for comparison, never a free-text grading key. */
public record RevisionQuestion(@NotNull String prompt, @NotNull String guidance)
{

    public RevisionQuestion
    {
        if (prompt.isBlank() || guidance.isBlank()) {
            throw new IllegalArgumentException("Both prompt and guidance are required");
        }
    }
}
