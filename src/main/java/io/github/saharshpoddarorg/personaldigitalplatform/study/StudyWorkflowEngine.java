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
    private final StudySource source;
    private final ExecutionMode mode;
    private final ExplorationSessions sessions;

    public StudyWorkflowEngine(@NotNull StudySource source, @NotNull ExecutionMode mode,
                               @NotNull ExplorationSessions sessions)
    {
        this.source = source;
        this.mode = mode;
        this.sessions = sessions;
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
            case StudyActivity.Lookup(var lookup) -> {
                var study = source.prepareForStudy(lookup, mode);
                yield switch (study.result()) {
                    case UnsupportedMode _ -> Rejected.MODE_UNAVAILABLE;
                    case NoteNotFound _ -> Rejected.NOTE_MISSING;
                    case SearchResults _, NoteFound _ -> {
                        var view = RecapView.of(lookup, study);
                        active.visit(view);
                        yield new StudyTransition.Lookup(view);
                    }
                };
            }
            case StudyActivity.Answer(var text) -> revision(active.revision().answer(text));
            case StudyActivity.Revision action -> {
                var exercise = active.revision();
                yield revision(switch (action) {
                    case START -> exercise.start(mode);
                    case REVEAL -> exercise.reveal();
                    case NEXT -> exercise.next();
                    case SKIP -> exercise.skip();
                    case REVISIT_NOTE -> exercise.revisitNote();
                    case RESUME -> exercise.resume();
                });
            }
            case StudyActivity.SwitchSession(int number) -> sessions.switchTo(number)
                    ? focus() : new StudyTransition.UnavailableSession(number);
            case StudyActivity.ResumeRevision(int number) -> switch (sessions.resumeRevision(number)) {
                case UNAVAILABLE_SESSION -> new StudyTransition.UnavailableSession(number);
                case NO_REVISION -> Rejected.NO_REVISION;
                case RESUMED -> focus();
            };
            case StudyActivity.Navigation.BACK -> new StudyTransition.Focus(sessions.activeNumber(), active.back());
            case StudyActivity.Navigation.NEW_SESSION -> {
                sessions.startNewSession();
                yield focus();
            }
        };
    }

    @NotNull
    private StudyTransition.Focus focus()
    {
        return new StudyTransition.Focus(sessions.activeNumber(), sessions.active().currentView());
    }

    @NotNull
    private StudyTransition.Revision revision(SessionRevision.Result result)
    {
        return switch (result) {
            case UPDATED, FINISHED -> new StudyTransition.Revision(result, sessions.active().currentView());
            default -> new StudyTransition.Revision(result, Optional.empty());
        };
    }
}
