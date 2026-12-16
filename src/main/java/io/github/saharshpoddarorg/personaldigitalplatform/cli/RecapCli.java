package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.Scanner;

public final class RecapCli
{

    private static final int SUCCESS = 0;
    private static final int IO_FAILURE = 1;
    private static final int USAGE_ERROR = 2;

    private final RecapWorkflow workflow;
    private final Scanner input;
    private final RecapOutput output;

    RecapCli(@NotNull RecapWorkflow workflow, @NotNull Scanner input, @NotNull RecapOutput output)
    {
        this.workflow = workflow;
        this.input = input;
        this.output = output;
    }

    /** Returns 0 on completion, 1 on input or storage failure, or 2 for invalid arguments or an unavailable mode. */
    public static int run(@NotNull RecapWorkflow workflow, @NotNull String @NotNull [] args)
    {
        var cli = new RecapCli(workflow, new Scanner(System.in), new RecapOutput(System.out, System.err));
        return cli.run(args);
    }

    int run(@NotNull String @NotNull [] args)
    {
        var options = RecapCommandSyntax.parseOptions(args);
        if (options.isEmpty()) {
            output.showUsage();
            return USAGE_ERROR;
        }
        ExecutionMode mode = options.get().mode();
        output.showExecutionMode(mode);
        if (!workflow.supports(mode)) {
            return rejectUnsupportedMode(mode);
        }
        try {
            var conversation = new RecapConversation(workflow, new RecapInput(input), output, options.get());
            return switch (conversation.run()) {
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
        output.showUnsupportedMode(mode, workflow.availableModes());
        return USAGE_ERROR;
    }
}
