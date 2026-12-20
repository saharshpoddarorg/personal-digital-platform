package io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search;

import org.jetbrains.annotations.NotNull;

/** A source operation failed during search or lookup. Missing notes are normal results. */
public final class NoteAccessFailure extends Exception
{

    private static final long serialVersionUID = 1L;

    private final NoteAccessReason reason;
    private final NoteAccessOperation operation;
    private final String source;

    /** For unclassified failures. Adapters must signal known denial explicitly with NoteAccessReason.ACCESS_DENIED. */
    public NoteAccessFailure(@NotNull NoteAccessOperation operation, @NotNull String source, @NotNull Throwable cause)
    {
        this(operation, source, NoteAccessReason.OTHER, cause);
    }

    public NoteAccessFailure(
        @NotNull NoteAccessOperation operation,
        @NotNull String source,
        @NotNull NoteAccessReason reason,
        @NotNull Throwable cause)
    {
        super(operation + ": " + source, cause);
        this.reason = reason;
        this.operation = operation;
        this.source = source;
    }

    public boolean isAccessDenied()
    {
        return reason == NoteAccessReason.ACCESS_DENIED;
    }

    @NotNull
    public NoteAccessOperation operation()
    {
        return operation;
    }

    @NotNull
    public String source()
    {
        return source;
    }
}
