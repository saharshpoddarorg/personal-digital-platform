package io.github.saharshpoddarorg.personaldigitalplatform.cli.input;

import org.jetbrains.annotations.NotNull;

public final class InvalidInput extends Exception
{

    private static final long serialVersionUID = 1L;
    private final InputProblem problem;

    public InvalidInput(@NotNull InputProblem problem)
    {
        super(problem.name());
        this.problem = problem;
    }

    @NotNull
    public InputProblem problem()
    {
        return problem;
    }
}
