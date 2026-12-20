package io.github.saharshpoddarorg.personaldigitalplatform.recap.recommendation;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RecapNote;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** A deterministic next step for the displayed recap. The caller controls timing and execution. */
public final class RecapRecommendationProvider
{

    @NotNull
    public Optional<RecapSuggestion> recommend(@NotNull RecapNote note, boolean hasDraft)
    {
        if (hasDraft ||
                note.authoredRecap()
                        .filter(text -> !text.isBlank())
                        .isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(
                new RecapSuggestion(
                        RecommendationAction.EXPLAIN_IN_OWN_WORDS,
                        "You can compare your explanation with the authored recap."));
    }
}
