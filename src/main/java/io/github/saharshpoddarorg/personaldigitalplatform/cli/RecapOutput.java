package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapReader.RecapNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import org.jetbrains.annotations.NotNull;

import java.io.PrintStream;
import java.util.List;
import java.util.Set;
import java.util.StringJoiner;
import java.util.stream.Collectors;

/** All terminal wording, layout and output destinations for the recap command. */
final class RecapOutput {
    private final PrintStream out;
    private final PrintStream err;

    RecapOutput(@NotNull PrintStream out, @NotNull PrintStream err) {
        this.out = out;
        this.err = err;
    }

    void showUsage() {
        var modes = new StringJoiner("|");
        for (ExecutionMode mode : ExecutionMode.values()) {
            modes.add(mode.name());
        }
        err.println("Usage: " + RecapInput.MODE_PREFIX + modes);
    }

    void showExecutionMode(@NotNull ExecutionMode mode) {
        out.println("Execution: " + mode + " | Sample fixtures only");
    }

    void showUnsupportedMode(
            @NotNull ExecutionMode mode,
            @NotNull Set<@NotNull ExecutionMode> available
    ) {
        String names = available.stream().sorted().map(ExecutionMode::name).collect(Collectors.joining(", "));
        String details = available.size() == 1
                ? "Only " + names + " is available."
                : "Available modes: " + names + ".";
        err.println("Unsupported mode: " + mode + ". " + details);
    }

    void promptForInput(boolean hasChoices) {
        String options = hasChoices ? "Number, other topic" : "Topic";
        out.print(options + " or " + RecapInput.REFERENCE_PREFIX + "<id>: ");
        out.flush();
    }

    void promptForOtherTopic() {
        out.print("Other topic: ");
        out.flush();
    }

    void showInputProblem(@NotNull RecapInput.InputProblem problem) {
        out.println(switch (problem) {
            case BLANK_TOPIC -> "Enter a non-blank topic.";
            case BLANK_REFERENCE -> "A note reference must not be blank.";
            case INVALID_NUMBER -> "Choose a listed number or enter another topic.";
        });
    }

    void showUnknownReference() {
        out.println("Unknown sample reference. Try again.");
    }

    void showSearchResults(@NotNull List<@NotNull NoteMatch> matches) {
        if (matches.isEmpty()) {
            out.println("No matching sample notes. Try another topic.");
        }
        for (int i = 0; i < matches.size(); i++) {
            NoteMatch match = matches.get(i);
            String reference = RecapInput.REFERENCE_PREFIX + match.reference().value();
            out.printf("%d. %s [%s] %s%n", i + 1, match.title(), match.sourceDescription(), reference);
        }
    }

    void showNote(@NotNull RecapNote note) {
        out.println(note.title());
        out.println("Source: " + note.source());
        var recap = note.authoredRecap();
        if (recap.isPresent()) {
            out.println("Authored recap:");
            out.println(recap.get());
        } else {
            out.println("No authored recap available. See the source note above.");
        }
    }

    void showAccessFailure(@NotNull NoteAccessFailure failure) {
        String message = switch (failure.operation()) {
            case LIST_NOTES -> "Could not list sample notes in ";
            case READ_NOTE -> "Could not read ";
        };
        err.println("Technical failure: " + message + failure.source());
    }
}
