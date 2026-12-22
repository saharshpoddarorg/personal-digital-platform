package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.NoteNotFound;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.study.PublicationCheck;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.CheckpointDigests;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec.SavedView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.NoteView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RecapView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.Visit;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.StudySource;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** One operation's view cache and final source check. */
public final class RetainedViews implements PublicationCheck
{

    private final StudySource source;
    private final Map<RecapRequest, ObservedView> observedViews = new LinkedHashMap<>();
    private int sessionNumber = 1;

    public RetainedViews(@NotNull StudySource source)
    {
        this.source = source;
    }

    public void beginSession(int number)
    {
        sessionNumber = number;
    }

    /** Attribute both passes to the slot currently being checked, without changing restore errors. */
    @NotNull
    public PublicationCheck preparePublication(@NotNull PublicationCheck rebuild) throws IOException, NoteAccessFailure
    {
        checkForPause(rebuild);
        return () -> checkForPause(this);
    }

    private void checkForPause(@NotNull PublicationCheck check) throws PauseFailure, NoteAccessFailure
    {
        try {
            check.verify();
        }
        catch (NoteAccessFailure failure) {
            if (failure.isAccessDenied()) {
                throw failure;
            }
            throw new PauseFailure(PauseProblem.SOURCE_UNAVAILABLE, sessionNumber, failure);
        }
        catch (IOException changed) {
            throw new PauseFailure(PauseProblem.SOURCE_CHANGED, sessionNumber, changed);
        }
    }

    @NotNull
    public NoteView verifiedNote(@NotNull SavedView view) throws IOException, NoteAccessFailure
    {
        if (verifiedView(view) instanceof NoteView note) {
            return note;
        }
        throw new IOException("Expected note");
    }

    @Override
    public void verify() throws IOException, NoteAccessFailure
    {
        for (var entry : observedViews.entrySet()) {
            var request = entry.getKey();
            var observation = entry.getValue();
            sessionNumber = observation.sessionNumber();
            var original = observation.view();
            if (observation.fullView()) {
                if (!original.equals(readView(request))) {
                    throw new IOException("Source changed during verification");
                }
            }
            else if (original instanceof NoteView note) {
                verifyTitle(readView(request), note.title());
            }
        }
        source.requireAccess();
    }

    @NotNull
    public RecapView currentView(@NotNull RecapRequest request) throws IOException, NoteAccessFailure
    {
        return resolveView(request, true);
    }

    @NotNull
    public RecapView verifiedView(@NotNull SavedView saved) throws IOException, NoteAccessFailure
    {
        var view = currentView(saved.request());
        if (!saved.matches(CheckpointDigests.version(view))) {
            throw new IOException("Changed source");
        }
        return view;
    }

    public void verifyVisit(@NotNull Visit visit) throws IOException, NoteAccessFailure
    {
        // Visit validates the topic. Only retained search frames depend on current results.
        if (visit.request() instanceof SearchNotes) {
            source.requireAccess();
            return;
        }
        verifyTitle(resolveView(visit.request(), false), visit.subject());
    }

    private void verifyTitle(@NotNull RecapView view, @NotNull String expected) throws IOException
    {
        if (!(view instanceof NoteView note) || !note.title().equals(expected)) {
            throw new IOException("Changed visit");
        }
    }

    @NotNull
    private RecapView resolveView(@NotNull RecapRequest request, boolean fullView) throws IOException, NoteAccessFailure
    {
        var observed = observedViews.get(request);
        if (observed == null) {
            observed = new ObservedView(readView(request), sessionNumber, fullView);
            observedViews.put(request, observed);
        }
        else if (fullView && !observed.fullView()) {
            // A later retained snapshot also depends on the body. Reuse the first read.
            observedViews.put(request, new ObservedView(observed.view(), sessionNumber, true));
        }
        return observed.view();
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
