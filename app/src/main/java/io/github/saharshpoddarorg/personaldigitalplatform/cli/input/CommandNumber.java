package io.github.saharshpoddarorg.personaldigitalplatform.cli.input;

import org.jetbrains.annotations.NotNull;

import java.util.regex.Pattern;

/** Syntax errors depend on the command. Overflow depends on the kind of number. */
public enum CommandNumber
{

    SESSION("[0-9]+", InputProblem.INVALID_SESSION),
    SELECTION("[+-]?[0-9]+", InputProblem.INVALID_NUMBER);

    private final Pattern syntax;
    private final InputProblem overflow;

    private CommandNumber(@NotNull String expression, @NotNull InputProblem overflow)
    {
        syntax = Pattern.compile(expression);
        this.overflow = overflow;
    }

    public boolean matches(@NotNull String token)
    {
        return syntax.matcher(token).matches();
    }

    public int parse(@NotNull String token) throws InvalidInput
    {
        try {
            return Integer.parseInt(token);
        }
        catch (NumberFormatException failure) {
            throw new InvalidInput(overflow);
        }
    }
}
