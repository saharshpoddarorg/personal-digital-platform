package io.github.saharshpoddarorg.personaldigitalplatform.cli.input;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.DeleteSaveCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.InspectSaveCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.ListSavesCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecapCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecapCommandSyntax;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecoverSessionCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.RecoveryMode;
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
        if (parts.length == 0) {
            throw new InvalidInput(InputProblem.INVALID_CHECKPOINT);
        }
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
            return new ListSavesCommand();
        }
        if (RecapCommandSyntax.INSPECT.equals(parts[0]) && parts.length == 2) {
            return new InspectSaveCommand(parts[1]);
        }
        if (RecapCommandSyntax.DELETE.equals(parts[0]) &&
                (parts.length == 2 ||
                        (parts.length == 3 && RecapCommandSyntax.CONFIRM.equals(parts[2])))) {
            return new DeleteSaveCommand(parts[1], parts.length == 3);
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
            return new RecoverSessionCommand(
                    parts[1],
                    CommandNumber.SESSION.parse(parts[2]),
                    RecoveryMode.OUTER_WITHOUT_DRAFT);
        }
        if (parts.length == 3 && CommandNumber.SESSION.matches(parts[2])) {
            var kind = switch (parts[0]) {
                case RecapCommandSyntax.REOPEN -> RecoveryMode.FRESH;
                case RecapCommandSyntax.RECOVER -> RecoveryMode.EXACT;
                case RecapCommandSyntax.OUTER -> RecoveryMode.OUTER;
                default -> throw new InvalidInput(InputProblem.INVALID_CHECKPOINT);
            };
            return new RecoverSessionCommand(
                    parts[1],
                    CommandNumber.SESSION.parse(parts[2]),
                    kind);
        }
        throw new InvalidInput(InputProblem.INVALID_CHECKPOINT);
    }
}
