package io.github.saharshpoddarorg.personaldigitalplatform.recap;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch;

import java.util.List;
import java.util.Optional;

public final class RecapWorkflow {
    public enum Mode {
        NON_AI, BOUNDED_AI, AGENT_LED;

        public boolean supported() {
            return this == NON_AI;
        }
    }

    public sealed interface Request permits Query, Selection {}
    public record Query(String topic) implements Request {}
    public record Selection(NoteReference reference) implements Request {}

    public sealed interface Result permits Choices, Note, NotFound, UnsupportedMode {}
    public record Choices(List<NoteSearch.Match> matches) implements Result {}
    public record Note(String title, String source, Optional<String> authoredRecap) implements Result {}
    public record NotFound(NoteReference reference) implements Result {}
    public record UnsupportedMode(Mode mode) implements Result {}

    /** Resolve only within the configured source. Empty means no such note. */
    public interface Reader {
        Optional<Note> read(NoteReference reference) throws NoteSearch.SearchFailure;
    }

    private final NoteSearch search;
    private final Reader reader;

    public RecapWorkflow(NoteSearch search, Reader reader) {
        this.search = search;
        this.reader = reader;
    }

    public Result prepare(Request request, Mode mode) throws NoteSearch.SearchFailure {
        if (!mode.supported()) {
            return new UnsupportedMode(mode);
        }
        return switch (request) {
            case Query query -> new Choices(search.find(query.topic()));
            case Selection selection -> {
                var note = reader.read(selection.reference());
                yield note.isPresent() ? note.get() : new NotFound(selection.reference());
            }
        };
    }
}
