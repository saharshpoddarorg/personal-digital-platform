package io.github.saharshpoddarorg.personaldigitalplatform.storage;

import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** Case-sensitive filename conventions shared by storage and display. */
public enum FileType
{

    MARKDOWN(".md"),
    STUDY(".study");

    @NotNull private final String suffix;

    private FileType(@NotNull String suffix)
    {
        this.suffix = suffix;
    }

    @NotNull
    public String filename(@NotNull String name)
    {
        return name + suffix;
    }

    public boolean matches(@NotNull String filename)
    {
        return filename.endsWith(suffix);
    }

    @NotNull
    public Optional<String> baseName(@NotNull String filename)
    {
        if (!matches(filename)) {
            return Optional.empty();
        }
        return Optional.of(filename.substring(0, filename.length() - suffix.length()));
    }
}
