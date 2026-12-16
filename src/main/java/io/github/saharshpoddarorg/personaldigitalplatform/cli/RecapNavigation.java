package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapResult;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** One exploration. Popping a snapshot leaves its visit in the history. */
final class RecapNavigation
{

    private record View(@NotNull RecapRequest request, @NotNull RecapResult result, @NotNull String label)
    {
    }

    private final ArrayDeque<View> path = new ArrayDeque<>();
    private final List<String> visits = new ArrayList<>();

    void visit(@NotNull RecapRequest request, @NotNull RecapResult result)
    {
        String label;
        if (result instanceof SearchResults && request instanceof SearchNotes query) {
            label = "Search: " + query.topic();
        }
        else if (result instanceof NoteFound found) {
            label = "Note: " + found.note().title();
        }
        else {
            throw new IllegalArgumentException("Expected a search result or a found note");
        }
        visits.add(label);
        path.push(new View(request, result, label));
    }

    @NotNull
    Optional<RecapResult> back()
    {
        path.poll();
        return current();
    }

    @NotNull
    Optional<RecapResult> current()
    {
        return Optional.ofNullable(path.peek())
                .map(View::result);
    }

    @NotNull
    Optional<RecapRequest> currentRequest()
    {
        return Optional.ofNullable(path.peek())
                .map(View::request);
    }

    @NotNull
    Optional<String> focus()
    {
        return Optional.ofNullable(path.peek())
                .map(View::label);
    }

    @NotNull
    List<String> history()
    {
        return List.copyOf(visits);
    }
}
