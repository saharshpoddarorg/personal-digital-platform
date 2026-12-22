package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.study.PublicationCheck;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.study.SaveAlreadyExists;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.study.SaveResult;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.study.StudyFileStore;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.CheckpointBuffer;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.CheckpointDigests;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.CheckpointFormat;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.SavedStudy;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.StudyCheckpointSerializer;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.StudySource;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Verify complete sessions before publishing a save or replacing the live run. */
public final class StudyCheckpoints
{

    @NotNull
    public static ExplorationSessions newSessions()
    {
        return new ExplorationSessions(CheckpointFormat.MAX_ITEMS, CheckpointFormat.MAX_ITEMS);
    }

    private static final int CHECKSUM_BYTES = 32;
    private final StudyFileStore files;
    private final Path sampleRoot;

    public StudyCheckpoints(@NotNull Path directory, @NotNull Path sampleRoot)
    {
        files = new StudyFileStore(directory, CHECKSUM_BYTES + CheckpointBuffer.MAX_PAYLOAD_BYTES);
        this.sampleRoot = sampleRoot;
    }

    @NotNull
    public String directoryLabel()
    {
        return files.directoryLabel();
    }

    public static int maximumNameLength()
    {
        return StudyFileStore.maximumNameLength();
    }

    @NotNull
    public SaveResult pause(
        @NotNull String name, @NotNull StudySource source, @NotNull ExplorationSessions sessions)
            throws IOException, NoteAccessFailure
    {
        source.requireAccess();
        var serializer = pauseSerializer(name);
        var restorer = new CheckpointRestorer(source);
        var payload = serializer.serialize(sessions);
        // A pinned exercise or detached draft may already be stale.
        var savedStudy = serializer.deserialize(payload);
        var beforePublish = restorer.preparePublication(savedStudy);
        source.requireAccess();
        return publish(name, payload, beforePublish);
    }

    @NotNull
    private StudyCheckpointSerializer pauseSerializer(@NotNull String name) throws PauseFailure
    {
        try {
            StudyFileStore.validateName(name);
        }
        catch (IOException invalid) {
            throw new PauseFailure(PauseProblem.INVALID_NAME, 0, invalid);
        }
        try {
            return checkpointSerializer();
        }
        catch (IOException | SecurityException unavailable) {
            throw new PauseFailure(PauseProblem.SOURCE_UNAVAILABLE, 0, unavailable);
        }
    }

    @NotNull
    private SaveResult publish(@NotNull String name, byte[] payload, @NotNull PublicationCheck beforePublish)
            throws PauseFailure, NoteAccessFailure
    {
        var contents = ByteBuffer.allocate(CHECKSUM_BYTES + payload.length);
        var checksum = CheckpointDigests.digest().digest(payload);
        contents.put(checksum)
                .put(payload);
        try {
            return files.save(name, contents.array(), beforePublish);
        }
        catch (PauseFailure failure) {
            throw failure;
        }
        catch (SaveAlreadyExists collision) {
            throw new PauseFailure(PauseProblem.NAME_IN_USE, 0, collision);
        }
        catch (IOException | UnsupportedOperationException | SecurityException storage) {
            throw new PauseFailure(PauseProblem.STORAGE, 0, storage);
        }
    }

    @NotNull
    public ExplorationSessions restore(@NotNull String name, @NotNull StudySource source)
            throws IOException, NoteAccessFailure
    {
        source.requireAccess();
        var study = readCheckpoint(files.read(name));
        var restorer = new CheckpointRestorer(source);
        return restorer.restore(study);
    }

    @NotNull
    @Unmodifiable
    public List<CheckpointEntry> list(@NotNull StudySource source, @NotNull Instant now)
            throws IOException, NoteAccessFailure
    {
        source.requireAccess();
        var entries = new ArrayList<CheckpointEntry>();
        for (String name : files.candidates()) {
            try {
                readCheckpoint(files.read(name));
                long days =
                        Duration.between(files.modified(name), now)
                                .toDays();
                entries.add(new CheckpointEntry(name, Math.max(0, days)));
            }
            catch (IOException unavailable) {
                // Ignore unrelated roots, unreadable files and invalid data without disclosing names.
            }
        }
        source.requireAccess();
        return List.copyOf(entries);
    }

    public void delete(@NotNull String name, @NotNull StudySource source) throws IOException, NoteAccessFailure
    {
        source.requireAccess();
        var contents = files.read(name);
        readCheckpoint(contents);
        files.delete(name, contents, source::requireAccess);
    }

    @NotNull
    @Unmodifiable
    public List<CheckpointSessionStatus> inspect(@NotNull String name, @NotNull StudySource source)
            throws IOException, NoteAccessFailure
    {
        source.requireAccess();
        var study = readCheckpoint(files.read(name));
        var statuses = new ArrayList<CheckpointSessionStatus>();
        int sessionCount = study.sessions().size();
        for (int number = 1; number <= sessionCount; number++) {
            var outcome = study.outcomes().get(number);
            if (outcome != null) {
                var status = switch (outcome) {
                    case COMPLETED -> CheckpointVerification.COMPLETED;
                    case ABANDONED -> CheckpointVerification.ABANDONED;
                };
                statuses.add(new CheckpointSessionStatus(number, false, status));
                continue;
            }
            try {
                recoverSession(study, number, RecoveryMode.EXACT, source);
                statuses.add(new CheckpointSessionStatus(
                        number, number == study.activeNumber(), CheckpointVerification.VERIFIED));
            }
            catch (IOException changed) {
                statuses.add(new CheckpointSessionStatus(
                        number, number == study.activeNumber(), CheckpointVerification.CHANGED_OR_MISSING));
            }
        }
        source.requireAccess();
        return List.copyOf(statuses);
    }

    @NotNull
    public ExplorationSessions recover(
        @NotNull String name, int number, @NotNull RecoveryMode mode, @NotNull StudySource source)
            throws IOException, NoteAccessFailure
    {
        source.requireAccess();
        var study = readCheckpoint(files.read(name));
        return recoverSession(study, number, mode, source);
    }

    @NotNull
    private ExplorationSessions recoverSession(
            @NotNull SavedStudy study, int number, @NotNull RecoveryMode mode, @NotNull StudySource source)
            throws IOException, NoteAccessFailure
    {
        var selected = study.openSession(number);
        var restorer = new CheckpointRestorer(source);
        return switch (mode) {
            case EXACT -> restorer.restoreSingleSession(selected);
            case OUTER -> restorer.restoreOuterRevision(selected);
            case OUTER_WITHOUT_DRAFT -> restorer.restoreOuterRevision(selected.withoutDraft());
            case FRESH -> restorer.reopenFocus(selected);
        };
    }

    @NotNull
    private SavedStudy readCheckpoint(byte @NotNull [] contents) throws IOException
    {
        if (contents.length < CHECKSUM_BYTES) {
            throw new IOException("Incomplete checkpoint");
        }
        var checksum = Arrays.copyOf(contents, CHECKSUM_BYTES);
        var payload = Arrays.copyOfRange(contents, CHECKSUM_BYTES, contents.length);
        var actualChecksum = CheckpointDigests.digest().digest(payload);
        if (!MessageDigest.isEqual(checksum, actualChecksum)) {
            throw new IOException("Invalid save");
        }
        return checkpointSerializer().deserialize(payload);
    }

    @NotNull
    private StudyCheckpointSerializer checkpointSerializer() throws IOException
    {
        return new StudyCheckpointSerializer(
                sampleRoot.toRealPath().toString());
    }
}
