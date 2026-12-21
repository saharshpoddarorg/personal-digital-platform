package io.github.saharshpoddarorg.personaldigitalplatform.cli.input;

import org.jetbrains.annotations.NotNull;

import java.util.regex.Pattern;

/** Callers can check syntax first when the command has a specific error for malformed input. */
public enum CommandNumber
{

    SESSION("[0-9]+", InputProblem.INVALID_SESSION),
    SELECTION("[+-]?[0-9]+", InputProblem.INVALID_NUMBER);

    private final Pattern syntax;
    private final InputProblem problem;

    CommandNumber(@NotNull String expression, @NotNull InputProblem problem)
    {
        syntax = Pattern.compile(expression);
        this.problem = problem;
    }

    public boolean matches(@NotNull String token)
    {
        return syntax.matcher(token).matches();
    }

    public int parse(@NotNull String token) throws InvalidInput
    {
        if (!matches(token)) {
            throw new InvalidInput(problem);
        }
        try {
            return Integer.parseInt(token);
        }
        catch (NumberFormatException failure) {
            throw new InvalidInput(problem);
        }
    }
}
