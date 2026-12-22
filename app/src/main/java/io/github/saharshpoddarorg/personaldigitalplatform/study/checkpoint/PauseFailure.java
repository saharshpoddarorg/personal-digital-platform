package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;

/** Render only the problem and slot. The cause may contain private source or storage data. */
public final class PauseFailure extends IOException
{
    private static final long serialVersionUID = 1L;
    @NotNull private final PauseProblem problem;
    private final int sessionNumber;

    public PauseFailure(@NotNull PauseProblem problem, int sessionNumber, @NotNull Throwable cause)
    {
        super(problem.name(), cause);
        this.problem = problem;
        this.sessionNumber = sessionNumber;
    }

    @NotNull
    public PauseProblem problem()
    {
        return problem;
    }

    /** Zero means the failure applies to the run as a whole. */
    public int sessionNumber()
    {
        return sessionNumber;
    }
}
