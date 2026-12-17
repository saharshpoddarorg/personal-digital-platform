package io.github.saharshpoddarorg.personaldigitalplatform.text;

/** Separators for host-native output and text with a fixed line format. */
public final class LineEndings
{

    /** The line separator of the running JVM. */
    public static final String SYSTEM = System.lineSeparator();

    /** A single line feed, independent of the host. */
    public static final String LF = "\n";

    private LineEndings()
    {
    }
}
