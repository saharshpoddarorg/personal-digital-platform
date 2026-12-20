package io.github.saharshpoddarorg.personaldigitalplatform.sample;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.SelectNote;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void missingHomeKeepsNotesReadableWithoutEnablingEitherWriter(@TempDir Path notes)
            throws IOException, NoteAccessFailure
    {
        Files.writeString(notes.resolve("example.md"), "# Example");
        setHome(null);
        var sample = new SampleStudy(notes);

        assertTrue(sample.checkpoints().isEmpty());
        assertTrue(sample.source().enhancementTarget().isEmpty());
        var request = new SelectNote(new NoteReference("example.md"));
        var study = sample.source().prepareForStudy(request, ExecutionMode.NON_AI);
        assertInstanceOf(NoteFound.class, study.result());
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
