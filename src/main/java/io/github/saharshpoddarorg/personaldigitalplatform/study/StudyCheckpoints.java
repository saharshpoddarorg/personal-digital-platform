package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.study.StudyFileStore;
import org.jetbrains.annotations.NotNull;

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

    private static final int CHECKSUM_BYTES = 32;
    private final StudyFileStore files;
    private final Path sampleRoot;

    public StudyCheckpoints(@NotNull Path directory, @NotNull Path sampleRoot)
    {
        files = new StudyFileStore(directory, CHECKSUM_BYTES + StudyCheckpointSerializer.MAX_PAYLOAD_BYTES);
        this.sampleRoot = sampleRoot;
    }

    @NotNull
    public StudyFileStore.SaveResult pause(@NotNull String name, @NotNull StudySource source, @NotNull ExplorationSessions sessions)
            throws IOException, NoteAccessFailure
    {
        source.requireAccess();
        StudyFileStore.validateName(name);
        var serializer = checkpointSerializer();
        var restorer = new CheckpointRestorer(source);
        var payload = serializer.serialize(sessions);
        // A pinned exercise or detached draft may already be stale.
        var savedStudy = serializer.deserialize(payload);
        restorer.restore(savedStudy);
        source.requireAccess();
        var contents = ByteBuffer.allocate(CHECKSUM_BYTES + payload.length);
        contents.put(CheckpointDigests.digest().digest(payload)).put(payload);
        return files.save(name, contents.array(), restorer::recheckRetainedViews);
    }

    @NotNull
    public ExplorationSessions restore(@NotNull String name, @NotNull StudySource source)
            throws IOException, NoteAccessFailure
    {
        source.requireAccess();
        return restoreVerifiedSessions(readCheckpoint(files.read(name)), source);
    }

    public record Entry(@NotNull String name, long ageDays)
    {
        private static final int RETENTION_REVIEW_AFTER_DAYS = 30;

        public boolean reviewDue()
        {
            return ageDays >= RETENTION_REVIEW_AFTER_DAYS;
        }
    }

    @NotNull
    public List<Entry> list(@NotNull StudySource source, @NotNull Instant now) throws IOException, NoteAccessFailure
    {
        source.requireAccess();
        var entries = new ArrayList<Entry>();
        for (String name : files.candidates()) {
            try {
                readCheckpoint(files.read(name));
                long days = Duration.between(files.modified(name), now).toDays();
                entries.add(new Entry(name, Math.max(0, days)));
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

    public enum RecoveryMode { EXACT, FRESH, OUTER }

    public enum VerificationStatus { VERIFIED, CHANGED_OR_MISSING, COMPLETED, ABANDONED }

    public record SessionStatus(int number, boolean active, VerificationStatus verification)
    {
    }

    @NotNull
    public List<SessionStatus> inspect(String name, StudySource source) throws IOException, NoteAccessFailure
    {
        source.requireAccess();
        var study = readCheckpoint(files.read(name));
        var statuses = new ArrayList<SessionStatus>();
        for (int number = 1; number <= study.sessions().size(); number++) {
            if (study.outcomes().containsKey(number)) {
                var status = switch (study.outcomes().get(number)) {
                    case COMPLETED -> VerificationStatus.COMPLETED;
                    case ABANDONED -> VerificationStatus.ABANDONED;
                };
                statuses.add(new SessionStatus(number, false, status));
                continue;
            }
            try {
                restoreVerifiedSessions(selectSavedSession(study, number), source);
                statuses.add(new SessionStatus(number, number == study.activeNumber(), VerificationStatus.VERIFIED));
            }
            catch (IOException changed) {
                statuses.add(new SessionStatus(number, number == study.activeNumber(), VerificationStatus.CHANGED_OR_MISSING));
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
        var selected = selectSavedSession(readCheckpoint(files.read(name)), number);
        if (mode == RecoveryMode.OUTER) {
            var restorer = new CheckpointRestorer(source);
            var branch = restorer.restoreOuterRevision(selected.sessions().getFirst());
            restorer.recheckRetainedViews();
            return branch;
        }
        if (mode == RecoveryMode.EXACT) {
            return restoreVerifiedSessions(selected, source);
        }
        // Use just the read request. No old response, choice, objective or history is transplanted.
        var frames = selected.sessions().getFirst().frames();
        if (frames.isEmpty()) {
            throw new IOException("No focus to reopen");
        }
        var restorer = new CheckpointRestorer(source);
        var sessions = new ExplorationSessions();
        sessions.active().navigation().visit(restorer.currentView(frames.getFirst().view().request()));
        restorer.recheckRetainedViews();
        return sessions;
    }

    @NotNull
    private SavedStudy selectSavedSession(SavedStudy study, int number) throws IOException
    {
        if (study.outcomes().containsKey(number) || !ExplorationSessions.containsSessionNumber(number, study.sessions().size())) {
            throw new IOException("Invalid session");
        }
        return new SavedStudy(1, List.of(study.sessions().get(number - 1)));
    }

    @NotNull
    private SavedStudy readCheckpoint(byte[] contents) throws IOException
    {
        if (contents.length < CHECKSUM_BYTES) {
            throw new IOException("Incomplete checkpoint");
        }
        var checksum = Arrays.copyOf(contents, CHECKSUM_BYTES);
        var payload = Arrays.copyOfRange(contents, CHECKSUM_BYTES, contents.length);
        if (!MessageDigest.isEqual(checksum, CheckpointDigests.digest().digest(payload))) {
            throw new IOException("Invalid save");
        }
        return checkpointSerializer().deserialize(payload);
    }

    @NotNull
    private ExplorationSessions restoreVerifiedSessions(SavedStudy study, StudySource source) throws IOException, NoteAccessFailure
    {
        var restorer = new CheckpointRestorer(source);
        var restored = restorer.restore(study);
        restorer.recheckRetainedViews();
        return restored;
    }

    @NotNull
    private StudyCheckpointSerializer checkpointSerializer() throws IOException
    {
        return new StudyCheckpointSerializer(sampleRoot.toRealPath().toString());
    }
}
