package io.github.saharshpoddarorg.personaldigitalplatform.sample;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown.MarkdownNoteRepository;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;

/** Shared wiring for the bundled Markdown example. */
public final class SampleStudy
{

    private static final String SAVE_DIRECTORY_NAME = ".pdp-study";

    private SampleStudy()
    {
    }

    @NotNull
    public static RecapWorkflow workflow(@NotNull Path root)
    {
        var notes = new MarkdownNoteRepository(root);
        return new RecapWorkflow(notes, notes);
    }

    @NotNull
    public static Path saveDirectory()
    {
        return Path.of(System.getProperty("user.home"), SAVE_DIRECTORY_NAME);
    }

    @NotNull
    public static String saveDirectoryLabel()
    {
        return "~/" + SAVE_DIRECTORY_NAME;
    }
}
