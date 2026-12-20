package io.github.saharshpoddarorg.personaldigitalplatform.recap;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.RecapReader;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.StudyNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.note.StudyReader;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.RecapRequest;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.NoteNotFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.RecapResult;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.StudyResult;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.UnsupportedMode;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;

/** Executes typed recap requests independently of how the caller interpreted the input. */
public final class RecapWorkflow
{

    private static final Set<ExecutionMode> AVAILABLE_MODES = Set.of(ExecutionMode.NON_AI);

    private final NoteSearch search;
    private final StudyReader reader;

    public RecapWorkflow(@NotNull NoteSearch search, @NotNull RecapReader reader)
    {
        this.search = search;
        this.reader =
                reader instanceof StudyReader studyReader ?
                        studyReader :
                        reference ->
                                reader.read(reference)
                                        .map(note -> new StudyNote(note, List.of()));
    }

    public boolean supports(@NotNull ExecutionMode mode)
    {
        return AVAILABLE_MODES.contains(mode);
    }

    @NotNull
    public Set<@NotNull ExecutionMode> availableModes()
    {
        return AVAILABLE_MODES;
    }

    /** The caller chooses the execution mode. Unavailable modes never fall back. */
    @NotNull
    public RecapResult prepare(@NotNull RecapRequest request, @NotNull ExecutionMode mode) throws NoteAccessFailure
    {
        return prepareForStudy(request, mode)
                .result();
    }

    @NotNull
    public StudyResult prepareForStudy(@NotNull RecapRequest request, @NotNull ExecutionMode mode)
            throws NoteAccessFailure
    {
        if (!supports(mode)) {
            return new StudyResult(new UnsupportedMode(mode));
        }
        return switch (request) {
            case SearchNotes query -> new StudyResult(new SearchResults(search.find(query.topic())));
            case SelectNote selection ->
                    reader.readForStudy(selection.reference())
                            .map(study -> new StudyResult(new NoteFound(study.note()), study.questions()))
                            .orElseGet(() -> new StudyResult(new NoteNotFound(selection.reference())));
        };
    }
}
