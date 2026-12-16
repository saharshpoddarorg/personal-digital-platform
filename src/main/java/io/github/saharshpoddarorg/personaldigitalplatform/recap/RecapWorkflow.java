package io.github.saharshpoddarorg.personaldigitalplatform.recap;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapReader.RecapNote;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Executes typed recap requests independently of how the caller interpreted the input. */
public final class RecapWorkflow
{

    /** Recognized execution modes. Availability depends on the workflow's implementations. */
    public enum ExecutionMode
    {
        NON_AI,
        BOUNDED_AI,
        AGENT_LED
    }

    public sealed interface RecapRequest permits SearchNotes, SelectNote
    {
    }

    public record SearchNotes(@NotNull String topic) implements RecapRequest
    {
        public SearchNotes
        {
            NoteSearch.validateTopic(topic);
        }
    }

    public record SelectNote(@NotNull NoteReference reference) implements RecapRequest
    {
        public SelectNote
        {
            Objects.requireNonNull(reference, "reference");
        }
    }

    public sealed interface RecapResult permits SearchResults, NoteFound, NoteNotFound, UnsupportedMode
    {
    }

    /** Keep each displayed number tied to its original reference until the next search. */
    public record SearchResults(@NotNull List<@NotNull NoteMatch> matches) implements RecapResult
    {
        public SearchResults
        {
            matches = List.copyOf(matches);
        }
    }

    public record NoteFound(@NotNull RecapNote note) implements RecapResult
    {
    }

    public record NoteNotFound(@NotNull NoteReference reference) implements RecapResult
    {
    }

    public record UnsupportedMode(@NotNull ExecutionMode mode) implements RecapResult
    {
    }

    @FunctionalInterface
    private interface RecapHandler
    {
        @NotNull
        public RecapResult handle(@NotNull RecapRequest request) throws NoteAccessFailure;
    }

    private final Map<ExecutionMode, RecapHandler> handlersByMode;
    private final NoteSearch search;
    private final RecapReader reader;

    public RecapWorkflow(@NotNull NoteSearch search, @NotNull RecapReader reader)
    {
        this.search = Objects.requireNonNull(search, "search");
        this.reader = Objects.requireNonNull(reader, "reader");
        this.handlersByMode = Map.of(ExecutionMode.NON_AI, this::prepareWithoutAi);
    }

    public boolean supports(@NotNull ExecutionMode mode)
    {
        return handlersByMode.containsKey(mode);
    }

    @NotNull
    public Set<@NotNull ExecutionMode> availableModes()
    {
        return handlersByMode.keySet();
    }

    /** The caller chooses the execution mode. Unavailable modes never fall back. */
    @NotNull
    public RecapResult prepare(@NotNull RecapRequest request, @NotNull ExecutionMode mode) throws NoteAccessFailure
    {
        Objects.requireNonNull(request, "request");
        Objects.requireNonNull(mode, "mode");
        RecapHandler handler = handlersByMode.get(mode);
        if (handler == null) {
            return new UnsupportedMode(mode);
        }
        return handler.handle(request);
    }

    @NotNull
    private RecapResult prepareWithoutAi(@NotNull RecapRequest request) throws NoteAccessFailure
    {
        return switch (request) {
            case SearchNotes query -> new SearchResults(search.find(query.topic()));
            case SelectNote selection -> readSelectedNote(selection.reference());
        };
    }

    @NotNull
    private RecapResult readSelectedNote(@NotNull NoteReference reference) throws NoteAccessFailure
    {
        var note = reader.read(reference);
        return note.isPresent() ? new NoteFound(note.get()) : new NoteNotFound(reference);
    }
}
