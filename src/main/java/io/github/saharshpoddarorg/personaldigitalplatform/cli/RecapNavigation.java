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

    private final ArrayDeque<RecapResult> path = new ArrayDeque<>();
    private final List<String> visits = new ArrayList<>();

    void visit(@NotNull RecapRequest request, @NotNull RecapResult result)
    {
        if (result instanceof SearchResults && request instanceof SearchNotes query) {
            visits.add("Search: " + query.topic());
        }
        else if (result instanceof NoteFound found) {
            visits.add("Note: " + found.note().title());
        }
        else {
            throw new IllegalArgumentException("Expected a search result or a found note");
        }
        path.push(result);
    }

    @NotNull
    Optional<RecapResult> back()
    {
        path.poll();
        return Optional.ofNullable(path.peek());
    }

    @NotNull
    List<String> history()
    {
        return List.copyOf(visits);
    }
}
