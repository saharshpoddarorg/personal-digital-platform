package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SelectNote;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/** Reads requests for one conversation. Numbers refer only to the latest displayed choices. */
final class RecapInput {
    static final String MODE_PREFIX = "--mode=";
    static final String REFERENCE_PREFIX = "ref:";

    private final Scanner input;
    private List<NoteMatch> displayedMatches = List.of();

    RecapInput(@NotNull Scanner input) {
        this.input = input;
    }

    void useChoices(@NotNull SearchResults results) {
        displayedMatches = results.matches();
    }

    static @NotNull Optional<ExecutionMode> parseMode(@NotNull String @NotNull [] args) {
        if (args.length == 0) {
            return Optional.of(ExecutionMode.NON_AI);
        }
        if (args.length != 1) {
            return Optional.empty();
        }
        for (ExecutionMode mode : ExecutionMode.values()) {
            if (args[0].equals(MODE_PREFIX + mode.name())) {
                return Optional.of(mode);
            }
        }
        return Optional.empty();
    }

    enum InputProblem { BLANK_TOPIC, BLANK_REFERENCE, INVALID_NUMBER }

    private static final class InvalidInput extends Exception {
        private static final long serialVersionUID = 1L;
        final InputProblem problem;

        InvalidInput(@NotNull InputProblem problem) {
            super(problem.name());
            this.problem = problem;
        }
    }

    /** Retry invalid input and return empty at EOF. */
    @NotNull Optional<RecapRequest> readRequest(@NotNull RecapOutput output) {
        while (true) {
            output.promptForInput(!displayedMatches.isEmpty());
            var line = readLine();
            if (line.isPresent() && line.get().equalsIgnoreCase("other")) {
                // Even a number now starts a new search.
                displayedMatches = List.of();
                output.promptForOtherTopic();
                line = readLine();
            }
            if (line.isEmpty()) {
                return Optional.empty();
            }

            try {
                return Optional.of(interpret(line.get()));
            } catch (InvalidInput invalid) {
                output.showInputProblem(invalid.problem);
            }
        }
    }

    private @NotNull Optional<String> readLine() {
        return input.hasNextLine() ? Optional.of(input.nextLine().strip()) : Optional.empty();
    }

    private @NotNull RecapRequest interpret(@NotNull String line) throws InvalidInput {
        if (line.isBlank()) {
            throw new InvalidInput(InputProblem.BLANK_TOPIC);
        }
        if (line.startsWith(REFERENCE_PREFIX)) {
            return selectionByReference(line);
        }
        if (!displayedMatches.isEmpty() && line.matches("[+-]?[0-9]+")) {
            return selectionByNumber(line);
        }
        return new SearchNotes(line);
    }

    private static @NotNull SelectNote selectionByReference(@NotNull String line) throws InvalidInput {
        String value = line.substring(REFERENCE_PREFIX.length()).strip();
        if (value.isEmpty()) {
            throw new InvalidInput(InputProblem.BLANK_REFERENCE);
        }
        return new SelectNote(new NoteReference(value));
    }

    private @NotNull SelectNote selectionByNumber(@NotNull String line) throws InvalidInput {
        try {
            int number = Integer.parseInt(line);
            if (number >= 1 && number <= displayedMatches.size()) {
                return new SelectNote(displayedMatches.get(number - 1).reference());
            }
        } catch (NumberFormatException ignored) {
            // An oversized integer is also outside the displayed choices.
        }
        throw new InvalidInput(InputProblem.INVALID_NUMBER);
    }
}
