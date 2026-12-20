package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import org.jetbrains.annotations.NotNull;

/** The command language shared by terminal input, prompts and displayed references. */
final class RecapCommandSyntax
{

    private static final String COMMAND_PREFIX = "/";

    static final String REFERENCE_PREFIX = "ref:";
    static final String ON = "on";
    static final String OFF = "off";
    static final String CONFIRM = "confirm";

    static final String REVISE = COMMAND_PREFIX + "revise";
    static final String REVEAL = COMMAND_PREFIX + "reveal";
    static final String NEXT = COMMAND_PREFIX + "next";
    static final String SKIP = COMMAND_PREFIX + "skip";
    static final String RECAP = COMMAND_PREFIX + "recap";
    static final String RESUME = COMMAND_PREFIX + "resume";

    static final String ANSWER = COMMAND_PREFIX + "answer";
    static final String SUGGESTIONS = COMMAND_PREFIX + "suggestions";
    static final String OBJECTIVE = COMMAND_PREFIX + "objective";
    static final String RESTART = COMMAND_PREFIX + "restart";
    static final String SWITCH = COMMAND_PREFIX + "switch";
    static final String REVIEW = COMMAND_PREFIX + "review";
    static final String APPROVE = COMMAND_PREFIX + "approve";
    static final String REJECT = COMMAND_PREFIX + "reject";
    static final String APPLY = COMMAND_PREFIX + "apply";
    static final String ENHANCE = COMMAND_PREFIX + "enhance";
    static final String EDIT = COMMAND_PREFIX + "edit";
    static final String SHOW_DRAFT = COMMAND_PREFIX + "draft";
    static final String DISCARD_DRAFT = COMMAND_PREFIX + "discard-draft";
    static final String REFRESH = COMMAND_PREFIX + "refresh";
    static final String BACK = COMMAND_PREFIX + "back";
    static final String HISTORY = COMMAND_PREFIX + "history";
    static final String NEW = COMMAND_PREFIX + "new";
    static final String SESSIONS = COMMAND_PREFIX + "sessions";
    static final String COMPLETE = COMMAND_PREFIX + "complete";
    static final String ABANDON = COMMAND_PREFIX + "abandon";
    static final String WITHOUT_DRAFT = "without-draft";
    static final String OUTER = COMMAND_PREFIX + "outer";
    static final String SAVES = COMMAND_PREFIX + "saves";
    static final String INSPECT = COMMAND_PREFIX + "inspect";
    static final String DELETE = COMMAND_PREFIX + "delete";
    static final String RECOVER = COMMAND_PREFIX + "recover";
    static final String REOPEN = COMMAND_PREFIX + "reopen";
    static final String PAUSE = COMMAND_PREFIX + "pause";
    static final String RESTORE = COMMAND_PREFIX + "restore";
    static final String DONE = COMMAND_PREFIX + "done";

    private static final String OTHER_COMMAND = "Other";

    private RecapCommandSyntax()
    {
    }

    static boolean requestsAnotherTopic(@NotNull String line)
    {
        return line.strip()
                .equalsIgnoreCase(OTHER_COMMAND);
    }

    @NotNull
    static String formatReference(@NotNull NoteReference reference)
    {
        return REFERENCE_PREFIX + reference.value();
    }
}
