package io.github.saharshpoddarorg.personaldigitalplatform.cli.command;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.RecapRequest;
import org.jetbrains.annotations.NotNull;

public record LookupCommand(@NotNull RecapRequest request) implements RecapCommand
{
}
