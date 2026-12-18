package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** State of one in-memory CLI exploration. A draft survives removal of its source view. */
final class ExplorationSession
{

    record Draft(@NotNull RecapView.Note original, @NotNull String text)
    {
        boolean hasChangedRecapForSameNote(@NotNull RecapView view)
        {
            if (!(view instanceof RecapView.Note current) || !original.request().equals(current.request())) {
                return false;
            }
            var before = original.result().note();
            var after = current.result().note();
            return !before.title().equals(after.title()) || !before.source().equals(after.source())
                    || !before.authoredRecap().equals(after.authoredRecap());
        }
    }

    enum DraftStart
    {
        STARTED,
        ALREADY_EXISTS,
        NOTE_REQUIRED
    }

    private final RecapNavigation navigation = new RecapNavigation();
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
