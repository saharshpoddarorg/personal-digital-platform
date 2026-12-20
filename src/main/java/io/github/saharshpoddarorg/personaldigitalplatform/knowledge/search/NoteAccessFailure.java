package io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search;

import org.jetbrains.annotations.NotNull;

/** A source operation failed during search or lookup. Missing notes are normal results. */
public final class NoteAccessFailure extends Exception
{

    private static final long serialVersionUID = 1L;

    public enum Operation
    {

        CHECK_ACCESS,
        LIST_NOTES,
        READ_NOTE
    }

    public enum Reason
    {

        ACCESS_DENIED,
        OTHER
    }

    private final Reason reason;
    private final Operation operation;
    private final String source;

    /** For unclassified failures. Adapters must signal known denial explicitly with Reason.ACCESS_DENIED. */
    public NoteAccessFailure(@NotNull Operation operation, @NotNull String source, @NotNull Throwable cause)
    {
        this(operation, source, Reason.OTHER, cause);
    }

    public NoteAccessFailure(
        @NotNull Operation operation,
        @NotNull String source,
        @NotNull Reason reason,
        @NotNull Throwable cause)
    {
        super(operation + ": " + source, cause);
        this.reason = reason;
        this.operation = operation;
        this.source = source;
    }

    public boolean isAccessDenied()
    {
        return reason == Reason.ACCESS_DENIED;
    }

    @NotNull
    public Operation operation()
    {
        return operation;
    }

    @NotNull
    public String source()
    {
        return source;
    }
}
