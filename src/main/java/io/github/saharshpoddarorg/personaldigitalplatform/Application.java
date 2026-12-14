package io.github.saharshpoddarorg.personaldigitalplatform;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCli;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown.MarkdownNoteSearch;

import java.nio.file.Path;

public final class Application {
    public static void main(String[] args) {
        var search = new MarkdownNoteSearch(Path.of("samples", "notes"));
        RecapCli.run(search);
    }
}
