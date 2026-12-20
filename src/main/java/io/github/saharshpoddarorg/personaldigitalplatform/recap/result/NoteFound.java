package io.github.saharshpoddarorg.personaldigitalplatform.recap.result;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RecapNote;
import org.jetbrains.annotations.NotNull;

public record NoteFound(@NotNull RecapNote note) implements RecapResult
{
}
