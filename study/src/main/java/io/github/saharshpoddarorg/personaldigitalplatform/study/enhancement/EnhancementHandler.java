package io.github.saharshpoddarorg.personaldigitalplatform.study.enhancement;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.ReviewEnhancement;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.EnhancementFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.EnhancementView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.NoteView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RevisionFrame;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionDraft;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RejectedActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.ReviewTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.StudyTransition;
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
    public StudyTransition review(@NotNull ReviewEnhancement review)
            throws NoteAccessFailure
    {
        var active = sessions.active();
        if (!(active.navigation().current().orElse(null) instanceof EnhancementFrame)) {
            return RejectedActivity.ENHANCEMENT_REQUIRED;
        }
        var result = workflow.decide(active, review);
        return new ReviewTransition(
                result,
                (EnhancementView) active.currentView().orElseThrow());
    }

    @NotNull
    public StudyTransition edit(@NotNull String text)
    {
        var active = sessions.active();
        if (!(active.navigation()
                .current()
                .orElse(null) instanceof EnhancementFrame(NoteView origin))) {
            return RejectedActivity.ENHANCEMENT_REQUIRED;
        }
        active.setDraft(new SessionDraft(origin, text));
        return sessions.focus();
    }

    @NotNull
    public StudyTransition open(@NotNull Optional<String> addition)
    {
        var active = sessions.active();
        var current = active.navigation().current().orElse(null);
        if (addition.isPresent()) {
            if (active.draft().isPresent()) {
                return RejectedActivity.DRAFT_EXISTS;
            }
            var origin = switch (current) {
                case NoteView note -> note;
                case RevisionFrame revision -> revision.origin();
                case null,
                     default -> null;
            };
            if (origin == null) {
                return RejectedActivity.NOTE_REQUIRED;
            }
            var draft = new SessionDraft(origin, addition.get());
            active.navigation().visit(new EnhancementFrame(origin));
            active.setDraft(draft);
            return sessions.focus();
        }
        if (active.draft().isEmpty()) {
            return RejectedActivity.DRAFT_REQUIRED;
        }
        if (!(current instanceof EnhancementFrame)) {
            active.navigation().visit(
                    new EnhancementFrame(active.draft().get().original()));
        }
        return sessions.focus();
    }
}
