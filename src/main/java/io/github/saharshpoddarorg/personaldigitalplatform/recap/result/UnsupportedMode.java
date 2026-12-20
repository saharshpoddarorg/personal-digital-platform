package io.github.saharshpoddarorg.personaldigitalplatform.recap.result;

import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import org.jetbrains.annotations.NotNull;

public record UnsupportedMode(@NotNull ExecutionMode mode) implements RecapResult
{
}
