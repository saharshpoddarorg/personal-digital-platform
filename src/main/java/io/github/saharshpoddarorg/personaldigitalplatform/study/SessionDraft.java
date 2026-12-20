package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.study.view.NoteView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.view.RecapView;
import io.github.saharshpoddarorg.personaldigitalplatform.text.TextChecks;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record SessionDraft(
        @NotNull NoteView original, @NotNull String text, @NotNull Optional<EnhancementReview> review)
{

    public SessionDraft(@NotNull NoteView original, @NotNull String text)
    {
        this(original, text, Optional.empty());
    }

    public SessionDraft
    {
        TextChecks.requireNonBlank(text, "Draft text cannot be blank");
    }

    public boolean hasChangedRecapForSameNote(@NotNull RecapView view)
    {
        if (!(view instanceof NoteView current) || !original.request().equals(current.request())) {
            return false;
        }
        return !original.result().equals(current.result());
    }
}
