package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommand.ExplorationAction;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.RecapCommand.RevisionAction;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

/** The command language shared by terminal input, prompts and displayed references. */
final class RecapCommandSyntax
{

    static final String REVISE = "/revise";
    static final String REVEAL = "/reveal";
    static final String NEXT = "/next";
    static final String SKIP = "/skip";
    static final String RECAP = "/recap";
    static final String RESUME = "/resume";
    static final String ANSWER = "/answer";
    static final String REFERENCE_PREFIX = "ref:";
    static final String SUGGESTIONS = "/suggestions";
    static final String ON = "on";
    static final String OFF = "off";
    static final String OBJECTIVE = "/objective";
    static final String RESTART = "/restart";
    static final String CONFIRM = "confirm";
    static final String SWITCH = "/switch";
    static final String REVIEW = "/review";
    static final String APPROVE = "/approve";
    static final String REJECT = "/reject";
    static final String APPLY = "/apply";
    static final String ENHANCE = "/enhance";
    static final String EDIT = "/edit";
    static final String SHOW_DRAFT = "/draft";
    static final String DISCARD_DRAFT = "/discard-draft";
    static final String REFRESH = "/refresh";
    static final String BACK = "/back";
    static final String HISTORY = "/history";
    static final String NEW = "/new";
    static final String SESSIONS = "/sessions";
    static final String COMPLETE = "/complete";
    static final String ABANDON = "/abandon";
    static final String WITHOUT_DRAFT = "without-draft";
    static final String OUTER = "/outer";
    static final String SAVES = "/saves";
    static final String INSPECT = "/inspect";
    static final String DELETE = "/delete";
    static final String RECOVER = "/recover";
    static final String REOPEN = "/reopen";
    static final String PAUSE = "/pause";
    static final String RESTORE = "/restore";
    static final String DONE = "/done";

    private static final Map<String, RevisionAction> REVISION_ACTIONS = Map.of(
            REVISE, RevisionAction.REVISE,
            REVEAL, RevisionAction.REVEAL,
            NEXT, RevisionAction.NEXT,
            SKIP, RevisionAction.SKIP,
            RECAP, RevisionAction.RECAP,
            RESUME, RevisionAction.RESUME);

    private static final Map<String, ExplorationAction> ACTIONS = Map.ofEntries(
            Map.entry(SUGGESTIONS, ExplorationAction.SHOW_SUGGESTIONS_SETTING),
            Map.entry(OBJECTIVE, ExplorationAction.SHOW_OBJECTIVE),
            Map.entry(RESTART, ExplorationAction.PREVIEW_RESTART),
            Map.entry(SHOW_DRAFT, ExplorationAction.SHOW_DRAFT),
            Map.entry(DISCARD_DRAFT, ExplorationAction.DISCARD_DRAFT),
            Map.entry(REFRESH, ExplorationAction.REFRESH),
            Map.entry(BACK, ExplorationAction.BACK),
            Map.entry(HISTORY, ExplorationAction.HISTORY),
            Map.entry(NEW, ExplorationAction.NEW),
            Map.entry(SESSIONS, ExplorationAction.SESSIONS));

    private static final String OTHER_COMMAND = "Other";

    private RecapCommandSyntax()
    {
    }

    static RevisionAction revisionAction(String token)
    {
        return REVISION_ACTIONS.get(token);
    }

    static ExplorationAction explorationAction(String token)
    {
        return ACTIONS.get(token);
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
