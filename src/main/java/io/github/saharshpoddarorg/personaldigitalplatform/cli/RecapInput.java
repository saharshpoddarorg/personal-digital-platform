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
    private List<@NotNull NoteMatch> displayedMatches = List.of();

    RecapInput(@NotNull Scanner input)
    {
        this.input = input;
    }

    void rememberDisplayedChoices(@NotNull List<@NotNull NoteMatch> matches)
    {
        displayedMatches = matches;
    }

    /** Retry invalid input and return empty at EOF. */
    @NotNull
    Optional<Command> readCommand(@NotNull RecapOutput output, boolean explore) throws IOException
    {
        while (true) {
            if (displayedMatches.isEmpty()) {
                output.promptForTopic();
            }
            else {
                output.promptForSelection();
            }

            var line = readLine();
            var choices = displayedMatches;
            if (line.isPresent() && RecapCommandSyntax.requestsAnotherTopic(line.get())) {
                // A number on this line is a topic. Navigation can still return to the same choices.
                choices = List.of();
                output.promptForOtherTopic();
                line = readLine();
            }
            if (line.isEmpty()) {
                return Optional.empty();
            }
            try {
                return Optional.of(RecapCommandSyntax.parseCommand(line.get(), choices, explore));
            }
            catch (RecapCommandSyntax.InvalidInput invalid) {
                output.showInputError(invalid.problem());
            }
        }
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
