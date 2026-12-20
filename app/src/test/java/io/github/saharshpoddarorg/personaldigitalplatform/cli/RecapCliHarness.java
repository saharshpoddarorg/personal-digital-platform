package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.output.RecapOutput;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.StudyCheckpoints;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.StudySource;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Optional;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;

/** Captures a single CLI invocation, including input failures and diagnostics. */
final class RecapCliHarness
{

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errors = new ByteArrayOutputStream();

    int run(RecapWorkflow workflow, Scanner input, String... args)
    {
        return run(new StudySource(workflow, () -> true), input, args);
    }

    int run(StudySource source, Scanner input, String... args)
    {
        return run(source, Optional.empty(), input, args);
    }

    int run(StudySource source, Optional<StudyCheckpoints> saves, Scanner input, String... args)
    {
        output.reset();
        errors.reset();
        try (input; var out = new PrintStream(output); var err = new PrintStream(errors)) {
            return new RecapCli(source, saves, input, new RecapOutput(out, err))
                    .run(args);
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

    static Scanner inputWithActionBetweenReads(String before, Runnable between, String after)
    {
        var step = new AtomicInteger();
        return new Scanner(buffer -> switch (step.getAndIncrement()) {
            case 0 -> {
                buffer.put(before);
                yield before.length();
            }
            case 1 -> {
                between.run();
                buffer.put(after);
                yield after.length();
            }
            default -> -1;
        });
    }
}
