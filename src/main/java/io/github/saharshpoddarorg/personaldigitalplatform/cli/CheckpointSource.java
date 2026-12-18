package io.github.saharshpoddarorg.personaldigitalplatform.cli;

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
import java.util.Map;
import java.util.Set;

/** Recheck retained views and history against the current source before exposing any session. */
final class CheckpointSource
{

    private final RecapCliSource source;
    private final Map<RecapRequest, RecapView> observed = new LinkedHashMap<>();
    private final Set<RecapRequest> retained = new LinkedHashSet<>();

    CheckpointSource(@NotNull RecapCliSource source)
    {
        this.source = source;
    }

    @NotNull
    ExplorationSessions restore(SavedStudy study) throws IOException, NoteAccessFailure
    {
        var sessions = new ExplorationSessions();
        for (int index = 0; index < study.sessions().size(); index++) {
            if (index > 0) {
                sessions.startNewSession();
            }
            restoreSession(study.sessions().get(index), sessions.active());
        }
        sessions.switchTo(study.activeNumber());
        return sessions;
    }

    private void restoreSession(SavedStudy.Session saved, ExplorationSession session)
            throws IOException, NoteAccessFailure
    {
        saved.objective().ifPresent(session::setObjectiveLabel);
        if (saved.draft().isPresent()) {
            var draft = saved.draft().get();
            session.restoreDraft(new ExplorationSession.Draft(verifiedNote(draft.origin()), draft.text()));
        }
        var frames = new ArrayList<StudyFrame>();
        for (var frame : saved.frames()) {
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
            frames.add(new StudyFrame.Revision(note, GuidedRevision.restore(ExecutionMode.NON_AI, questions, position)));
        }
        for (var visit : saved.history()) {
            verifyVisit(visit);
        }
        session.navigation().restore(frames, saved.history());
    }

    @NotNull
    private RecapView.Note verifiedNote(SavedStudy.View view) throws IOException, NoteAccessFailure
    {
        if (verifiedView(view) instanceof RecapView.Note note) {
            return note;
        }
        throw new IOException("Expected note");
    }

    void recheckRetained() throws IOException, NoteAccessFailure
    {
        for (var request : retained) {
            if (!observed.get(request).equals(read(request))) {
                throw new IOException("Source changed during verification");
            }
        }
        source.requireAccess();
    }

    @NotNull
    RecapView currentView(@NotNull RecapRequest request) throws IOException, NoteAccessFailure
    {
        var view = resolve(request);
        retained.add(request);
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

    private void verifyVisit(RecapNavigation.Visit visit)
            throws IOException, NoteAccessFailure
    {
        // Popped visits retain just a topic or title. Revalidate even inactive sessions.
        boolean valid = switch (resolve(visit.request())) {
            case RecapView.Search search -> visit.kind() == RecapNavigation.Visit.Kind.SEARCH
                    && visit.subject().equals(search.request().topic());
            case RecapView.Note note -> visit.kind() != RecapNavigation.Visit.Kind.SEARCH
                    && visit.subject().equals(note.result().note().title());
        };
        if (!valid) {
            throw new IOException("Changed visit");
        }
    }

    @NotNull
    private RecapView resolve(RecapRequest request) throws IOException, NoteAccessFailure
    {
        var view = observed.get(request);
        if (view == null) {
            view = read(request);
            observed.put(request, view);
        }
        return view;
    }

    @NotNull
    private RecapView read(RecapRequest request) throws IOException, NoteAccessFailure
    {
        source.requireAccess();
        var study = source.prepare(request, ExecutionMode.NON_AI);
        if (study.result() instanceof NoteNotFound) {
            throw new IOException("Missing saved note");
        }
        return RecapView.of(request, study);
    }
}
