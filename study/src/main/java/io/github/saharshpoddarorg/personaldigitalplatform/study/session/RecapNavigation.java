package io.github.saharshpoddarorg.personaldigitalplatform.study.session;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.EnhancementFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RevisionFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SearchView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.StudyFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.Visit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** One exploration. Popping a snapshot leaves its visit in the history. */
public final class RecapNavigation
{

    @NotNull private final ArrayDeque<StudyFrame> path = new ArrayDeque<>();
    @NotNull private final List<Visit> visits = new ArrayList<>();

    @NotNull private final VisitLimits limits;

    public RecapNavigation()
    {
        this(Integer.MAX_VALUE);
    }

    public RecapNavigation(int visitCapacity)
    {
        this(new VisitLimits(visitCapacity));
    }

    public RecapNavigation(@NotNull VisitLimits limits)
    {
        this.limits = limits;
    }

    /** Version 1 persists the current frame first, then successive Back destinations. */
    @NotNull
    @Unmodifiable
    public List<StudyFrame> framesFromCurrent()
    {
        return List.copyOf(path);
    }

    public void restore(@NotNull List<StudyFrame> frames, @NotNull List<Visit> history)
    {
        if (!path.isEmpty() || !visits.isEmpty() || frames.size() > history.size()
                || history.size() > limits.capacity() || !history.stream().allMatch(limits::accepts)) {
            throw new IllegalArgumentException("Invalid navigation state");
        }
        path.addAll(frames);
        visits.addAll(history);
    }

    public void removeEnhancements()
    {
        path.removeIf(EnhancementFrame.class::isInstance);
    }

    public void visit(@NotNull StudyFrame frame)
    {
        if (visits.size() >= limits.capacity()) {
            throw new VisitLimitExceeded();
        }
        var visit = Visit.from(frame);
        if (!limits.accepts(visit)) {
            throw new VisitFieldExceeded();
        }
        path.push(frame);
        visits.add(visit);
    }

    @NotNull
    public Optional<StudyFrame> back()
    {
        path.poll();
        return current();
    }

    /** Unwind only after locating a revision. A failed resume must leave the path intact. */
    @NotNull
    public Optional<StudyFrame> resumeRevision()
    {
        if (path.stream().noneMatch(RevisionFrame.class::isInstance)) {
            return Optional.empty();
        }
        while (!(path.peek() instanceof RevisionFrame)) {
            path.pop();
        }
        return current();
    }

    @NotNull
    public Optional<StudyFrame> current()
    {
        return Optional.ofNullable(path.peek());
    }

    @NotNull
    public List<@NotNull NoteMatch> currentChoices()
    {
        if (path.peek() instanceof SearchView search) {
            return search.result().matches();
        }
        return List.of();
    }

    @NotNull
    public Optional<Visit> currentVisit()
    {
        return current().map(Visit::from);
    }

    @NotNull
    @Unmodifiable
    public List<@NotNull Visit> history()
    {
        return List.copyOf(visits);
    }
}
