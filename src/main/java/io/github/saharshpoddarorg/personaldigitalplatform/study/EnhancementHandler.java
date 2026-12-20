package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyTransition.Rejected;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** Route preview actions against the session in focus at the time of the request. */
public final class EnhancementHandler
{

    @NotNull private final ExplorationSessions sessions;
    @NotNull private final EnhancementWorkflow workflow;

    public EnhancementHandler(@NotNull ExplorationSessions sessions, @NotNull EnhancementWorkflow workflow)
    {
        this.sessions = sessions;
        this.workflow = workflow;
    }

    @NotNull
    public StudyTransition review(@NotNull StudyActivity.ReviewEnhancement review)
            throws NoteAccessFailure
    {
        var active = sessions.active();
        if (!(active.navigation().current().orElse(null) instanceof StudyFrame.Enhancement)) {
            return Rejected.ENHANCEMENT_REQUIRED;
        }
        var result = workflow.decide(active, review);
        return new StudyTransition.Review(
                result,
                (StudyView.Enhancement) active.currentView().orElseThrow());
    }

    @NotNull
    public StudyTransition edit(@NotNull String text)
    {
        var active = sessions.active();
        if (!(active.navigation()
                .current()
                .orElse(null) instanceof StudyFrame.Enhancement(RecapView.Note origin))) {
            return Rejected.ENHANCEMENT_REQUIRED;
        }
        active.setDraft(new ExplorationSession.Draft(origin, text));
        return sessions.focus();
    }

    @NotNull
    public StudyTransition open(@NotNull Optional<String> addition)
    {
        var active = sessions.active();
        var current = active.navigation().current().orElse(null);
        if (addition.isPresent()) {
            if (active.draft().isPresent()) {
                return Rejected.DRAFT_EXISTS;
            }
            var origin = switch (current) {
                case RecapView.Note note -> note;
                case StudyFrame.Revision revision -> revision.origin();
                case null,
                     default -> null;
            };
            if (origin == null) {
                return Rejected.NOTE_REQUIRED;
            }
            active.setDraft(
                    new ExplorationSession.Draft(origin, addition.get()));
        }
        if (active.draft().isEmpty()) {
            return Rejected.DRAFT_REQUIRED;
        }
        if (!(current instanceof StudyFrame.Enhancement)) {
            active.navigation().visit(
                    new StudyFrame.Enhancement(active.draft().get().original()));
        }
        return sessions.focus();
    }
}
