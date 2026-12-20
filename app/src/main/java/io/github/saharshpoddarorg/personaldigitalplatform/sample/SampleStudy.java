package io.github.saharshpoddarorg.personaldigitalplatform.sample;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown.MarkdownEnhancements;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown.MarkdownNoteRepository;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.StudyCheckpoints;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.StudySource;
import org.jetbrains.annotations.NotNull;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Optional;

/** Shared wiring for the bundled Markdown example. */
public final class SampleStudy
{

    private static final String USER_HOME_PROPERTY = "user.home";
    private static final String SAVE_DIRECTORY_NAME = ".pdp-study";

    private final StudySource source;
    private final Optional<StudyCheckpoints> checkpoints;

    public SampleStudy(@NotNull Path root)
    {
        var workflow = workflow(root);
        var directory = availableSaveDirectory();
        checkpoints = directory.map(path -> new StudyCheckpoints(path, root));
        source = new StudySource(workflow, () -> true, directory.map(path -> new MarkdownEnhancements(root, path)));
    }

    @NotNull
    public StudySource source()
    {
        return source;
    }

    @NotNull
    public Optional<StudyCheckpoints> checkpoints()
    {
        return checkpoints;
    }

    @NotNull
    private static Optional<Path> availableSaveDirectory()
    {
        try {
            return Optional.of(saveDirectory());
        }
        catch (IllegalStateException | SecurityException unavailable) {
            // Reading stays available without redirecting writes to a fallback directory.
            return Optional.empty();
        }
    }

    @NotNull
    public static RecapWorkflow workflow(@NotNull Path root)
    {
        var notes = new MarkdownNoteRepository(root);
        return new RecapWorkflow(notes, notes);
    }

    /** @throws IllegalStateException if the JVM does not supply an absolute home directory */
    @NotNull
    public static Path saveDirectory()
    {
        Path home;
        try {
            home = Path.of(System.getProperty(USER_HOME_PROPERTY, ""));
        }
        catch (InvalidPathException invalid) {
            throw new IllegalStateException("Invalid " + USER_HOME_PROPERTY, invalid);
        }
        if (!home.isAbsolute()) {
            throw new IllegalStateException(USER_HOME_PROPERTY + " must be an absolute path");
        }
        return home.resolve(SAVE_DIRECTORY_NAME);
    }

    @NotNull
    public static String saveDirectoryName()
    {
        return SAVE_DIRECTORY_NAME;
    }
}
