package io.github.saharshpoddarorg.personaldigitalplatform.recap.result;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteMatch;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/** Keep each displayed number tied to its original reference until the next search. */
public record SearchResults(@NotNull List<@NotNull NoteMatch> matches) implements RecapResult
{

    public SearchResults
    {
        matches = List.copyOf(matches);
    }
}
