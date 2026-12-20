package io.github.saharshpoddarorg.personaldigitalplatform.workflow;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import org.jetbrains.annotations.NotNull;

/** One explicit operation per call. The caller controls when to continue. */
@FunctionalInterface
public interface WorkflowEngine<REQUEST, RESULT>
{

    @NotNull
    RESULT execute(@NotNull REQUEST request) throws NoteAccessFailure;
}
