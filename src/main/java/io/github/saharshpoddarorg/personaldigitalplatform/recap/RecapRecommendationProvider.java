package io.github.saharshpoddarorg.personaldigitalplatform.recap;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapReader.RecapNote;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** A deterministic next step for the displayed recap. The caller controls timing and execution. */
public final class RecapRecommendationProvider
{

    public enum Action
    {

        EXPLAIN_IN_OWN_WORDS
    }

    public record Suggestion(@NotNull Action action, @NotNull String reason)
    {
    }

    @NotNull
    public Optional<Suggestion> recommend(@NotNull RecapNote note, boolean hasDraft)
    {
        if (hasDraft ||
                note.authoredRecap()
                        .filter(text -> !text.isBlank())
                        .isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(
                new Suggestion(
                        Action.EXPLAIN_IN_OWN_WORDS,
                        "You can compare your explanation with the authored recap."));
    }
}
