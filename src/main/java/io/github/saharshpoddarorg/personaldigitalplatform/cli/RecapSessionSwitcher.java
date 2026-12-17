package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapNavigation.Visit;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** One CLI invocation. Session numbers are stable until the process exits. */
final class RecapSessionSwitcher
{

    private final List<RecapCliSession> sessions = new ArrayList<>();
    private int activeNumber;

    RecapSessionSwitcher()
    {
        startNewSession();
    }

    @NotNull
    List<RecapCliSession> allSessions()
    {
        return List.copyOf(sessions);
    }

    void startNewSession()
    {
        sessions.add(new RecapCliSession());
        activeNumber = sessions.size();
    }

    /** Replace the whole session so new forms of retained state also start empty by default. */
    void restartActiveSession()
    {
        var fresh = new RecapCliSession();
        active().objectiveLabel().ifPresent(fresh::setObjectiveLabel);
        sessions.set(activeNumber - 1, fresh);
    }

    boolean switchTo(int number)
    {
        if (!NumberedChoices.contains(number, sessions.size())) {
            return false;
        }
        activeNumber = number;
        return true;
    }

    @NotNull
    RecapCliSession active()
    {
        return sessions.get(activeNumber - 1);
    }

    int activeNumber()
    {
        return activeNumber;
    }

    @NotNull
    List<@NotNull Optional<Visit>> focuses()
    {
        return sessions.stream().map(session -> session.navigation().focus()).toList();
    }

    int count()
    {
        return sessions.size();
    }
}
