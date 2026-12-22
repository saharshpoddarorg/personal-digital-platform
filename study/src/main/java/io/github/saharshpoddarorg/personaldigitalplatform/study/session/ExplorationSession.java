package io.github.saharshpoddarorg.personaldigitalplatform.study.session;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.NoteNotFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.UnsupportedMode;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.EnhancementFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.NoteView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RecapView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionDraft;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.StudyView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.Visit;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.StudySource;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RefreshResult;
import io.github.saharshpoddarorg.personaldigitalplatform.text.TextChecks;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

/** State of one in-memory exploration. A draft survives removal of its source view. */
public final class ExplorationSession
{

    @NotNull private final RecapNavigation navigation;
    @NotNull private final SessionRevision revision;
    @NotNull private Optional<SessionDraft> draft = Optional.empty();
    @NotNull private Optional<String> objectiveLabel = Optional.empty();

    public ExplorationSession()
    {
        this(Integer.MAX_VALUE);
    }

    public ExplorationSession(int visitCapacity)
    {
        this(new VisitLimits(visitCapacity));
    }

    public ExplorationSession(@NotNull VisitLimits limits)
    {
        navigation = new RecapNavigation(limits);
        revision = new SessionRevision(navigation);
    }

    @NotNull
    public Optional<String> objectiveLabel()
    {
        return objectiveLabel;
    }

    public void setObjectiveLabel(@NotNull String label)
    {
        objectiveLabel = Optional.of(TextChecks.requireNonBlank(label, "Objective cannot be blank"));
    }

    @NotNull
    public RecapNavigation navigation()
    {
        return navigation;
    }

    @NotNull
    public SessionRevision revision()
    {
        return revision;
    }

    @NotNull
    public Optional<StudyView> currentView()
    {
        return navigation.current()
                .map(frame -> frame.snapshot(draft));
    }

    @NotNull
    public Optional<StudyView> back()
    {
        return navigation.back()
                .map(frame -> frame.snapshot(draft));
    }

    @NotNull
    public List<Visit> history()
    {
        return navigation.history();
    }

    @NotNull
    public List<@NotNull NoteMatch> currentChoices()
    {
        return navigation.currentChoices();
    }

    public void visit(@NotNull RecapView view)
    {
        navigation.visit(view);
    }

    /** Repeat only a deterministic lookup. A live exercise stays pinned to its original note. */
    @NotNull
    public RefreshResult refresh(@NotNull StudySource source, @NotNull ExecutionMode mode) throws NoteAccessFailure
    {
        var current = navigation.current();
        if (current.isEmpty()) {
            return RefreshResult.NOTHING_TO_REFRESH;
        }
        if (mode != ExecutionMode.NON_AI) {
            return RefreshResult.UNAVAILABLE;
        }
        if (current.get() instanceof EnhancementFrame) {
            return RefreshResult.PINNED_ENHANCEMENT;
        }
        if (!(current.get() instanceof RecapView view)) {
            return RefreshResult.PINNED_QUESTION;
        }
        var study = source.prepareForStudy(view.request(), mode);
        return switch (study.result()) {
            case NoteNotFound _ -> RefreshResult.MISSING;
            case UnsupportedMode _ -> RefreshResult.UNAVAILABLE;
            case SearchResults _, NoteFound _ -> {
                var refreshed = RecapView.of(view.request(), study);
                if (view.equals(refreshed)) {
                    yield RefreshResult.UNCHANGED;
                }
                visit(refreshed);
                yield RefreshResult.UPDATED;
            }
        };
    }

    @NotNull
    public Optional<SessionDraft> draft()
    {
        return draft;
    }

    @NotNull
    public DraftStartResult startDraft(@NotNull String text)
    {
        if (draft.isPresent()) {
            return DraftStartResult.ALREADY_EXISTS;
        }
        if (navigation.current().orElse(null) instanceof NoteView note) {
            draft = Optional.of(new SessionDraft(note, text));
            return DraftStartResult.STARTED;
        }
        return DraftStartResult.NOTE_REQUIRED;
    }

    public void setDraft(@NotNull SessionDraft saved)
    {
        draft = Optional.of(saved);
    }

    public void discardDraft()
    {
        navigation.removeEnhancements();
        draft = Optional.empty();
    }
}
