package io.github.saharshpoddarorg.personaldigitalplatform.cli.command;

import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.ReviewEnhancement;
import org.jetbrains.annotations.NotNull;

public record ReviewEnhancementCommand(@NotNull ReviewEnhancement request) implements ExplorationCommand
{
}
