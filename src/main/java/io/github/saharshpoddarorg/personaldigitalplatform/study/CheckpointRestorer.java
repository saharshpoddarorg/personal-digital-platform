package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteNotFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.revision.GuidedRevision;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Recheck retained views and history against the current source before exposing any session. */
final class CheckpointRestorer
{

    private final StudySource source;
    private final Map<RecapRequest, RecapView> observedViews = new LinkedHashMap<>();
    private final Set<RecapRequest> retainedRequests = new LinkedHashSet<>();

    CheckpointRestorer(@NotNull StudySource source)
    {
        this.source = source;
    }

    @NotNull
    ExplorationSessions restore(SavedStudy study) throws IOException, NoteAccessFailure
    {
        var sessions = new ExplorationSessions();
        for (int index = 0; index < study.sessions()
                .size(); index++) {
            if (index > 0) {
                sessions.startNewSession();
            }
            restoreSession(study.sessions()
                    .get(index), sessions.active());
        }
        sessions.switchTo(study.activeNumber());
        sessions.restoreOutcomes(study.outcomes());
        return sessions;
    }

    private void restoreSession(SavedStudy.Session saved, ExplorationSession session)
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
    ExplorationSessions reopenFocus(SavedStudy.Session saved) throws IOException, NoteAccessFailure
    {
        if (saved.frames()
                .isEmpty()) {
            throw new IOException("No focus to reopen");
        }
        var sessions = new ExplorationSessions();
        sessions.active()
                .visit(currentView(saved.frames()
                .getFirst()
                .view()
                .request()));
        return sessions;
    }

    @NotNull
    ExplorationSessions restoreOuterRevision(SavedStudy.Session saved) throws IOException, NoteAccessFailure
    {
        var path = saved.frames();
        // Skip the focus. Never silently jump past a changed enclosing exercise.
        for (int index = 1; index < path.size(); index++) {
            if (path.get(index)
                    .position()
                    .isPresent()) {
                var branch = new ExplorationSessions();
                restoreContext(saved, branch.active());
                var frames = restoreFrames(path.subList(index, path.size()));
                frames.reversed()
                        .forEach(branch.active()
                        .navigation()::visit);
                return branch;
            }
        }
        throw new IOException("No enclosing revision");
    }

    private void restoreContext(SavedStudy.Session saved, ExplorationSession session)
            throws IOException, NoteAccessFailure
    {
        saved.objective()
                .ifPresent(session::setObjectiveLabel);
        if (saved.draft()
                .isPresent()) {
            var draft = saved.draft()
                    .get();
            session.restoreDraft(new ExplorationSession.Draft(verifiedNote(draft.origin()), draft.text()));
        }
    }

    @NotNull
    private List<StudyFrame> restoreFrames(List<SavedStudy.Frame> path)
            throws IOException, NoteAccessFailure
    {
        var frames = new ArrayList<StudyFrame>();
        for (var frame : path) {
            if (frame.position()
                    .isEmpty()) {
                frames.add(verifiedView(frame.view()));
                continue;
            }
            var note = verifiedNote(frame.view());
            var position = frame.position()
                    .get();
            var questions = note.exerciseQuestions();
            if (position.number() > questions.size()) {
                throw new IOException("Missing saved question");
            }
            frames.add(new StudyFrame.Revision(note, GuidedRevision.restore(ExecutionMode.NON_AI, questions, position)));
        }
        return frames;
    }

    @NotNull
    private RecapView.Note verifiedNote(SavedStudy.View view) throws IOException, NoteAccessFailure
    {
        if (verifiedView(view) instanceof RecapView.Note note) {
            return note;
        }
        throw new IOException("Expected note");
    }

    void recheckRetainedViews() throws IOException, NoteAccessFailure
    {
        for (var request : retainedRequests) {
            if (!observedViews.get(request)
                    .equals(readView(request))) {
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
    private RecapView verifiedView(SavedStudy.View saved) throws IOException, NoteAccessFailure
    {
        var view = currentView(saved.request());
        if (!saved.matches(CheckpointDigests.version(view))) {
            throw new IOException("Changed source");
        }
        return view;
    }

    private void verifyVisit(Visit visit)
            throws IOException, NoteAccessFailure
    {
        // Popped visits retain just a topic or title. Revalidate even inactive sessions.
        boolean valid = switch (resolveView(visit.request())) {
            case RecapView.Search search -> visit.kind() == Visit.Kind.SEARCH
                    && visit.subject()
                            .equals(search.request()
                            .topic());
            case RecapView.Note note -> visit.kind() != Visit.Kind.SEARCH
                    && visit.subject()
                            .equals(note.result()
                            .note()
                            .title());
        };
        if (!valid) {
            throw new IOException("Changed visit");
        }
    }

    @NotNull
    private RecapView resolveView(RecapRequest request) throws IOException, NoteAccessFailure
    {
        var view = observedViews.get(request);
        if (view == null) {
            view = readView(request);
            observedViews.put(request, view);
        }
        return view;
    }

    @NotNull
    private RecapView readView(RecapRequest request) throws IOException, NoteAccessFailure
    {
        var study = source.prepareForStudy(request, ExecutionMode.NON_AI);
        if (study.result() instanceof NoteNotFound) {
            throw new IOException("Missing saved note");
        }
        return RecapView.of(request, study);
    }
}
