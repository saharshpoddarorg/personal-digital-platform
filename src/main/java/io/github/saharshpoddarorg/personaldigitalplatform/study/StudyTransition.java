package io.github.saharshpoddarorg.personaldigitalplatform.study;

import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** The client can render a transition without holding a mutable exercise or navigation stack. */
public sealed interface StudyTransition
{

    record Lookup(@NotNull RecapView view) implements StudyTransition
    {
    }

    record Revision(@NotNull SessionRevision.Result result, @NotNull Optional<StudyView> view)
            implements StudyTransition
    {
    }

    record Focus(int sessionNumber, @NotNull Optional<StudyView> view) implements StudyTransition
    {
    }

    record UnavailableSession(int number) implements StudyTransition
    {
    }

    record Review(@NotNull ReviewResult result, @NotNull StudyView.Enhancement preview) implements StudyTransition
    {
    }

    enum ReviewResult
    {

        UPDATED,
        WRONG_VERSION,
        WRONG_STAGE,
        SOURCE_CHANGED,
        UNAVAILABLE,
        COPY_FAILED,
        CLEANUP_WARNING
    }

    enum Rejected implements StudyTransition
    {

        MODE_UNAVAILABLE,
        NOTE_MISSING,
        NO_REVISION,
        NOTE_REQUIRED,
        DRAFT_EXISTS,
        DRAFT_REQUIRED,
        ENHANCEMENT_REQUIRED
    }
}
