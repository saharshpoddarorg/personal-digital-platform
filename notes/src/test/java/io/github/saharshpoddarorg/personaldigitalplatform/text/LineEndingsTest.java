package io.github.saharshpoddarorg.personaldigitalplatform.text;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LineEndingsTest
{

    @Test
    void mixedBreaksKeepEmptyLinesAndIndentation()
    {
        var crlf = new LineEndings("\r\n");
        String mixed = "a\r\n\r  b\n";
        String expected = "a\r\n\r\n  b\r\n";
        assertEquals(expected, crlf.normalize(mixed));
        assertEquals(expected, crlf.normalize(expected));
        assertEquals("a\n\n  b\n", LineEndings.LF.normalize(mixed));
        assertEquals("a\nb", LineEndings.LF.normalize("a\rb"));
        assertEquals("", crlf.normalize(""));
    }

    @Test
    void rejectsNonSeparators()
    {
        assertThrows(IllegalArgumentException.class, () -> new LineEndings(""));
        assertThrows(IllegalArgumentException.class, () -> new LineEndings("\n\n"));
    }
}
