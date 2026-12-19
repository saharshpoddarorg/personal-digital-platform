package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecapOptionsTest
{

    @Test
    void defaultsToQuickLookupWithoutAi()
    {
        assertEquals(Optional.of(new RecapOptions(ExecutionMode.NON_AI, false)),
                RecapOptions.parse(new String[0]));
    }

    @Test
    void recognizesModesInEitherOrderAndLeavesAvailabilityToTheWorkflow()
    {
        var expected = Optional.of(new RecapOptions(ExecutionMode.AGENT_LED, true));
        assertEquals(expected, RecapOptions.parse(new String[]{"--explore", "--mode=AGENT_LED"}));
        assertEquals(expected, RecapOptions.parse(new String[]{"--mode=AGENT_LED", "--explore"}));
    }

    @ParameterizedTest
    @ValueSource(strings = {"--mode=", "--mode=UNKNOWN", "/refresh", "--other"})
    void rejectsInvalidOptions(String argument)
    {
        assertTrue(RecapOptions.parse(new String[]{argument})
                .isEmpty());
    }

    @Test
    void rejectsRepeatedModeEvenIfIdentical()
    {
        assertTrue(RecapOptions.parse(new String[]{"--mode=NON_AI", "--mode=NON_AI"})
                .isEmpty());
    }
}
