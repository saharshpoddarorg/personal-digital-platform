package io.github.saharshpoddarorg.personaldigitalplatform.study.activity;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.RecapRequest;
import org.jetbrains.annotations.NotNull;

public record LookupActivity(@NotNull RecapRequest request) implements StudyActivity
{
}
