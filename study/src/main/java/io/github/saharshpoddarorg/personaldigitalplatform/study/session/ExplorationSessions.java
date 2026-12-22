package io.github.saharshpoddarorg.personaldigitalplatform.study.session;

import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionOutcome;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.Visit;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.FocusTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RevisionResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** A set of explorations with stable session numbers. */
public final class ExplorationSessions
{

    @NotNull private final List<ExplorationSession> sessions = new ArrayList<>();
    private final int capacity;
    @NotNull private final VisitLimits limits;
    private int activeNumber;
    @NotNull private final Map<Integer, SessionOutcome> closedSessions = new HashMap<>();

    @NotNull
    @Unmodifiable
    public Map<Integer, SessionOutcome> outcomes()
    {
        return Map.copyOf(closedSessions);
    }

    public void closeActiveSession(@NotNull SessionOutcome outcome)
    {
        requireSpace();
        closedSessions.put(activeNumber, outcome);
        sessions.set(activeNumber - 1, new ExplorationSession(limits));
        appendSession();
    }

    /** Apply outcomes only after all referenced slots have been restored and the active one selected. */
    public void restoreOutcomes(@NotNull Map<Integer, SessionOutcome> outcomes)
    {
        for (int number : outcomes.keySet()) {
            if (!containsSessionNumber(number, sessions.size())) {
                throw new IllegalArgumentException("Unknown session number");
            }
            if (number == activeNumber) {
                throw new IllegalArgumentException("Closed active session");
            }
        }
        closedSessions.putAll(outcomes);
    }

    private boolean isClosed(int number)
    {
        return closedSessions.containsKey(number);
    }

    @NotNull
    public Optional<SessionOutcome> closedOutcome(int number)
    {
        return Optional.ofNullable(closedSessions.get(number));
    }

    public ExplorationSessions()
    {
        this(Integer.MAX_VALUE);
    }

    public ExplorationSessions(int capacity)
    {
        this(capacity, Integer.MAX_VALUE);
    }

    public ExplorationSessions(int capacity, int visitCapacity)
    {
        this(capacity, new VisitLimits(visitCapacity));
    }

    public ExplorationSessions(int capacity, @NotNull VisitLimits limits)
    {
        if (capacity < 1) {
            throw new IllegalArgumentException("A session collection needs an active slot");
        }
        this.capacity = capacity;
        this.limits = limits;
        appendSession();
    }

    public boolean canStartSession()
    {
        return count() < capacity;
    }

    private void requireSpace()
    {
        if (!canStartSession()) {
            throw new IllegalStateException("Session limit reached");
        }
    }

    @NotNull
    @Unmodifiable
    public List<ExplorationSession> allSessions()
    {
        return List.copyOf(sessions);
    }

    public void startNewSession()
    {
        requireSpace();
        appendSession();
    }

    private void appendSession()
    {
        sessions.add(new ExplorationSession(limits));
        activeNumber = sessions.size();
    }

    /** Replace the whole session so new forms of retained state also start empty by default. */
    public void restartActiveSession()
    {
        var fresh = new ExplorationSession(limits);
        active().objectiveLabel()
                .ifPresent(fresh::setObjectiveLabel);
        sessions.set(activeNumber - 1, fresh);
    }

    public static boolean containsSessionNumber(int number, int count)
    {
        return number >= 1 && number <= count;
    }

    /** Leave both sessions untouched if the requested exercise is unavailable. */
    @NotNull
    public RevisionReturnResult resumeRevision(int number)
    {
        if (!canActivate(number)) {
            return RevisionReturnResult.UNAVAILABLE_SESSION;
        }
        if (sessions.get(number - 1).revision().resume() != RevisionResult.UPDATED) {
            return RevisionReturnResult.NO_REVISION;
        }
        activeNumber = number;
        return RevisionReturnResult.RESUMED;
    }

    private boolean canActivate(int number)
    {
        return !isClosed(number) && containsSessionNumber(number, sessions.size());
    }

    public boolean switchTo(int number)
    {
        if (!canActivate(number)) {
            return false;
        }
        activeNumber = number;
        return true;
    }

    @NotNull
    public ExplorationSession active()
    {
        return sessions.get(activeNumber - 1);
    }

    @NotNull
    public FocusTransition focus()
    {
        return new FocusTransition(activeNumber(), active().currentView());
    }

    public int activeNumber()
    {
        return activeNumber;
    }

    @NotNull
    @Unmodifiable
    public List<@NotNull Optional<Visit>> currentVisitsBySession()
    {
        return sessions.stream()
                .map(ExplorationSession::navigation)
                .map(RecapNavigation::currentVisit)
                .toList();
    }

    public int count()
    {
        return sessions.size();
    }
}
