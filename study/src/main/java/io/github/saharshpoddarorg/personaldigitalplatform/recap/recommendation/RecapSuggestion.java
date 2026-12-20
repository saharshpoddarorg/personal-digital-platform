package io.github.saharshpoddarorg.personaldigitalplatform.recap.recommendation;

import org.jetbrains.annotations.NotNull;

public record RecapSuggestion(@NotNull RecommendationAction action, @NotNull String reason)
{
}
