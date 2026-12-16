package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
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

    void rememberDisplayedChoices(@NotNull SearchResults results)
    {
        displayedMatches = results.matches();
    }

    /** Retry invalid input and return empty at EOF. */
    @NotNull
    Optional<RecapRequest> readRequest(@NotNull RecapOutput output) throws IOException
    {
        while (true) {
            var line = promptAndReadCommand(output);
            if (line.isEmpty()) {
                return Optional.empty();
            }

            try {
                return Optional.of(RecapCommandSyntax.parseRequest(line.get(), displayedMatches));
            }
            catch (RecapCommandSyntax.InvalidInput invalid) {
                output.showInputError(invalid.problem());
            }
        }
    }

    @NotNull
    private Optional<String> promptAndReadCommand(@NotNull RecapOutput output) throws IOException
    {
        if (displayedMatches.isEmpty()) {
            output.promptForTopic();
        }
        else {
            output.promptForSelection();
        }
        var line = readLine();
        if (line.isEmpty() || !RecapCommandSyntax.requestsAnotherTopic(line.get())) {
            return line;
        }

        // After Other, even a number starts a new search.
        displayedMatches = List.of();
        output.promptForOtherTopic();
        return readLine();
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
