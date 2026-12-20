package io.github.saharshpoddarorg.personaldigitalplatform.recap.request;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch;
import org.jetbrains.annotations.NotNull;

public record SearchNotes(@NotNull String topic) implements RecapRequest
{

    public SearchNotes
    {
        NoteSearch.validateTopic(topic);
    }
}
