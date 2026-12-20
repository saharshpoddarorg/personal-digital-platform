package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessOperation;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessReason;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.StudyResult;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.Set;
import java.util.function.BooleanSupplier;

/** One invocation's workflow and its independent permission to use cached source content. */
public final class StudySource
{

    @NotNull private final RecapWorkflow workflow;
    @NotNull private final BooleanSupplier accessAllowed;
    @NotNull private final Optional<EnhancementTarget> target;

    public StudySource(@NotNull RecapWorkflow workflow, @NotNull BooleanSupplier accessAllowed)
    {
        this(workflow, accessAllowed, Optional.empty());
    }

    public StudySource(
            @NotNull RecapWorkflow workflow,
            @NotNull BooleanSupplier accessAllowed,
            @NotNull Optional<EnhancementTarget> target)
    {
        this.workflow = workflow;
        this.accessAllowed = accessAllowed;
        this.target = target;
    }

    @NotNull
    public Optional<EnhancementTarget> enhancementTarget()
    {
        return target;
    }

    @NotNull
    public Set<@NotNull ExecutionMode> availableModes()
    {
        return workflow.availableModes();
    }

    /** Check before using cached data even when no new lookup is needed. */
    public void requireAccess() throws NoteAccessFailure
    {
        if (!accessAllowed.getAsBoolean()) {
            throw new NoteAccessFailure(
                    NoteAccessOperation.CHECK_ACCESS,
                    "recap source",
                    NoteAccessReason.ACCESS_DENIED,
                    new SecurityException());
        }
    }

    @NotNull
    public StudyResult prepareForStudy(@NotNull RecapRequest request, @NotNull ExecutionMode mode) throws NoteAccessFailure
    {
        requireAccess();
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
