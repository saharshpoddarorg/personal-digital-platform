package io.github.saharshpoddarorg.personaldigitalplatform.cli.command;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import org.jetbrains.annotations.NotNull;

/** The command language shared by terminal input, prompts and displayed references. */
public final class RecapCommandSyntax
{

    private static final String COMMAND_PREFIX = "/";

    public static final String REFERENCE_PREFIX = "ref:";
    public static final String ON = "on";
    public static final String OFF = "off";
    public static final String CONFIRM = "confirm";

    public static final String REVISE = COMMAND_PREFIX + "revise";
    public static final String REVEAL = COMMAND_PREFIX + "reveal";
    public static final String NEXT = COMMAND_PREFIX + "next";
    public static final String SKIP = COMMAND_PREFIX + "skip";
    public static final String RECAP = COMMAND_PREFIX + "recap";
    public static final String RESUME = COMMAND_PREFIX + "resume";

    public static final String ANSWER = COMMAND_PREFIX + "answer";
    public static final String SUGGESTIONS = COMMAND_PREFIX + "suggestions";
    public static final String OBJECTIVE = COMMAND_PREFIX + "objective";
    public static final String RESTART = COMMAND_PREFIX + "restart";
    public static final String SWITCH = COMMAND_PREFIX + "switch";
    public static final String REVIEW = COMMAND_PREFIX + "review";
    public static final String APPROVE = COMMAND_PREFIX + "approve";
    public static final String REJECT = COMMAND_PREFIX + "reject";
    public static final String APPLY = COMMAND_PREFIX + "apply";
    public static final String ENHANCE = COMMAND_PREFIX + "enhance";
    public static final String EDIT = COMMAND_PREFIX + "edit";
    public static final String SHOW_DRAFT = COMMAND_PREFIX + "draft";
    public static final String DISCARD_DRAFT = COMMAND_PREFIX + "discard-draft";
    public static final String REFRESH = COMMAND_PREFIX + "refresh";
    public static final String BACK = COMMAND_PREFIX + "back";
    public static final String HISTORY = COMMAND_PREFIX + "history";
    public static final String NEW = COMMAND_PREFIX + "new";
    public static final String SESSIONS = COMMAND_PREFIX + "sessions";
    public static final String COMPLETE = COMMAND_PREFIX + "complete";
    public static final String ABANDON = COMMAND_PREFIX + "abandon";
    public static final String WITHOUT_DRAFT = "without-draft";
    public static final String OUTER = COMMAND_PREFIX + "outer";
    public static final String SAVES = COMMAND_PREFIX + "saves";
    public static final String INSPECT = COMMAND_PREFIX + "inspect";
    public static final String DELETE = COMMAND_PREFIX + "delete";
    public static final String RECOVER = COMMAND_PREFIX + "recover";
    public static final String REOPEN = COMMAND_PREFIX + "reopen";
    public static final String PAUSE = COMMAND_PREFIX + "pause";
    public static final String RESTORE = COMMAND_PREFIX + "restore";
    public static final String DONE = COMMAND_PREFIX + "done";

    private static final String OTHER_COMMAND = "Other";

    private RecapCommandSyntax()
    {
    }

    public static boolean requestsAnotherTopic(@NotNull String line)
    {
        return line.strip()
                .equalsIgnoreCase(OTHER_COMMAND);
    }

    @NotNull
    public static String formatReference(@NotNull NoteReference reference)
    {
        return REFERENCE_PREFIX + reference.value();
    }
}
