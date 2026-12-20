package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch.NoteMatch;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** One exploration. Popping a snapshot leaves its visit in the history. */
final class RecapNavigation
{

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

    void removeEnhancements()
    {
        path.removeIf(StudyFrame.Enhancement.class::isInstance);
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
        if (path.peek() instanceof RecapView.Search search) {
            return search.result().matches();
        }
        return List.of();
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
