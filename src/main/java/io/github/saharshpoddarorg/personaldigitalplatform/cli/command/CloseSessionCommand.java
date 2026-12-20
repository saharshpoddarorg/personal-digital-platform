package io.github.saharshpoddarorg.personaldigitalplatform.cli.command;

import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionOutcome;
import org.jetbrains.annotations.NotNull;

public record CloseSessionCommand(@NotNull SessionOutcome outcome, boolean confirmed) implements ExplorationCommand
{
}
