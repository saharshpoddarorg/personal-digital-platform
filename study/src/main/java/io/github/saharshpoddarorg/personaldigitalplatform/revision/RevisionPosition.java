package io.github.saharshpoddarorg.personaldigitalplatform.revision;

import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** Only an open question can be suspended. The caller must verify its source version. */
public record RevisionPosition(int number, boolean revealed, @NotNull Optional<String> response)
{

    public RevisionPosition
    {
        response.ifPresent(GuidedRevision::validateResponse);
        if (number < 1 || number > GuidedRevision.MAX_QUESTIONS || (!revealed && response.isPresent())) {
            throw new IllegalArgumentException("Invalid revision position");
        }
    }
}
