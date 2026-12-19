package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteNotFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.UnsupportedMode;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

/** State of one in-memory exploration. A draft survives removal of its source view. */
final class ExplorationSession
{

    record Draft(@NotNull RecapView.Note original, @NotNull String text)
    {
        boolean hasChangedRecapForSameNote(@NotNull RecapView view)
        {
            if (!(view instanceof RecapView.Note current) || !original.request().equals(current.request())) {
                return false;
            }
            return !original.result().equals(current.result());
        }
    }

    enum DraftStart
    {
        STARTED,
        ALREADY_EXISTS,
        NOTE_REQUIRED
    }

    enum RefreshResult
    {
        NOTHING_TO_REFRESH, UNAVAILABLE, PINNED_QUESTION, MISSING, UNCHANGED, UPDATED
    }

    private final RecapNavigation navigation = new RecapNavigation();
    private final SessionRevision revision = new SessionRevision(navigation);
    private Optional<Draft> draft = Optional.empty();
    private Optional<String> objectiveLabel = Optional.empty();

    @NotNull
    Optional<String> objectiveLabel()
    {
        return objectiveLabel;
    }

    void setObjectiveLabel(@NotNull String label)
    {
        objectiveLabel = Optional.of(label);
    }

    @NotNull
    RecapNavigation navigation()
    {
        return navigation;
    }

    @NotNull
    SessionRevision revision()
    {
        return revision;
    }

    @NotNull
    Optional<StudyView> currentView()
    {
        return navigation.current().map(StudyFrame::snapshot);
    }

    @NotNull
    Optional<StudyView> back()
    {
        return navigation.back().map(StudyFrame::snapshot);
    }

    @NotNull
    List<Visit> history()
    {
        return navigation.history();
    }

    @NotNull
    List<@NotNull NoteMatch> currentChoices()
    {
        return navigation.currentChoices();
    }

    void visit(@NotNull RecapView view)
    {
        navigation.visit(view);
    }

    /** Repeat only a deterministic lookup. A live exercise stays pinned to its original note. */
    @NotNull
    RefreshResult refresh(@NotNull RecapCliSource source, @NotNull ExecutionMode mode) throws NoteAccessFailure
    {
        var current = navigation.current();
        if (current.isEmpty()) {
            return RefreshResult.NOTHING_TO_REFRESH;
        }
        if (mode != ExecutionMode.NON_AI) {
            return RefreshResult.UNAVAILABLE;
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
    Optional<Draft> draft()
    {
        return draft;
    }

    @NotNull
    DraftStart startDraft(@NotNull String text)
    {
        if (draft.isPresent()) {
            return DraftStart.ALREADY_EXISTS;
        }
        if (navigation.current().orElse(null) instanceof RecapView.Note note) {
            draft = Optional.of(new Draft(note, text));
            return DraftStart.STARTED;
        }
        return DraftStart.NOTE_REQUIRED;
    }

    void restoreDraft(@NotNull Draft saved)
    {
        draft = Optional.of(saved);
    }

    void discardDraft()
    {
        draft = Optional.empty();
    }
}
