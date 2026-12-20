package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyCheckpoints;
import org.jetbrains.annotations.NotNull;

/** Management and recovery commands use separate whitespace-delimited arguments. */
public final class CheckpointCommandParser
{

    private final String[] parts;

    public CheckpointCommandParser(@NotNull String @NotNull [] parts)
    {
        this.parts = parts.clone();
    }

    @NotNull
    public RecapCommand parse() throws InvalidInput
    {
        if (RecapCommandSyntax.SAVES.equals(parts[0]) ||
                RecapCommandSyntax.INSPECT.equals(parts[0]) ||
                RecapCommandSyntax.DELETE.equals(parts[0])) {
            return parseCheckpointManagement();
        }
        return parseCheckpointRecovery();
    }

    @NotNull
    private RecapCommand parseCheckpointManagement() throws InvalidInput
    {
        if (RecapCommandSyntax.SAVES.equals(parts[0]) && parts.length == 1) {
            return new RecapCommand.ListSaves();
        }
        if (RecapCommandSyntax.INSPECT.equals(parts[0]) && parts.length == 2) {
            return new RecapCommand.Inspect(parts[1]);
        }
        if (RecapCommandSyntax.DELETE.equals(parts[0]) &&
                (parts.length == 2 ||
                        (parts.length == 3 && RecapCommandSyntax.CONFIRM.equals(parts[2])))) {
            return new RecapCommand.Delete(parts[1], parts.length == 3);
        }
        throw new InvalidInput(InputProblem.INVALID_CHECKPOINT);
    }

    @NotNull
    private RecapCommand parseCheckpointRecovery() throws InvalidInput
    {
        if (parts.length == 4 &&
                RecapCommandSyntax.OUTER.equals(parts[0]) &&
                RecapCommandSyntax.WITHOUT_DRAFT.equals(parts[3]) &&
                CommandNumber.SESSION.matches(parts[2])) {
            return new RecapCommand.Recover(
                    parts[1],
                    CommandNumber.SESSION.parse(parts[2]),
                    StudyCheckpoints.RecoveryMode.OUTER_WITHOUT_DRAFT);
        }
        if (parts.length == 3 && CommandNumber.SESSION.matches(parts[2])) {
            var kind = switch (parts[0]) {
                case RecapCommandSyntax.REOPEN -> StudyCheckpoints.RecoveryMode.FRESH;
                case RecapCommandSyntax.RECOVER -> StudyCheckpoints.RecoveryMode.EXACT;
                case RecapCommandSyntax.OUTER -> StudyCheckpoints.RecoveryMode.OUTER;
                default -> throw new InvalidInput(InputProblem.INVALID_CHECKPOINT);
            };
            return new RecapCommand.Recover(
                    parts[1],
                    CommandNumber.SESSION.parse(parts[2]),
                    kind);
        }
        throw new InvalidInput(InputProblem.INVALID_CHECKPOINT);
    }
}
