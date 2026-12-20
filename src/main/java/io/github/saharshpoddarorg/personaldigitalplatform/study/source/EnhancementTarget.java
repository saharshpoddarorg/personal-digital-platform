package io.github.saharshpoddarorg.personaldigitalplatform.study.source;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionDraft;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;

/** An optional ability to prepare and publish a separate copy without replacing the source. */
public interface EnhancementTarget
{

    @NotNull
    String version(@NotNull SessionDraft draft) throws IOException, NoteAccessFailure;

    @NotNull
    EnhancementPublicationResult publish(@NotNull SessionDraft draft, @NotNull StudySource source)
            throws IOException, NoteAccessFailure;
}
