package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteNotFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.UnsupportedMode;
import io.github.saharshpoddarorg.personaldigitalplatform.text.TextChecks;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** State of one in-memory exploration. A draft survives removal of its source view. */
public final class ExplorationSession
{

    ExplorationSession()
    {
    }

    public record Draft(@NotNull RecapView.Note original, @NotNull String text,
                        @NotNull Optional<EnhancementReview> review)
    {
        public Draft(@NotNull RecapView.Note original, @NotNull String text)
        {
            this(original, text, Optional.empty());
        }

        public Draft
        {
            Objects.requireNonNull(original, "original");
            Objects.requireNonNull(review, "review");
            TextChecks.requireNonBlank(text, "Draft text cannot be blank");
        }

        public boolean hasChangedRecapForSameNote(@NotNull RecapView view)
        {
            if (!(view instanceof RecapView.Note current) || !original.request().equals(current.request())) {
                return false;
            }
            return !original.result().equals(current.result());
        }
    }

    public enum DraftStart
    {

        STARTED,
        ALREADY_EXISTS,
        NOTE_REQUIRED
    }

    public enum RefreshResult
    {

        NOTHING_TO_REFRESH,
        UNAVAILABLE,
        PINNED_QUESTION,
        PINNED_ENHANCEMENT,
        MISSING,
        UNCHANGED,
        UPDATED
    }

    private final RecapNavigation navigation = new RecapNavigation();
    private final SessionRevision revision = new SessionRevision(navigation);
    private Optional<Draft> draft = Optional.empty();
    private Optional<String> objectiveLabel = Optional.empty();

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
    RecapNavigation navigation()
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
        if (ExecutionMode.NON_AI != mode) {
            return RefreshResult.UNAVAILABLE;
        }
        if (current.get() instanceof StudyFrame.Enhancement) {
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
    public Optional<Draft> draft()
    {
        return draft;
    }

    @NotNull
    public DraftStart startDraft(@NotNull String text)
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

    void setDraft(@NotNull Draft saved)
    {
        draft = Optional.of(saved);
    }

    public void discardDraft()
    {
        navigation.removeEnhancements();
        draft = Optional.empty();
    }
}
