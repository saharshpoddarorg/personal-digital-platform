package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.StudyResult;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import org.jetbrains.annotations.NotNull;

import java.util.function.BooleanSupplier;

/** One invocation's workflow and its independent permission to use cached source content. */
record RecapCliSource(@NotNull RecapWorkflow workflow, @NotNull BooleanSupplier accessAllowed)
{

    void requireAccess() throws NoteAccessFailure
    {
        if (!accessAllowed.getAsBoolean()) {
            throw new NoteAccessFailure(NoteAccessFailure.Operation.CHECK_ACCESS, "recap source",
                    NoteAccessFailure.Reason.ACCESS_DENIED, new SecurityException());
        }
    }

    @NotNull
    StudyResult prepareForStudy(@NotNull RecapRequest request, @NotNull ExecutionMode mode) throws NoteAccessFailure
    {
        // A lookup may block. Recheck before displaying a result or a recoverable diagnostic.
        StudyResult result;
        try {
            result = workflow.prepareForStudy(request, mode);
        }
        catch (NoteAccessFailure failure) {
            requireAccess();
            throw failure;
        }
        requireAccess();
        return result;
    }
}
