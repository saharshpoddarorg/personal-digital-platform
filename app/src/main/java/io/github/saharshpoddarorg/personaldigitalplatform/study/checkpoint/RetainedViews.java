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
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** One operation's view cache and final source check. */
public final class RetainedViews implements PublicationCheck
{

    private final StudySource source;
    private final Map<RecapRequest, RecapView> observedViews = new LinkedHashMap<>();
    private final Set<RecapRequest> retainedRequests = new LinkedHashSet<>();

    public RetainedViews(@NotNull StudySource source)
    {
        this.source = source;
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
            var original = entry.getValue();
            if (retainedRequests.contains(request)) {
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
        var view = resolveView(request);
        retainedRequests.add(request);
        return view;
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
        verifyTitle(resolveView(visit.request()), visit.subject());
    }

    private void verifyTitle(@NotNull RecapView view, @NotNull String expected) throws IOException
    {
        if (!(view instanceof NoteView note) || !note.title().equals(expected)) {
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
