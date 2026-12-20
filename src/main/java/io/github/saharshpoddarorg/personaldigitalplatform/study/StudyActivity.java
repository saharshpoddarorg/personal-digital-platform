package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** Explicit requests independent of input syntax, presentation and execution mode. */
public sealed interface StudyActivity
{

    record Lookup(@NotNull RecapRequest request) implements StudyActivity
    {
    }

    /** Empty addition reopens this session's draft. */
    record Enhance(@NotNull Optional<String> addition) implements StudyActivity
    {
    }

    record EditEnhancement(@NotNull String addition) implements StudyActivity
    {
    }

    enum Decision
    {

        REVIEW,
        APPROVE,
        REJECT,
        APPLY
    }

    record ReviewEnhancement(@NotNull Decision decision, @NotNull String id) implements StudyActivity
    {
    }

    record Answer(@NotNull String text) implements StudyActivity
    {
    }

    enum Revision implements StudyActivity
    {

        START,
        REVEAL,
        NEXT,
        SKIP,
        REVISIT_NOTE,
        RESUME
    }

    record SwitchSession(int number) implements StudyActivity
    {
    }

    record ResumeRevision(int number) implements StudyActivity
    {
    }

    enum Navigation implements StudyActivity
    {

        BACK,
        NEW_SESSION
    }
}
