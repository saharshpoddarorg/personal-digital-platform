package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** One exploration. Popping a snapshot leaves its visit in the history. */
final class RecapNavigation
{

    /** Retain the subject of each visit without holding the full snapshot after Back. */
    record Visit(@NotNull Kind kind, @NotNull String subject)
    {
        enum Kind
        {
            SEARCH,
            NOTE
        }

        @NotNull
        private static Visit from(@NotNull RecapView view)
        {
            return switch (view) {
                case RecapView.Search search -> new Visit(Kind.SEARCH, search.request().topic());
                case RecapView.Note note -> new Visit(Kind.NOTE, note.result().note().title());
            };
        }
    }

    private final ArrayDeque<RecapView> path = new ArrayDeque<>();
    private final List<Visit> visits = new ArrayList<>();

    void visit(@NotNull RecapView view)
    {
        path.push(view);
        visits.add(Visit.from(view));
    }

    @NotNull
    Optional<RecapView> back()
    {
        path.poll();
        return current();
    }

    @NotNull
    Optional<RecapView> current()
    {
        return Optional.ofNullable(path.peek());
    }

    @NotNull
    List<@NotNull NoteMatch> currentChoices()
    {
        return path.peek() instanceof RecapView.Search search ? search.result().matches() : List.of();
    }

    @NotNull
    Optional<Visit> currentVisit()
    {
        return current().map(Visit::from);
    }

    @NotNull
    List<@NotNull Visit> history()
    {
        return List.copyOf(visits);
    }
}
