package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecapCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecapCommandSyntax;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.input.InvalidInput;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.input.RecapCommandParser;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.output.RecapOutput;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteMatch;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/** Reads requests for one conversation. Numbers refer only to the latest displayed choices. */
public final class RecapInput
{

    private final Scanner input;

    public RecapInput(@NotNull Scanner input)
    {
        this.input = input;
    }

    /** Retry invalid input and return empty at EOF. */
    @NotNull
    public Optional<RecapCommand> readCommand(
            @NotNull RecapOutput output,
            boolean explore,
            @NotNull List<@NotNull NoteMatch> displayedMatches)
            throws IOException
    {
        while (true) {
            try {
                return readOnce(output, explore, displayedMatches);
            }
            catch (InvalidInput invalid) {
                output.showInputError(invalid.problem());
            }
        }
    }

    @NotNull
    private Optional<RecapCommand> readOnce(
        @NotNull RecapOutput output,
        boolean explore,
        @NotNull List<@NotNull NoteMatch> choices)
            throws IOException, InvalidInput
    {
        if (choices.isEmpty()) {
            output.promptForTopic();
        }
        else {
            output.promptForSelection();
        }

        var line = readLine();
        if (line.isPresent() && RecapCommandSyntax.requestsAnotherTopic(line.get())) {
            // Only this line treats a number as a topic.
            output.promptForOtherTopic();
            line = readLine();
            choices = List.of();
        }
        if (line.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(RecapCommandParser.parse(line.get(), choices, explore));
    }

    @NotNull
    private Optional<String> readLine() throws IOException
    {
        // Scanner can return a partial last line when its underlying reader fails.
        boolean hasLine = input.hasNextLine();
        IOException failure = input.ioException();
        if (failure != null) {
            throw failure;
        }

        if (!hasLine) {
            return Optional.empty();
        }
        return Optional.of(input.nextLine());
    }
}
