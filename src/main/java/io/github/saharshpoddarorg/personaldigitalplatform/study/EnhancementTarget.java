package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;

/** An optional ability to prepare and publish a separate copy without replacing the source. */
public interface EnhancementTarget
{

    enum Result
    {

        PUBLISHED,
        CLEANUP_WARNING,
        CONFLICT
    }

    @NotNull
    String version(@NotNull ExplorationSession.Draft draft) throws IOException, NoteAccessFailure;

    @NotNull
    Result publish(@NotNull ExplorationSession.Draft draft, @NotNull StudySource source)
            throws IOException, NoteAccessFailure;
}
