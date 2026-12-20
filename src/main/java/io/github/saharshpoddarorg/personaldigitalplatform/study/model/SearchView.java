package io.github.saharshpoddarorg.personaldigitalplatform.study.model;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.SearchResults;
import org.jetbrains.annotations.NotNull;

public record SearchView(@NotNull SearchNotes request, @NotNull SearchResults result) implements RecapView
{
}
