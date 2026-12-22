package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.NoteNotFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.UnsupportedMode;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.AnswerQuestion;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.CloseSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.EditEnhancement;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.LookupActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.NavigationActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.OpenEnhancement;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.ResumeRevision;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.ReviewEnhancement;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.RevisionActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.SessionActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.SetObjective;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.StartDraft;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.StudyActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.SwitchSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.enhancement.EnhancementHandler;
import io.github.saharshpoddarorg.personaldigitalplatform.study.enhancement.EnhancementWorkflow;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.EnhancementFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.NoteView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RecapView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionOutcome;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.StudyView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.VisitFieldExceeded;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.VisitLimitExceeded;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.StudySource;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.DraftDiscarded;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.DraftStarted;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.FocusTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.LookupTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.ObjectiveChanged;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RefreshResult;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RefreshTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RejectedActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RevisionResult;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RevisionTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.SessionClosed;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.SessionRestarted;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.StudyTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.UnavailableSession;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.WorkflowEngine;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** Single-threaded coordination over the caller's live or verified restored sessions. */
public final class StudyWorkflowEngine implements WorkflowEngine<StudyActivity, StudyTransition>
{

    @NotNull private final StudySource source;
    @NotNull private final ExecutionMode mode;
    @NotNull private final ExplorationSessions sessions;
    @NotNull private final EnhancementHandler enhancements;

    public StudyWorkflowEngine(
            @NotNull StudySource source,
            @NotNull ExecutionMode mode,
            @NotNull ExplorationSessions sessions)
    {
        this.source = source;
        this.mode = mode;
        this.sessions = sessions;
        enhancements = new EnhancementHandler(sessions, new EnhancementWorkflow(source));
    }

    @Override
    @NotNull
    public StudyTransition execute(@NotNull StudyActivity request) throws NoteAccessFailure
    {
        if (mode != ExecutionMode.NON_AI || !source.availableModes().contains(mode)) {
            return RejectedActivity.MODE_UNAVAILABLE;
        }
        // StudySource checks both sides of a blocking lookup. Cached operations need a fresh check too.
        if (!(request instanceof LookupActivity)) {
            source.requireAccess();
        }
        boolean needsSlot = request == NavigationActivity.NEW_SESSION || request instanceof CloseSession;
        if (needsSlot && !sessions.canStartSession()) {
            return RejectedActivity.SESSION_LIMIT;
        }
        try {
            return dispatch(request, sessions.active());
        }
        catch (VisitFieldExceeded _) {
            return RejectedActivity.VISIT_FIELD_LIMIT;
        }
        catch (VisitLimitExceeded _) {
            return RejectedActivity.VISIT_LIMIT;
        }
    }

    @NotNull
    private StudyTransition dispatch(@NotNull StudyActivity request, @NotNull ExplorationSession active)
            throws NoteAccessFailure
    {
        return switch (request) {
            case SessionActivity.RESTART -> restartSession();
            case CloseSession(var outcome) -> closeSession(outcome);
            case SetObjective(var label) -> {
                active.setObjectiveLabel(label);
                yield new ObjectiveChanged(label);
            }
            case StartDraft(var text) -> startDraft(active, text);
            case SessionActivity.DISCARD_DRAFT -> discardDraft(active);
            case SessionActivity.REFRESH -> refresh(active);
            case LookupActivity activity -> lookup(active, activity);
            case ReviewEnhancement review -> enhancements.review(review);
            case OpenEnhancement(var addition) -> enhancements.open(addition);
            case EditEnhancement(var text) -> enhancements.edit(text);
            case AnswerQuestion(var text) ->
                    revisionTransition(active, active.revision().answer(text));
            case RevisionActivity action -> revisionAction(active, action);
            case SwitchSession(int number) -> switchSession(number);
            case ResumeRevision(int number) -> resumeRevision(number);
            case NavigationActivity.BACK -> new FocusTransition(sessions.activeNumber(), active.back());
            case NavigationActivity.NEW_SESSION -> {
                sessions.startNewSession();
                yield sessions.focus();
            }
        };
    }

    @NotNull
    private SessionRestarted restartSession()
    {
        sessions.restartActiveSession();
        return new SessionRestarted(sessions.activeNumber(), sessions.active().objectiveLabel());
    }

    @NotNull
    private SessionClosed closeSession(@NotNull SessionOutcome outcome)
    {
        int number = sessions.activeNumber();
        sessions.closeActiveSession(outcome);
        return new SessionClosed(number, outcome, sessions.activeNumber());
    }

    @NotNull
    private RefreshTransition refresh(@NotNull ExplorationSession active) throws NoteAccessFailure
    {
        var result = active.refresh(source, mode);
        Optional<StudyView> updated = result == RefreshResult.UPDATED ? active.currentView() : Optional.empty();
        return new RefreshTransition(result, updated);
    }

    @NotNull
    private StudyTransition startDraft(@NotNull ExplorationSession active, @NotNull String text)
    {
        return switch (active.startDraft(text)) {
            case STARTED -> new DraftStarted(active.draft().orElseThrow());
            case ALREADY_EXISTS -> RejectedActivity.DRAFT_EXISTS;
            case NOTE_REQUIRED -> RejectedActivity.NOTE_REQUIRED;
        };
    }

    @NotNull
    private StudyTransition discardDraft(@NotNull ExplorationSession active)
    {
        if (active.draft().isEmpty()) {
            return RejectedActivity.DRAFT_REQUIRED;
        }
        boolean preview = active.navigation().current().orElse(null) instanceof EnhancementFrame;
        active.discardDraft();
        return new DraftDiscarded(preview ? active.currentView() : Optional.empty());
    }

    @NotNull
    private StudyTransition lookup(@NotNull ExplorationSession active, @NotNull LookupActivity activity)
            throws NoteAccessFailure
    {
        var request = activity.request();
        var study = source.prepareForStudy(request, mode);
        return switch (study.result()) {
            case UnsupportedMode _ -> RejectedActivity.MODE_UNAVAILABLE;
            case NoteNotFound _ -> RejectedActivity.NOTE_MISSING;
            case SearchResults _, NoteFound _ -> {
                var view = RecapView.of(request, study);
                active.visit(view);
                yield new LookupTransition(view);
            }
        };
    }

    @NotNull
    private StudyTransition revisionAction(@NotNull ExplorationSession active, @NotNull RevisionActivity action)
    {
        if (action == RevisionActivity.REVISIT_NOTE &&
                active.navigation()
                        .current()
                        .orElse(null) instanceof EnhancementFrame(NoteView origin)) {
            active.visit(origin);
            return sessions.focus();
        }
        var exercise = active.revision();
        RevisionResult result = switch (action) {
            case START -> exercise.start(mode);
            case REVEAL -> exercise.reveal();
            case NEXT -> exercise.next();
            case SKIP -> exercise.skip();
            case REVISIT_NOTE -> exercise.revisitNote();
            case RESUME -> exercise.resume();
        };
        return revisionTransition(active, result);
    }

    @NotNull
    private StudyTransition switchSession(int number)
    {
        if (sessions.switchTo(number)) {
            return sessions.focus();
        }
        return new UnavailableSession(number);
    }

    @NotNull
    private StudyTransition resumeRevision(int number)
    {
        return switch (sessions.resumeRevision(number)) {
            case UNAVAILABLE_SESSION -> new UnavailableSession(number);
            case NO_REVISION -> RejectedActivity.NO_REVISION;
            case RESUMED -> sessions.focus();
        };
    }

    @NotNull
    private RevisionTransition revisionTransition(@NotNull ExplorationSession active, @NotNull RevisionResult result)
    {
        return switch (result) {
            case UPDATED, FINISHED -> new RevisionTransition(result, active.currentView());
            default -> new RevisionTransition(result, Optional.empty());
        };
    }
}
