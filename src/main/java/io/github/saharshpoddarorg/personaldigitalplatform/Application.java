package io.github.saharshpoddarorg.personaldigitalplatform;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCli;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown.MarkdownNoteRepository;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;

public final class Application
{

    private Application()
    {
    }

    public static void main(@NotNull String @NotNull [] args)
    {
        int exitCode = RecapCli.run(createSampleWorkflow(), args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    /** Build the same read-only workflow for terminal and direct Java callers. */
    @NotNull
    public static RecapWorkflow createSampleWorkflow()
    {
        var notes = new MarkdownNoteRepository(Path.of("samples", "notes"));
        return new RecapWorkflow(notes, notes);
    }
}
