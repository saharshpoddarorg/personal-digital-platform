package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.input.RecapOptions;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.output.RecapOutput;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.sample.SampleStudy;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown.MarkdownEnhancements;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.StudyCheckpoints;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.StudySource;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.BooleanSupplier;

public final class RecapCli
{

    private static final int SUCCESS = 0;
    private static final int IO_FAILURE = 1;
    private static final int USAGE_ERROR = 2;

    private final StudySource source;
    private final Optional<StudyCheckpoints> saves;
    private final Scanner input;
    private final RecapOutput output;

    public RecapCli(
            @NotNull StudySource source,
            @NotNull Optional<StudyCheckpoints> saves,
            @NotNull Scanner input,
            @NotNull RecapOutput output)
    {
        this.source = source;
        this.saves = saves;
        this.input = input;
        this.output = output;
    }

    /** Returns 0 on completion, 1 on input or storage failure, or 2 for invalid arguments or an unavailable mode. */
    public static int run(@NotNull RecapWorkflow workflow, @NotNull String @NotNull [] args)
    {
        return run(workflow, () -> true, args);
    }

    /** The caller supplies a current, source-wide access decision for this run, including cached actions. */
    public static int run(
        @NotNull RecapWorkflow workflow,
        @NotNull BooleanSupplier accessAllowed,
        @NotNull String @NotNull [] args)
    {
        return launch(new StudySource(workflow, accessAllowed), Optional.empty(), args);
    }

    public static int runSamples(@NotNull Path root, @NotNull String @NotNull [] args)
    {
        var workflow = SampleStudy.workflow(root);
        var checkpoints = sampleCheckpoints(root);
        var source =
                new StudySource(
                        workflow,
                        () -> true,
                        checkpoints.map(_ ->
                                new MarkdownEnhancements(root, SampleStudy.saveDirectory())));
        return launch(source, checkpoints, args);
    }

    @NotNull
    private static Optional<StudyCheckpoints> sampleCheckpoints(Path root)
    {
        Path directory;
        try {
            directory = SampleStudy.saveDirectory();
        }
        catch (IllegalStateException | SecurityException unavailable) {
            // Keep study available without writing to an unintended fallback directory.
            return Optional.empty();
        }
        return Optional.of(new StudyCheckpoints(directory, root));
    }

    private static int launch(
            @NotNull StudySource source,
            @NotNull Optional<StudyCheckpoints> saves,
            @NotNull String @NotNull [] args)
    {
        var cli = new RecapCli(source, saves, new Scanner(System.in), new RecapOutput(System.out, System.err));
        return cli.run(args);
    }

    public int run(@NotNull String @NotNull [] args)
    {
        var options = RecapOptions.parse(args);
        if (options.isEmpty()) {
            output.showUsage();
            return USAGE_ERROR;
        }
        ExecutionMode mode = options.get().mode();
        output.showExecutionMode(mode);
        if (!source.availableModes().contains(mode)) {
            return rejectUnsupportedMode(mode);
        }
        try {
            var commandLoop =
                    new RecapCommandLoop(source, saves, new RecapInput(input), output, options.get());
            return switch (commandLoop.run()) {
                case COMPLETE -> SUCCESS;
                case UNSUPPORTED_MODE -> rejectUnsupportedMode(mode);
            };
        }
        catch (IOException failure) {
            output.showInputReadFailure();
            return IO_FAILURE;
        }
        catch (NoteAccessFailure failure) {
            output.showAccessFailure(failure);
            return IO_FAILURE;
        }
    }

    private int rejectUnsupportedMode(@NotNull ExecutionMode mode)
    {
        output.showUnsupportedMode(mode, source.availableModes());
        return USAGE_ERROR;
    }
}
