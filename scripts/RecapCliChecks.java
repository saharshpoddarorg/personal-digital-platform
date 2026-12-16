package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SelectNote;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.CharBuffer;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/** Standalone regression checks. Run in a separate JVM as described in the README. */
final class RecapCliChecks
{
    public static void main(String[] args) throws Exception
    {
        checkDisplayedChoices();
        checkInputTermination(new Scanner(""), 0);
        checkInputTermination(new Scanner(buffer -> { throw new IOException(); }), 1);
        checkInputTermination(new Scanner(new InterruptedLine()), 1);
        System.out.println("Recap CLI checks passed.");
    }

    private static void checkDisplayedChoices() throws RecapCommandSyntax.InvalidInput
    {
        Locale.setDefault(Locale.Category.FORMAT, Locale.forLanguageTag("ar-EG"));
        var first = new NoteMatch(new NoteReference(" note.md"), "First", "one");
        var second = new NoteMatch(new NoteReference("note.md"), "Second", "two");
        var matches = List.of(first, second);
        var display = new RecapResultFormatter().formatNumberedChoices(new SearchResults(matches));
        var rows = display.lines().toList();

        String reference = rows.getFirst().substring(rows.getFirst().indexOf("ref:"));
        var selected = RecapCommandSyntax.parseRequest(reference, matches);
        if (!selected.equals(new SelectNote(first.reference()))) {
            throw new AssertionError("Copied reference selected the wrong note: " + reference);
        }

        String number = rows.getLast().split("\\.", 2)[0];
        if (!RecapCommandSyntax.parseRequest(number, matches).equals(new SelectNote(second.reference()))) {
            throw new AssertionError("Displayed number was not selectable: " + number);
        }
    }

    private static void checkInputTermination(Scanner input, int expectedStatus)
    {
        var workflow = new RecapWorkflow(
                topic -> { throw new AssertionError("Searched incomplete input"); },
                reference -> { throw new AssertionError("Read incomplete input"); });
        var errors = new ByteArrayOutputStream();
        var output = new RecapOutput(new PrintStream(new ByteArrayOutputStream()), new PrintStream(errors));
        int status = new RecapCli(workflow, input, output).run(new String[0]);
        String expectedError = expectedStatus == 0
                ? ""
                : "Technical failure: Could not read terminal input." + System.lineSeparator();
        if (status != expectedStatus || !errors.toString().equals(expectedError)) {
            throw new AssertionError("Unexpected exit " + status + " with stderr " + errors);
        }
    }

    private static final class InterruptedLine implements Readable
    {
        private boolean started;

        @Override
        public int read(CharBuffer buffer) throws IOException
        {
            if (started) {
                throw new IOException();
            }
            started = true;
            String partial = "ref:note";
            buffer.put(partial);
            return partial.length();
        }
    }
}
