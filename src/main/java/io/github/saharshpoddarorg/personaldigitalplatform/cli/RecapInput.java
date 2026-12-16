package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommandSyntax.Command;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/** Reads requests for one conversation. Numbers refer only to the latest displayed choices. */
final class RecapInput
{

    private final Scanner input;

    RecapInput(@NotNull Scanner input)
    {
        this.input = input;
    }

    /** Retry invalid input and return empty at EOF. */
    @NotNull
    Optional<Command> readCommand(
        @NotNull RecapOutput output,
        boolean explore,
        @NotNull List<@NotNull NoteMatch> displayedMatches) throws IOException
    {
        while (true) {
            try {
                return readOnce(output, explore, displayedMatches);
            }
            catch (RecapCommandSyntax.InvalidInput invalid) {
                output.showInputError(invalid.problem());
            }
        }
    }

    @NotNull
    private Optional<Command> readOnce(
        @NotNull RecapOutput output,
        boolean explore,
        @NotNull List<@NotNull NoteMatch> choices) throws IOException, RecapCommandSyntax.InvalidInput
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
        return Optional.of(RecapCommandSyntax.parseCommand(line.get(), choices, explore));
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
        return hasLine ? Optional.of(input.nextLine()) : Optional.empty();
    }
}
