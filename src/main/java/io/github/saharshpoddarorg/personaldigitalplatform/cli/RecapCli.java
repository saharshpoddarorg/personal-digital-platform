package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommandSyntax.Navigation;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommandSyntax.Submit;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteNotFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.UnsupportedMode;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.List;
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
            return runConversation(mode, options.get().explore());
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

    private int runConversation(@NotNull ExecutionMode mode, boolean explore) throws IOException, NoteAccessFailure
    {
        var conversation = new RecapInput(input);
        var sessions = new RecapSessions();
        if (explore) {
            output.showExplorationHelp();
        }
        while (true) {
            var command = conversation.readCommand(output, explore);
            if (command.isEmpty()) {
                return SUCCESS;
            }
            switch (command.get()) {
                case Navigation.DONE -> {
                    return SUCCESS;
                }
                case Navigation.HISTORY -> output.showHistory(sessions.active().history());
                case Navigation.SESSIONS -> output.showSessions(sessions);
                case Navigation.NEW -> {
                    sessions.start();
                    conversation.rememberDisplayedChoices(List.of());
                    output.showActiveSession(sessions);
                }
                case RecapCommandSyntax.SwitchSession(int number) -> {
                    if (!sessions.activate(number)) {
                        output.showInputError(RecapCommandSyntax.InputProblem.INVALID_SESSION);
                        continue;
                    }
                    output.showActiveSession(sessions);
                    conversation.rememberDisplayedChoices(List.of());
                    sessions.active().current().ifPresent(view -> display(view, conversation));
                }
                case Navigation.BACK -> {
                    conversation.rememberDisplayedChoices(List.of());
                    sessions.active().back().ifPresent(previous -> display(previous, conversation));
                }
                case Submit(var request) -> {
                    var result = workflow.prepare(request, mode);
                    if (result instanceof UnsupportedMode unsupported) {
                        return rejectUnsupportedMode(unsupported.mode());
                    }
                    if (result instanceof NoteNotFound) {
                        output.showUnknownReference();
                        continue;
                    }
                    display(result, conversation);
                    if (explore) {
                        sessions.active().visit(request, result);
                    }
                    else if (result instanceof NoteFound) {
                        return SUCCESS;
                    }
                }
            }
        }
    }

    private void display(@NotNull RecapWorkflow.RecapResult result, @NotNull RecapInput conversation)
    {
        if (result instanceof SearchResults results) {
            output.showNumberedChoices(results);
            conversation.rememberDisplayedChoices(results.matches());
        }
        else if (result instanceof NoteFound found) {
            output.showRecapWithSource(found.note());
            conversation.rememberDisplayedChoices(List.of());
        }
    }
}
