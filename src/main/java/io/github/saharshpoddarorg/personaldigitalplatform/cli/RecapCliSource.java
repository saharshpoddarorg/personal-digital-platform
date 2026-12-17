package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapResult;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.BooleanSupplier;

/** One invocation's workflow and its independent permission to use cached source content. */
record RecapCliSource(@NotNull RecapWorkflow workflow, @NotNull BooleanSupplier accessAllowed,
                      @NotNull Optional<LocalStudyFiles> saves)
{
    RecapCliSource(@NotNull RecapWorkflow workflow, @NotNull BooleanSupplier accessAllowed)
    {
        this(workflow, accessAllowed, Optional.empty());
    }


    void requireAccess() throws NoteAccessFailure
    {
        if (!accessAllowed.getAsBoolean()) {
            throw new NoteAccessFailure(NoteAccessFailure.Operation.CHECK_ACCESS, "recap source",
                    NoteAccessFailure.Reason.ACCESS_DENIED, new SecurityException());
        }
    }

    @NotNull
    RecapResult prepare(@NotNull RecapRequest request, @NotNull ExecutionMode mode) throws NoteAccessFailure
    {
        // A lookup may block. Recheck before displaying a result or a recoverable diagnostic.
        RecapResult result;
        try {
            result = workflow.prepare(request, mode);
        }
        catch (NoteAccessFailure failure) {
            requireAccess();
            throw failure;
        }
        requireAccess();
        return result;
    }
}
