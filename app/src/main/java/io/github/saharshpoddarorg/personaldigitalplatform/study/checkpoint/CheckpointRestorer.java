package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.study.PublicationCheck;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.SavedFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.SavedSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.SavedStudy;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.EnhancementFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RevisionFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionDraft;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.StudyFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.VisitFieldExceeded;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.StudySource;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Recheck retained views and history against the current source before exposing any session. */
public final class CheckpointRestorer
{

    private final StudySource source;

    public CheckpointRestorer(@NotNull StudySource source)
    {
        this.source = source;
    }

    @NotNull
    public ExplorationSessions restore(@NotNull SavedStudy study) throws IOException, NoteAccessFailure
    {
        var views = new RetainedViews(source);
        var sessions = rebuild(study, views);
        views.verify();
        return sessions;
    }

    /** Pause verifies again at the storage publication boundary, after writing the temporary file. */
    @NotNull
    public PublicationCheck preparePublication(@NotNull SavedStudy study) throws IOException, NoteAccessFailure
    {
        var views = new RetainedViews(source);
        return views.preparePublication(() -> rebuild(study, views));
    }

    @NotNull
    private ExplorationSessions rebuild(@NotNull SavedStudy study, @NotNull RetainedViews views)
            throws IOException, NoteAccessFailure
    {
        var sessions = CheckpointSessions.create();
        var savedSessions = study.sessions();
        for (int index = 0; index < savedSessions.size(); index++) {
            if (index > 0) {
                sessions.startNewSession();
            }
            views.beginSession(index + 1);
            restoreSession(savedSessions.get(index), sessions.active(), views);
        }
        if (!sessions.switchTo(study.activeNumber())) {
            throw new IOException("Invalid active session");
        }
        sessions.restoreOutcomes(study.outcomes());
        return sessions;
    }

    @NotNull
    public ExplorationSessions restoreSingleSession(SavedSession saved) throws IOException, NoteAccessFailure
    {
        var sessions = CheckpointSessions.create();
        var views = new RetainedViews(source);
        restoreSession(saved, sessions.active(), views);
        views.verify();
        return sessions;
    }

    private void restoreSession(
            @NotNull SavedSession saved, @NotNull ExplorationSession session, @NotNull RetainedViews views)
            throws IOException, NoteAccessFailure
    {
        restoreContext(saved, session, views);
        var frames = restoreFrames(saved.frames(), views);
        for (var visit : saved.history()) {
            views.verifyVisit(visit);
        }
        session.navigation()
                .restore(frames, saved.history());
    }

    /** Repeat only the lookup. No saved draft, response, objective or history is transplanted. */
    @NotNull
    public ExplorationSessions reopenFocus(@NotNull SavedSession saved) throws IOException, NoteAccessFailure
    {
        var frames = saved.frames();
        if (frames.isEmpty()) {
            throw new IOException("No focus to reopen");
        }
        var sessions = CheckpointSessions.create();
        var focus =
                frames.getFirst()
                        .view()
                        .request();
        var views = new RetainedViews(source);
        try {
            sessions.active().visit(views.currentView(focus));
        }
        catch (VisitFieldExceeded failure) {
            throw new IOException("Reopened visit too large", failure);
        }
        views.verify();
        return sessions;
    }

    @NotNull
    public ExplorationSessions restoreOuterRevision(@NotNull SavedSession saved) throws IOException, NoteAccessFailure
    {
        var path = saved.frames();
        // Skip the focus. Never silently jump past a changed enclosing exercise.
        for (int index = 1; index < path.size(); index++) {
            if (path.get(index).position().isPresent()) {
                var branch = CheckpointSessions.create();
                var views = new RetainedViews(source);
                restoreContext(saved, branch.active(), views);
                var retained =
                        path.subList(index, path.size())
                                .stream()
                                .filter(frame -> saved.draft().isPresent() || !frame.enhancement())
                                .toList();
                var frames = restoreFrames(retained, views);
                var navigation = branch.active().navigation();
                frames.reversed().forEach(navigation::visit);
                views.verify();
                return branch;
            }
        }
        throw new IOException("No enclosing revision");
    }

    private void restoreContext(
            @NotNull SavedSession saved, @NotNull ExplorationSession session, @NotNull RetainedViews views)
            throws IOException, NoteAccessFailure
    {
        saved.objective().ifPresent(session::setObjectiveLabel);
        if (saved.draft().isPresent()) {
            var draft = saved.draft().get();
            session.setDraft(new SessionDraft(views.verifiedNote(draft.origin()), draft.text(), draft.review()));
        }
    }

    @NotNull
    private List<StudyFrame> restoreFrames(@NotNull List<SavedFrame> path, @NotNull RetainedViews views)
            throws IOException, NoteAccessFailure
    {
        var frames = new ArrayList<StudyFrame>();
        for (var frame : path) {
            if (frame.enhancement()) {
                frames.add(new EnhancementFrame(views.verifiedNote(frame.view())));
                continue;
            }
            if (frame.position().isEmpty()) {
                frames.add(views.verifiedView(frame.view()));
                continue;
            }
            var note = views.verifiedNote(frame.view());
            var position = frame.position().get();
            var questions = note.exerciseQuestions();
            if (position.number() > questions.size()) {
                throw new IOException("Missing saved question");
            }
            frames.add(
                    new RevisionFrame(note, GuidedRevision.restore(ExecutionMode.NON_AI, questions, position)));
        }
        return frames;
    }
}
