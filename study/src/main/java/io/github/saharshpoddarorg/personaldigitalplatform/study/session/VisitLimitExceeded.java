package io.github.saharshpoddarorg.personaldigitalplatform.study.session;

/** A new visit would exceed this session's history budget. No state was changed. */
public final class VisitLimitExceeded extends IllegalStateException
{
    public VisitLimitExceeded()
    {
        super("Visit limit reached");
    }
}
