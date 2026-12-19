package io.github.saharshpoddarorg.personaldigitalplatform.sample;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ResourceLock(Resources.SYSTEM_PROPERTIES)
class SampleStudyTest
{

    private static final String USER_HOME = "user.home";
    private final String originalHome = System.getProperty(USER_HOME);

    @AfterEach
    void restoreHome()
    {
        setHome(originalHome);
    }

    @Test
    void resolvesTheCurrentHomeEachTime(@TempDir Path directory)
    {
        setHome(directory.toString());
        assertEquals(directory.resolve(".pdp-study"), SampleStudy.saveDirectory());

        Path other = directory.resolve("other");
        setHome(other.toString());
        assertEquals(other.resolve(".pdp-study"), SampleStudy.saveDirectory());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "relative", "bad\0path"})
    void unusableHomeCannotRedirectSavesIntoTheWorkingDirectory(String home)
    {
        setHome(home);
        assertThrows(IllegalStateException.class, SampleStudy::saveDirectory);
    }

    private static void setHome(String home)
    {
        if (home == null) {
            System.clearProperty(USER_HOME);
        }
        else {
            System.setProperty(USER_HOME, home);
        }
    }
}
