package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapReader.RecapNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecapSourceIsolationTest
{

    @ParameterizedTest
    @ValueSource(strings = {"", "/done\n"})
    void exitingDoesNotRequireSourceAccess(String input)
    {
        var source = new RecapCliSource(workflow("Unused", () -> {}), () -> {
            throw new AssertionError("Exit must not check source access");
        });
        var cli = new RecapCliHarness();

        assertEquals(0, cli.run(source, new Scanner(input), "--explore"));
        assertEquals("", cli.diagnostics());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/draft", "/history", "/sessions", "/back", "/switch 1", "/refresh", "ref:one.md",
            "/objective", "/restart confirm"})
    void revocationDuringInputStopsOnlyTheAffectedRun(String action)
    {
        var first = new RecapCliHarness();
        var second = new RecapCliHarness();
        var allowed = new AtomicBoolean(true);
        var reads = new AtomicInteger();
        var a = new RecapCliSource(workflow("Alpha", reads::incrementAndGet), allowed::get);
        var b = new RecapCliSource(workflow("Beta", () -> {}), () -> true);

        // Pause B with a draft while A loses permission, then return to B.
        var input = twoInputs("ref:one.md\n/draft Keep B\n", () -> {
            var commands = twoInputs("ref:one.md\n/draft Secret A\n/objective Goal A\n",
                    () -> allowed.set(false), action + "\n/draft\n");
            assertEquals(1, first.run(a, commands, "--explore"));
        }, "/draft\n/history\n/done\n");

        assertEquals(0, second.run(b, input, "--explore"));
        assertEquals(1, reads.get());
        assertTrue(first.diagnostics().contains("Access denied"));
        assertFalse(first.transcript().contains("Secret A"));
        assertFalse(first.transcript().contains("Restarted session"));
        assertEquals(1, first.transcript().lines().filter(line -> line.contains("Goal A")).count());
        assertEquals(1, first.transcript().split("Alpha", -1).length - 1);
        assertTrue(second.transcript().contains("Keep B"));
        assertTrue(second.transcript().contains("Note: Beta"));
        assertFalse(second.transcript().contains("Alpha"));
        assertEquals("", second.diagnostics());
    }

    @Test
    void revocationDuringReadSuppressesTheResult()
    {
        var allowed = new AtomicBoolean(true);
        var source = new RecapCliSource(workflow("Private title", () -> allowed.set(false)), allowed::get);
        var cli = new RecapCliHarness();
        assertEquals(1, cli.run(source, new Scanner("ref:one.md\n")));
        assertFalse(cli.transcript().contains("Private title"));
        assertTrue(cli.diagnostics().contains("Access denied"));
    }

    private static RecapWorkflow workflow(String title, Runnable onRead)
    {
        return new RecapWorkflow(topic -> { throw new AssertionError(topic); }, reference -> {
            onRead.run();
            return Optional.of(new RecapNote(title, reference.value(), Optional.empty()));
        });
    }

    private static Scanner twoInputs(String before, Runnable between, String after)
    {
        var step = new AtomicInteger();
        return new Scanner(buffer -> switch (step.getAndIncrement()) {
            case 0 -> {
                buffer.put(before);
                yield before.length();
            }
            case 1 -> {
                between.run();
                buffer.put(after);
                yield after.length();
            }
            default -> -1;
        });
    }
}
