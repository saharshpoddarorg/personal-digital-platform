package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.RecapRequest;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** One exploration. Popping a snapshot leaves its visit in the history. */
final class RecapNavigation
{

    /** Retain the subject of each visit without holding the full snapshot after Back. */
    record Visit(@NotNull Kind kind, @NotNull String subject, @NotNull RecapRequest request)
    {
        enum Kind
        {
            SEARCH,
            NOTE,
            REVISION
        }

        @NotNull
        private static Visit from(@NotNull StudyFrame frame)
        {
            return switch (frame) {
                case StudyFrame.Revision revision -> new Visit(Kind.REVISION,
                        revision.origin().result().note().title(), revision.origin().request());
                case RecapView.Search search -> new Visit(Kind.SEARCH, search.request().topic(), search.request());
                case RecapView.Note note -> new Visit(Kind.NOTE, note.result().note().title(), note.request());
            };
        }
    }

    private final ArrayDeque<StudyFrame> path = new ArrayDeque<>();
    private final List<Visit> visits = new ArrayList<>();

    /** Version 1 persists the current frame first, then successive Back destinations. */
    @NotNull
    List<StudyFrame> framesFromCurrent()
    {
        return List.copyOf(path);
    }

    void restore(@NotNull List<StudyFrame> frames, @NotNull List<Visit> history)
    {
        if (!path.isEmpty() || !visits.isEmpty() || frames.size() > history.size()) {
            throw new IllegalArgumentException("Invalid navigation state");
        }
        path.addAll(frames);
        visits.addAll(history);
    }

    void visit(@NotNull StudyFrame frame)
    {
        path.push(frame);
        visits.add(Visit.from(frame));
    }

    @NotNull
    Optional<StudyFrame> back()
    {
        path.poll();
        return current();
    }

    /** Unwind only after locating a revision. A failed resume must leave the path intact. */
    @NotNull
    Optional<StudyFrame> resumeRevision()
    {
        if (path.stream().noneMatch(StudyFrame.Revision.class::isInstance)) {
            return Optional.empty();
        }
        while (!(path.peek() instanceof StudyFrame.Revision)) {
            path.pop();
        }
        return current();
    }

    @NotNull
    Optional<StudyFrame> current()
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
