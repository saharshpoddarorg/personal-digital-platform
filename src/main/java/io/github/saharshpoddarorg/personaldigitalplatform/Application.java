package io.github.saharshpoddarorg.personaldigitalplatform;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCli;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown.MarkdownNoteSearch;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;

public final class Application {
    private Application() {}

    public static void main(@NotNull String @NotNull [] args) {
        var notes = new MarkdownNoteSearch(Path.of("samples", "notes"));
        int exitCode = RecapCli.run(new RecapWorkflow(notes, notes), args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }
}
