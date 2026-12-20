package io.github.saharshpoddarorg.personaldigitalplatform.recap.note;

import io.github.saharshpoddarorg.personaldigitalplatform.text.TextChecks;
import org.jetbrains.annotations.NotNull;

/** One authored self-check. Guidance is for comparison, never a free-text grading key. */
public record RevisionQuestion(@NotNull String prompt, @NotNull String guidance)
{

    public RevisionQuestion
    {
        TextChecks.requireNonBlank(prompt, "Question prompt cannot be blank");
        TextChecks.requireNonBlank(guidance, "Question guidance cannot be blank");
    }
}
