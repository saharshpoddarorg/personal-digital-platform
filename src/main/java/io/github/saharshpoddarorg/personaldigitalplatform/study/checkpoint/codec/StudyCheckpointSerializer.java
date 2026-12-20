package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec;

import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSessions;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;

/** Reads and writes the sample checkpoint payload, excluding the file checksum. */
public final class StudyCheckpointSerializer
{

    @NotNull private final String sampleRootPath;

    public StudyCheckpointSerializer(@NotNull String sampleRootPath)
    {
        this.sampleRootPath = sampleRootPath;
    }

    public byte @NotNull [] serialize(@NotNull ExplorationSessions sessions) throws IOException
    {
        return new CheckpointWriter(sessions).write(sampleRootPath);
    }

    @NotNull
    public SavedStudy deserialize(byte @NotNull [] bytes) throws IOException
    {
        return new CheckpointReader(bytes).read(sampleRootPath);
    }
}
