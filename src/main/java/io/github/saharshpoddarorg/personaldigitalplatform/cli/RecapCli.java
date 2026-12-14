package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.*;

import java.util.List;
import java.util.Scanner;

public final class RecapCli {
    public static void run(RecapWorkflow workflow, String[] args) {
        try {
            Mode mode = parseMode(args);
            System.out.println("Execution: " + mode + " | Sample fixtures only");
            if (!mode.supported()) {
                throw new IllegalArgumentException("Unsupported mode: " + mode + ". Only NON_AI is available.");
            }
            interact(workflow, mode);
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.exit(2);
        } catch (NoteSearch.SearchFailure e) {
            System.err.println("Technical failure: " + e.getMessage());
            System.exit(1);
        }
    }

    private static Mode parseMode(String[] args) {
        if (args.length == 0) {
            return Mode.NON_AI;
        }
        for (Mode mode : Mode.values()) {
            if (args.length == 1 && args[0].equals("--mode=" + mode)) {
                return mode;
            }
        }
        throw new IllegalArgumentException("Usage: --mode=NON_AI|BOUNDED_AI|AGENT_LED");
    }

    private static void interact(RecapWorkflow workflow, Mode mode) throws NoteSearch.SearchFailure {
        List<NoteSearch.Match> matches = List.of();
        var input = new Scanner(System.in);
        while (true) {
            System.out.print(matches.isEmpty() ? "Topic or ref:<id>: " : "Number, other topic or ref:<id>: ");
            if (!input.hasNextLine()) {
                return;
            }
            String line = input.nextLine().strip();
            if (line.equalsIgnoreCase("other")) {
                System.out.print("Other topic: ");
                if (!input.hasNextLine()) {
                    return;
                }
                line = input.nextLine().strip();
                matches = List.of();
            }
            Request request;
            try {
                request = interpret(line, matches);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
                continue;
            }
            switch (workflow.prepare(request, mode)) {
                case Choices choices -> {
                    matches = choices.matches();
                    if (matches.isEmpty()) {
                        System.out.println("No matching sample notes. Try another topic.");
                    }
                    for (int i = 0; i < matches.size(); i++) {
                        var match = matches.get(i);
                        System.out.printf("%d. %s [%s] ref:%s%n", i + 1, match.title(),
                                match.sourceDescription(), match.reference().value());
                    }
                }
                case Note note -> {
                    System.out.printf("%s%nSource: %s%n", note.title(), note.source());
                    System.out.println(note.authoredRecap().map(text -> "Authored recap:\n" + text)
                            .orElse("No authored recap available. See the source note above."));
                    return;
                }
                case NotFound missing -> System.out.println("Unknown sample reference. Try again.");
                case UnsupportedMode unsupported -> throw new IllegalArgumentException(
                        "Unsupported mode: " + unsupported.mode());
            }
        }
    }

    private static Request interpret(String line, List<NoteSearch.Match> matches) {
        if (line.isBlank()) {
            throw new IllegalArgumentException("Enter a non-blank topic.");
        }
        if (line.startsWith("ref:")) {
            return new Selection(new NoteReference(line.substring(4).strip()));
        }
        if (!matches.isEmpty() && line.matches("[+-]?[0-9]+")) {
            try {
                int number = Integer.parseInt(line);
                if (number > 0 && number <= matches.size()) {
                    return new Selection(matches.get(number - 1).reference());
                }
            } catch (NumberFormatException ignored) {
                // An oversized integer is also outside the displayed choices.
            }
            throw new IllegalArgumentException("Choose a listed number or enter another topic.");
        }
        return new Query(line);
    }
}
