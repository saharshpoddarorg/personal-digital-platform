package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapNavigation.Visit;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Optional;

/** One CLI invocation. Session numbers are stable until the process exits. */
final class ExplorationSessions
{

    private final List<ExplorationSession> sessions = new ArrayList<>();
    private int activeNumber;
    private final Map<Integer, Outcome> closedSessions = new HashMap<>();

    enum Outcome
    {
        COMPLETED,
        ABANDONED
    }

    @NotNull
    Map<Integer, Outcome> outcomes()
    {
        return Map.copyOf(closedSessions);
    }

    void closeActiveSession(@NotNull Outcome outcome)
    {
        closedSessions.put(activeNumber, outcome);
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

    boolean isClosed(int number)
    {
        return closedSessions.containsKey(number);
    }

    @NotNull
    String sessionStatus(int number)
    {
        if (isClosed(number)) {
            return closedSessions.get(number).name();
        }
        return number == activeNumber ? "ACTIVE" : "SUSPENDED";
    }

    ExplorationSessions()
    {
        startNewSession();
    }

    @NotNull
    List<ExplorationSession> allSessions()
    {
        return List.copyOf(sessions);
    }

    void startNewSession()
    {
        sessions.add(new ExplorationSession());
        activeNumber = sessions.size();
    }

    /** Replace the whole session so new forms of retained state also start empty by default. */
    void restartActiveSession()
    {
        var fresh = new ExplorationSession();
        active().objectiveLabel().ifPresent(fresh::setObjectiveLabel);
        sessions.set(activeNumber - 1, fresh);
    }

    static boolean containsSessionNumber(int number, int count)
    {
        return number >= 1 && number <= count;
    }

    boolean switchTo(int number)
    {
        if (isClosed(number) || !containsSessionNumber(number, sessions.size())) {
            return false;
        }
        activeNumber = number;
        return true;
    }

    @NotNull
    ExplorationSession active()
    {
        return sessions.get(activeNumber - 1);
    }

    int activeNumber()
    {
        return activeNumber;
    }

    @NotNull
    List<@NotNull Optional<Visit>> currentVisitsBySession()
    {
        return sessions.stream().map(session -> session.navigation().currentVisit()).toList();
    }

    int count()
    {
        return sessions.size();
    }
}
