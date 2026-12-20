package io.github.saharshpoddarorg.personaldigitalplatform.recap.request;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import org.jetbrains.annotations.NotNull;

public record SelectNote(@NotNull NoteReference reference) implements RecapRequest
{
}
