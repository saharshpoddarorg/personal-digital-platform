package io.github.saharshpoddarorg.personaldigitalplatform.study.session;

/** The proposed visit cannot be retained. The previous history and path are intact. */
public final class VisitFieldExceeded extends IllegalStateException
{
    private static final long serialVersionUID = 1L;

    public VisitFieldExceeded()
    {
        super("Visit field too large");
    }
}
