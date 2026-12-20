package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteNotFound;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.SearchResults;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.UnsupportedMode;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyTransition.Rejected;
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
            return Rejected.MODE_UNAVAILABLE;
        }
        // StudySource checks both sides of a blocking lookup. Cached operations need a fresh check too.
        if (!(request instanceof StudyActivity.Lookup)) {
            source.requireAccess();
        }
        var active = sessions.active();
        return switch (request) {
            case StudyActivity.Lookup activity -> lookup(active, activity);
            case StudyActivity.ReviewEnhancement review -> enhancements.review(review);
            case StudyActivity.Enhance(var addition) -> enhancements.open(addition);
            case StudyActivity.EditEnhancement(var text) -> enhancements.edit(text);
            case StudyActivity.Answer(var text) ->
                    revisionTransition(active, active.revision().answer(text));
            case StudyActivity.Revision action -> revisionAction(active, action);
            case StudyActivity.SwitchSession(int number) -> switchSession(number);
            case StudyActivity.ResumeRevision(int number) -> resumeRevision(number);
            case StudyActivity.Navigation.BACK -> new StudyTransition.Focus(sessions.activeNumber(), active.back());
            case StudyActivity.Navigation.NEW_SESSION -> {
                sessions.startNewSession();
                yield sessions.focus();
            }
        };
    }

    @NotNull
    private StudyTransition lookup(@NotNull ExplorationSession active, @NotNull StudyActivity.Lookup activity)
            throws NoteAccessFailure
    {
        var request = activity.request();
        var study = source.prepareForStudy(request, mode);
        return switch (study.result()) {
            case UnsupportedMode _ -> Rejected.MODE_UNAVAILABLE;
            case NoteNotFound _ -> Rejected.NOTE_MISSING;
            case SearchResults _, NoteFound _ -> {
                var view = RecapView.of(request, study);
                active.visit(view);
                yield new StudyTransition.Lookup(view);
            }
        };
    }

    @NotNull
    private StudyTransition revisionAction(@NotNull ExplorationSession active, @NotNull StudyActivity.Revision action)
    {
        if (action == StudyActivity.Revision.REVISIT_NOTE &&
                active.navigation()
                        .current()
                        .orElse(null) instanceof StudyFrame.Enhancement(RecapView.Note origin)) {
            active.visit(origin);
            return sessions.focus();
        }
        var exercise = active.revision();
        SessionRevision.Result result = switch (action) {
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
        return new StudyTransition.UnavailableSession(number);
    }

    @NotNull
    private StudyTransition resumeRevision(int number)
    {
        return switch (sessions.resumeRevision(number)) {
            case UNAVAILABLE_SESSION -> new StudyTransition.UnavailableSession(number);
            case NO_REVISION -> Rejected.NO_REVISION;
            case RESUMED -> sessions.focus();
        };
    }

    @NotNull
    private StudyTransition.Revision revisionTransition(
            @NotNull ExplorationSession active,
            @NotNull SessionRevision.Result result)
    {
        return switch (result) {
            case UPDATED, FINISHED -> new StudyTransition.Revision(result, active.currentView());
            default -> new StudyTransition.Revision(result, Optional.empty());
        };
    }
}
