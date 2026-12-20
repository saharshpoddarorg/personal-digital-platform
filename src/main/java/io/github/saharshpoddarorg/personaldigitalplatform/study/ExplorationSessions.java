package io.github.saharshpoddarorg.personaldigitalplatform.study;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;


/** A set of explorations with stable session numbers. */
public final class ExplorationSessions
{

    @NotNull private final List<ExplorationSession> sessions = new ArrayList<>();
    private int activeNumber;
    @NotNull private final Map<Integer, Outcome> closedSessions = new HashMap<>();

    public enum Outcome
    {

        COMPLETED,
        ABANDONED
    }

    @NotNull
    @Unmodifiable
    public Map<Integer, Outcome> outcomes()
    {
        return Map.copyOf(closedSessions);
    }

    public void closeActiveSession(@NotNull Outcome outcome)
    {
        closedSessions.put(activeNumber, Objects.requireNonNull(outcome, "outcome"));
        sessions.set(activeNumber - 1, new ExplorationSession());
        startNewSession();
    }

    void restoreOutcomes(@NotNull Map<Integer, Outcome> outcomes)
    {
        if (outcomes.containsKey(activeNumber)) {
            throw new IllegalArgumentException("Closed active session");
        }
        closedSessions.putAll(outcomes);
    }

    private boolean isClosed(int number)
    {
        return closedSessions.containsKey(number);
    }

    @NotNull
    public Optional<Outcome> closedOutcome(int number)
    {
        return Optional.ofNullable(closedSessions.get(number));
    }

    public ExplorationSessions()
    {
        startNewSession();
    }

    @NotNull
    @Unmodifiable
    public List<ExplorationSession> allSessions()
    {
        return List.copyOf(sessions);
    }

    public void startNewSession()
    {
        sessions.add(new ExplorationSession());
        activeNumber = sessions.size();
    }

    /** Replace the whole session so new forms of retained state also start empty by default. */
    public void restartActiveSession()
    {
        var fresh = new ExplorationSession();
        active().objectiveLabel()
                .ifPresent(fresh::setObjectiveLabel);
        sessions.set(activeNumber - 1, fresh);
    }

    public static boolean containsSessionNumber(int number, int count)
    {
        return number >= 1 && number <= count;
    }

    public enum RevisionReturn
    {

        RESUMED,
        UNAVAILABLE_SESSION,
        NO_REVISION
    }

    /** Leave both sessions untouched if the requested exercise is unavailable. */
    @NotNull
    public RevisionReturn resumeRevision(int number)
    {
        if (!canActivate(number)) {
            return RevisionReturn.UNAVAILABLE_SESSION;
        }
        if (sessions.get(number - 1).revision().resume() != SessionRevision.Result.UPDATED) {
            return RevisionReturn.NO_REVISION;
        }
        activeNumber = number;
        return RevisionReturn.RESUMED;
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
    public StudyTransition.Focus focus()
    {
        return new StudyTransition.Focus(activeNumber(), active().currentView());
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
