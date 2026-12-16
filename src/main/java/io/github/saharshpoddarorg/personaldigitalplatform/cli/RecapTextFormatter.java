package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapReader.RecapNote;
import org.jetbrains.annotations.NotNull;

import java.util.StringJoiner;

/** Present the selected note and preserve its authored text. */
final class RecapTextFormatter implements TextFormatter<RecapNote> {
    @Override
    public @NotNull String format(@NotNull RecapNote note) {
        var lines = new StringJoiner(System.lineSeparator());
        lines.add(note.title());
        lines.add("Source: " + note.source());
        var recap = note.authoredRecap();
        if (recap.isPresent()) {
            // The authored block uses LF even on terminals with CRLF line endings.
            lines.add("Authored recap:\n" + recap.get());
        } else {
            lines.add("No authored recap available. See the source note above.");
        }
        return lines.toString();
    }
}
