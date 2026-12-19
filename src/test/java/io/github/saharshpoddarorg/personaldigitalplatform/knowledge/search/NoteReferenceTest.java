package io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NoteReferenceTest
{

    @Test
    void rejectsNull()
    {
        assertThrows(NullPointerException.class, () -> new NoteReference(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t", "\u2003"})
    void rejectsBlankText(String value)
    {
        assertThrows(IllegalArgumentException.class, () -> new NoteReference(value));
    }

    @Test
    void preservesWhitespaceAroundNonblankText()
    {
        String value = " note.md ";
        assertEquals(value, new NoteReference(value)
                .value());
    }
}
