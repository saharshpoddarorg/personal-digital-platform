package io.github.saharshpoddarorg.personaldigitalplatform.recap.result;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import org.jetbrains.annotations.NotNull;

public record NoteNotFound(@NotNull NoteReference reference) implements RecapResult
{
}
