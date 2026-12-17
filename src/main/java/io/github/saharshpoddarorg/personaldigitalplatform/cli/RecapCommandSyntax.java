package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommand.ExplorationAction;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

/** The command language shared by terminal input, prompts and displayed references. */
final class RecapCommandSyntax
{

    static final String REFERENCE_PREFIX = "ref:";
    static final String OBJECTIVE = "/objective";
    static final String RESTART = "/restart";
    static final String CONFIRM = "confirm";
    static final String SWITCH = "/switch";
    static final String SHOW_DRAFT = "/draft";
    static final String DISCARD_DRAFT = "/discard-draft";
    static final String REFRESH = "/refresh";
    static final String BACK = "/back";
    static final String HISTORY = "/history";
    static final String NEW = "/new";
    static final String SESSIONS = "/sessions";
    static final String DONE = "/done";

    static final Map<String, ExplorationAction> ACTIONS = Map.of(
            OBJECTIVE, ExplorationAction.SHOW_OBJECTIVE,
            RESTART, ExplorationAction.PREVIEW_RESTART,
            SHOW_DRAFT, ExplorationAction.SHOW_DRAFT,
            DISCARD_DRAFT, ExplorationAction.DISCARD_DRAFT,
            REFRESH, ExplorationAction.REFRESH,
            BACK, ExplorationAction.BACK,
            HISTORY, ExplorationAction.HISTORY,
            NEW, ExplorationAction.NEW,
            SESSIONS, ExplorationAction.SESSIONS,
            DONE, ExplorationAction.DONE);

    private static final String OTHER_COMMAND = "Other";

    private RecapCommandSyntax()
    {
    }

    static boolean requestsAnotherTopic(@NotNull String line)
    {
        return line.strip().equalsIgnoreCase(OTHER_COMMAND);
    }

    @NotNull
    static String formatReference(@NotNull NoteReference reference)
    {
        return REFERENCE_PREFIX + reference.value();
    }
}
