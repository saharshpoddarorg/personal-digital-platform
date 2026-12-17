package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

/** Captures a single CLI invocation, including input failures and diagnostics. */
final class RecapCliHarness
{

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errors = new ByteArrayOutputStream();

    int run(RecapWorkflow workflow, Scanner input, String... args)
    {
        return run(new RecapCliSource(workflow, () -> true), input, args);
    }

    int run(RecapCliSource source, Scanner input, String... args)
    {
        output.reset();
        errors.reset();
        try (input; var out = new PrintStream(output); var err = new PrintStream(errors)) {
            return new RecapCli(source, input, new RecapOutput(out, err)).run(args);
        }
    }

    String transcript()
    {
        return output.toString();
    }

    String diagnostics()
    {
        return errors.toString();
    }
}
