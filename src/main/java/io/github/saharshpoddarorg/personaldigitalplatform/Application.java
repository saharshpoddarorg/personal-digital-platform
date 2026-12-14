package io.github.saharshpoddarorg.personaldigitalplatform;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCli;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown.MarkdownNoteSearch;

import java.nio.file.Path;

public final class Application {
    public static void main(String[] args) {
        var notes = new MarkdownNoteSearch(Path.of("samples", "notes"));
        RecapCli.run(new RecapWorkflow(notes, notes), args);
    }
}
