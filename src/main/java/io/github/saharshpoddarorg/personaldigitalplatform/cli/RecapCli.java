package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteNotFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.UnsupportedMode;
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
        var parsedMode = RecapCommandSyntax.parseMode(args);
        if (parsedMode.isEmpty()) {
            output.showUsage();
            return USAGE_ERROR;
        }
        ExecutionMode mode = parsedMode.get();
        output.showExecutionMode(mode);
        if (!workflow.supports(mode)) {
            return rejectUnsupportedMode(mode);
        }
        try {
            return runConversation(mode);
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

    private int runConversation(@NotNull ExecutionMode mode) throws IOException, NoteAccessFailure
    {
        var conversation = new RecapInput(input);
        while (true) {
            var request = conversation.readRequest(output);
            if (request.isEmpty()) {
                return SUCCESS;
            }

            switch (workflow.prepare(request.get(), mode)) {
                case SearchResults results -> {
                    output.showNumberedChoices(results);
                    conversation.rememberDisplayedChoices(results);
                }
                case NoteFound found -> {
                    output.showRecapWithSource(found.note());
                    return SUCCESS;
                }
                case NoteNotFound _ -> output.showUnknownReference();
                case UnsupportedMode unsupported -> {
                    return rejectUnsupportedMode(unsupported.mode());
                }
            }
        }
    }
}
