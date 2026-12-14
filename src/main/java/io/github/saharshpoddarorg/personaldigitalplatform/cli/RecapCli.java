package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch;

import java.util.Scanner;

public final class RecapCli {
    public static void run(NoteSearch search) {
        System.out.println("Execution: NON_AI | Sample fixtures only");
        System.out.println("Search-only step: selection and recap display are not implemented yet.");
        System.out.print("Topic: ");

        try (var input = new Scanner(System.in)) {
            if (!input.hasNextLine()) {
                return;
            }
            var matches = search.find(input.nextLine());
            if (matches.isEmpty()) {
                System.out.println("No matching sample notes.");
            }
            for (int i = 0; i < matches.size(); i++) {
                var match = matches.get(i);
                System.out.printf("%d. %s [%s]%n", i + 1, match.title(), match.sourceDescription());
            }
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.exit(2);
        } catch (NoteSearch.SearchFailure e) {
            System.err.println("Technical failure: " + e.getMessage());
            System.exit(1);
        }
    }
}
