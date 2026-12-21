package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.NoteNotFound;
import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.CheckpointDigests;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.SavedFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.SavedSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.SavedStudy;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.SavedView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.EnhancementFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.NoteView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RecapView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RevisionFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionDraft;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.StudyFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.Visit;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.StudySource;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Recheck retained views and history against the current source before exposing any session. */
public final class CheckpointRestorer
{

    private final StudySource source;
    private final Map<RecapRequest, RecapView> observedViews = new LinkedHashMap<>();
    private final Set<RecapRequest> retainedRequests = new LinkedHashSet<>();

    public CheckpointRestorer(@NotNull StudySource source)
    {
        this.source = source;
    }

    @NotNull
    public ExplorationSessions restore(@NotNull SavedStudy study) throws IOException, NoteAccessFailure
    {
        var sessions = StudyCheckpoints.newSessions();
        var savedSessions = study.sessions();
        for (int index = 0; index < savedSessions.size(); index++) {
            if (index > 0) {
                sessions.startNewSession();
            }
            restoreSession(savedSessions.get(index), sessions.active());
        }
        sessions.switchTo(study.activeNumber());
        sessions.restoreOutcomes(study.outcomes());
        return sessions;
    }

    @NotNull
    public ExplorationSessions restoreSingleSession(SavedSession saved) throws IOException, NoteAccessFailure
    {
        var sessions = StudyCheckpoints.newSessions();
        restoreSession(saved, sessions.active());
        return sessions;
    }

    private void restoreSession(@NotNull SavedSession saved, @NotNull ExplorationSession session)
            throws IOException, NoteAccessFailure
    {
        restoreContext(saved, session);
        var frames = restoreFrames(saved.frames());
        for (var visit : saved.history()) {
            verifyVisit(visit);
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
        var sessions = StudyCheckpoints.newSessions();
        var focus =
                frames.getFirst()
                        .view()
                        .request();
        sessions.active().visit(currentView(focus));
        return sessions;
    }

    @NotNull
    public ExplorationSessions restoreOuterRevision(@NotNull SavedSession saved) throws IOException, NoteAccessFailure
    {
        var path = saved.frames();
        // Skip the focus. Never silently jump past a changed enclosing exercise.
        for (int index = 1; index < path.size(); index++) {
            if (path.get(index).position().isPresent()) {
                var branch = StudyCheckpoints.newSessions();
                restoreContext(saved, branch.active());
                var retained =
                        path.subList(index, path.size())
                                .stream()
                                .filter(frame -> saved.draft().isPresent() || !frame.enhancement())
                                .toList();
                var frames = restoreFrames(retained);
                var navigation = branch.active().navigation();
                frames.reversed().forEach(navigation::visit);
                return branch;
            }
        }
        throw new IOException("No enclosing revision");
    }

    private void restoreContext(@NotNull SavedSession saved, @NotNull ExplorationSession session)
            throws IOException, NoteAccessFailure
    {
        saved.objective().ifPresent(session::setObjectiveLabel);
        if (saved.draft().isPresent()) {
            var draft = saved.draft().get();
            session.setDraft(new SessionDraft(verifiedNote(draft.origin()), draft.text(), draft.review()));
        }
    }

    @NotNull
    private List<StudyFrame> restoreFrames(@NotNull List<SavedFrame> path) throws IOException, NoteAccessFailure
    {
        var frames = new ArrayList<StudyFrame>();
        for (var frame : path) {
            if (frame.enhancement()) {
                frames.add(new EnhancementFrame(verifiedNote(frame.view())));
                continue;
            }
            if (frame.position().isEmpty()) {
                frames.add(verifiedView(frame.view()));
                continue;
            }
            var note = verifiedNote(frame.view());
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

    @NotNull
    private NoteView verifiedNote(@NotNull SavedView view) throws IOException, NoteAccessFailure
    {
        if (verifiedView(view) instanceof NoteView note) {
            return note;
        }
        throw new IOException("Expected note");
    }

    public void recheckRetainedViews() throws IOException, NoteAccessFailure
    {
        for (var request : retainedRequests) {
            if (!observedViews.get(request).equals(readView(request))) {
                throw new IOException("Source changed during verification");
            }
        }
        source.requireAccess();
    }

    @NotNull
    private RecapView currentView(@NotNull RecapRequest request) throws IOException, NoteAccessFailure
    {
        var view = resolveView(request);
        retainedRequests.add(request);
        return view;
    }

    @NotNull
    private RecapView verifiedView(@NotNull SavedView saved) throws IOException, NoteAccessFailure
    {
        var view = currentView(saved.request());
        if (!saved.matches(CheckpointDigests.version(view))) {
            throw new IOException("Changed source");
        }
        return view;
    }

    private void verifyVisit(@NotNull Visit visit) throws IOException, NoteAccessFailure
    {
        // Popped visits retain just a topic or title. Revalidate even inactive sessions.
        var view = resolveView(visit.request());
        if (view instanceof NoteView note && !note.title().equals(visit.subject())) {
            throw new IOException("Changed visit");
        }
    }

    @NotNull
    private RecapView resolveView(@NotNull RecapRequest request) throws IOException, NoteAccessFailure
    {
        var view = observedViews.get(request);
        if (view == null) {
            view = readView(request);
            observedViews.put(request, view);
        }
        return view;
    }

    @NotNull
    private RecapView readView(@NotNull RecapRequest request) throws IOException, NoteAccessFailure
    {
        var study = source.prepareForStudy(request, ExecutionMode.NON_AI);
        if (study.result() instanceof NoteNotFound) {
            throw new IOException("Missing saved note");
        }
        return RecapView.of(request, study);
    }
}
