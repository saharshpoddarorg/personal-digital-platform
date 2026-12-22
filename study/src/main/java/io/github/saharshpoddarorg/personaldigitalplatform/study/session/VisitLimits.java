package io.github.saharshpoddarorg.personaldigitalplatform.study.session;

import io.github.saharshpoddarorg.personaldigitalplatform.study.model.Visit;
import org.jetbrains.annotations.NotNull;

import java.util.function.Predicate;

/** Shared by every session in one run. Storage adapters may restrict permanent history fields. */
public record VisitLimits(int capacity, @NotNull Predicate<Visit> admission)
{
    public VisitLimits
    {
        if (capacity < 1) {
            throw new IllegalArgumentException("Visit capacity must be positive");
        }
    }

    public boolean accepts(@NotNull Visit visit)
    {
        return admission.test(visit);
    }

    public VisitLimits(int capacity)
    {
        this(capacity, _ -> true);
    }
}
