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

    private final ArrayDeque<RecapView> path = new ArrayDeque<>();
    private final List<String> visits = new ArrayList<>();

    void visit(@NotNull RecapView view)
    {
        path.push(view);
        visits.add(label(view));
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
    List<@NotNull NoteMatch> choices()
    {
        return path.peek() instanceof RecapView.Search search ? search.result().matches() : List.of();
    }

    @NotNull
    Optional<String> focus()
    {
        return current().map(RecapNavigation::label);
    }

    @NotNull
    private static String label(@NotNull RecapView view)
    {
        return switch (view) {
            case RecapView.Search search -> "Search: " + search.request().topic();
            case RecapView.Note note -> "Note: " + note.result().note().title();
        };
    }

    @NotNull
    List<@NotNull String> history()
    {
        return List.copyOf(visits);
    }
}
