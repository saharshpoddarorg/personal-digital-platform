package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.CheckpointManagementCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.CloseSessionCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.EditEnhancementCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.EnhanceCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.ExplorationAction;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.ExplorationCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecoveryCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.ResumeRevisionCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.ReviewEnhancementCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RevisionCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.SetObjectiveCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.StartDraftCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.SwitchSessionCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.output.RecapOutput;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteMatch;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyWorkflowEngine;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.CloseSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.EditEnhancement;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.LookupActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.NavigationActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.OpenEnhancement;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.ResumeRevision;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.SessionActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.SetObjective;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.StartDraft;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.StudyActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.SwitchSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.StudyCheckpoints;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.StudySource;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.StudyTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.WorkflowEngine;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

/** Routes exploration commands and binds each verified session set to its engine. */
public final class ExplorationCommands
{

    private ExplorationSessions sessions;
    private WorkflowEngine<StudyActivity, StudyTransition> engine;
    @NotNull private final StudyTransitionPresenter presenter;
    private final RevisionCommands revision;
    private final StudySource source;
    @NotNull private final CheckpointCommands checkpoints;
    private final RecapOutput output;
    private final ExecutionMode mode;

    public ExplorationCommands(
            @NotNull StudySource source,
            @NotNull Optional<StudyCheckpoints> saves,
            @NotNull RecapOutput output,
            @NotNull ExecutionMode mode)
    {
        this.source = source;
        this.checkpoints = new CheckpointCommands(source, saves, output, mode);
        this.output = output;
        this.mode = mode;
        this.revision = new RevisionCommands(output);
        this.presenter = new StudyTransitionPresenter(
                output, revision, checkpoints.canSave(), source.enhancementTarget());
        bind(checkpoints.canSave() ? StudyCheckpoints.newSessions() : new ExplorationSessions());
    }

    private void bind(@NotNull ExplorationSessions sessions)
    {
        this.sessions = sessions;
        this.engine = new StudyWorkflowEngine(source, mode, sessions);
    }

    @NotNull
    public List<@NotNull NoteMatch> currentChoices()
    {
        return sessions.active().currentChoices();
    }

    public void handle(@NotNull ExplorationCommand command) throws NoteAccessFailure
    {
        switch (command) {
            case CloseSessionCommand(var outcome, var confirmed) -> {
                if (confirmed) {
                    execute(new CloseSession(outcome));
                }
                else {
                    output.showSessionClosure(sessions.activeNumber(), outcome, false);
                }
            }
            case RevisionCommand action -> execute(revision.interpret(action));
            case SetObjectiveCommand(var label) -> execute(new SetObjective(label));
            case ExplorationAction.SHOW_SUGGESTIONS_SETTING -> presenter.showSuggestionsSetting();
            case ExplorationAction.ENABLE_SUGGESTIONS -> presenter.setSuggestionsEnabled(true);
            case ExplorationAction.DISABLE_SUGGESTIONS -> presenter.setSuggestionsEnabled(false);
            case ExplorationAction.SHOW_OBJECTIVE -> output.showObjective(sessions.active().objectiveLabel());
            case ExplorationAction.PREVIEW_RESTART -> output.showRestartPreview();
            case ExplorationAction.CONFIRM_RESTART -> execute(SessionActivity.RESTART);
            case ReviewEnhancementCommand(var request) -> execute(request);
            case EnhanceCommand(var addition) -> execute(new OpenEnhancement(addition));
            case EditEnhancementCommand(var addition) -> execute(new EditEnhancement(addition));
            case StartDraftCommand(var text) -> execute(new StartDraft(text));
            case ExplorationAction.SHOW_DRAFT -> presenter.showDraft(sessions);
            case ExplorationAction.DISCARD_DRAFT -> execute(SessionActivity.DISCARD_DRAFT);
            case ExplorationAction.NEW -> execute(NavigationActivity.NEW_SESSION);
            case ResumeRevisionCommand(int number) -> execute(new ResumeRevision(number));
            case SwitchSessionCommand(int number) -> execute(new SwitchSession(number));
            case ExplorationAction.BACK -> execute(NavigationActivity.BACK);
            case ExplorationAction.REFRESH -> execute(SessionActivity.REFRESH);
            case ExplorationAction.HISTORY -> output.showHistory(sessions.active().history());
            case ExplorationAction.SESSIONS -> output.showSessions(sessions);
        }
    }

    public void showCheckpointHelp()
    {
        checkpoints.showHelp();
    }

    public boolean pause(@NotNull String name) throws NoteAccessFailure
    {
        return checkpoints.pause(name, sessions);
    }

    public void manageCheckpoint(@NotNull CheckpointManagementCommand command) throws NoteAccessFailure
    {
        checkpoints.manage(command);
    }

    public boolean restore(@NotNull RecoveryCommand command) throws NoteAccessFailure
    {
        var restored = checkpoints.restore(command);
        if (restored.isEmpty()) {
            return false;
        }
        bind(restored.get());
        presenter.presentRestored(command, sessions);
        return true;
    }

    public void execute(@NotNull StudyActivity activity) throws NoteAccessFailure
    {
        StudyTransition transition;
        try {
            transition = engine.execute(activity);
        }
        catch (NoteAccessFailure failure) {
            if (!(activity instanceof LookupActivity) && activity != SessionActivity.REFRESH) {
                throw failure;
            }
            output.showRecoverableFailure(failure);
            if (activity == SessionActivity.REFRESH) {
                output.showRefreshUnavailable();
            }
            return;
        }
        presenter.present(activity, transition, sessions);
    }
}
