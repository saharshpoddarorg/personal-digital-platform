package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapReader.RecapNote;
import org.jetbrains.annotations.NotNull;

import java.util.StringJoiner;

final class RecapFormatter {
    /**
     * Includes the title and source, followed by the authored text with its spacing intact.
     * If the recap is absent, directs the reader to the source.
     */
    @NotNull String formatRecapWithSource(@NotNull RecapNote note) {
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
