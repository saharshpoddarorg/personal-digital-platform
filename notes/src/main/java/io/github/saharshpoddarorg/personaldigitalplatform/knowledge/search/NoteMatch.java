package io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteReference;
import org.jetbrains.annotations.NotNull;

// sourceDescription is for display, not a value to parse into a file path.
public record NoteMatch(@NotNull NoteReference reference, @NotNull String title, @NotNull String sourceDescription)
{
}
