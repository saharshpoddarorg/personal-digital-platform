package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchNotes;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecapSessionSwitcherTest
{

    @Test
    void invalidSwitchKeepsTheNewSessionAndValidSwitchRestoresTheFirst()
    {
        var sessions = new RecapSessionSwitcher();
        var first = sessions.active();
        first.navigation().visit(new RecapView.Search(new SearchNotes("example"), new SearchResults(List.of())));
        sessions.startNewSession();
        var second = sessions.active();

        assertFalse(sessions.switchTo(3));
        assertSame(second, sessions.active());
        assertTrue(second.navigation().history().isEmpty());
        assertTrue(sessions.switchTo(1));
        assertSame(first, sessions.active());
        assertTrue(first.navigation().current().isPresent());
    }
}
