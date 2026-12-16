package io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search;

import org.jetbrains.annotations.NotNull;

/** A source operation failed during search or lookup. Missing notes are normal results. */
public final class NoteAccessFailure extends Exception
{

    private static final long serialVersionUID = 1L;

    public enum Operation
    {
        LIST_NOTES,
        READ_NOTE
    }

    private final Operation operation;
    private final String source;

    public NoteAccessFailure(@NotNull Operation operation, @NotNull String source, @NotNull Throwable cause)
    {
        super(operation + ": " + source, cause);
        this.operation = operation;
        this.source = source;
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
