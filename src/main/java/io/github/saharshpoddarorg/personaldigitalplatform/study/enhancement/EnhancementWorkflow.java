package io.github.saharshpoddarorg.personaldigitalplatform.study.enhancement;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.result.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.ReviewDecision;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.ReviewEnhancement;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.EnhancementReview;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RecapView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.ReviewStatus;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionDraft;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSession;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.EnhancementPublicationResult;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.StudySource;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.ReviewResult;
import io.github.saharshpoddarorg.personaldigitalplatform.workflow.ExecutionMode;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.Optional;

/** Only an explicit command on the focused draft may advance its decision. */
public record EnhancementWorkflow(StudySource source)
{

    @NotNull
    public ReviewResult decide(@NotNull ExplorationSession session, @NotNull ReviewEnhancement command)
            throws NoteAccessFailure
    {
        var draft = session.draft().orElseThrow();
        var review = draft.review().orElse(null);
        if (command.decision() != ReviewDecision.REVIEW &&
                (review == null || !review.id().equals(command.id()))) {
            return ReviewResult.WRONG_VERSION;
        }
        if (review != null &&
                (review.status() == ReviewStatus.APPLIED || review.status() == ReviewStatus.REJECTED)) {
            return ReviewResult.WRONG_STAGE;
        }
        if (command.decision() == ReviewDecision.REJECT) {
            return update(session, draft, review.withStatus(ReviewStatus.REJECTED));
        }
        if (source.enhancementTarget().isEmpty()) {
            return ReviewResult.UNAVAILABLE;
        }
        var target = source.enhancementTarget().get();
        try {
            var request = draft.original().request();
            var live = source.prepareForStudy(request, ExecutionMode.NON_AI);
            if (!(live.result() instanceof NoteFound) || !draft.original().equals(RecapView.of(request, live))) {
                return ReviewResult.SOURCE_CHANGED;
            }
            String version = target.version(draft);
            source.requireAccess();
            if (review == null) {
                return update(session, draft, EnhancementReview.start(version));
            }
            if (!review.version().equals(version)) {
                return ReviewResult.SOURCE_CHANGED;
            }
            return switch (command.decision()) {
                case REVIEW -> ReviewResult.UPDATED;
                case APPROVE ->
                        review.status() == ReviewStatus.REVIEWED ?
                                update(session, draft, review.withStatus(ReviewStatus.APPROVED)) :
                                ReviewResult.WRONG_STAGE;
                case APPLY -> {
                    if (review.status() != ReviewStatus.APPROVED) {
                        yield ReviewResult.WRONG_STAGE;
                    }
                    var publication = target.publish(draft, source);
                    if (publication == EnhancementPublicationResult.CONFLICT) {
                        yield ReviewResult.SOURCE_CHANGED;
                    }
                    update(session, draft, review.withStatus(ReviewStatus.APPLIED));
                    yield publication == EnhancementPublicationResult.CLEANUP_WARNING ?
                            ReviewResult.CLEANUP_WARNING : ReviewResult.UPDATED;
                }
                case REJECT -> throw new IllegalStateException();
            };
        }
        catch (IOException | SecurityException failure) {
            source.requireAccess();
            return ReviewResult.COPY_FAILED;
        }
    }

    private ReviewResult update(
            @NotNull ExplorationSession session,
            @NotNull SessionDraft draft,
            @NotNull EnhancementReview review)
    {
        session.setDraft(new SessionDraft(draft.original(), draft.text(), Optional.of(review)));
        return ReviewResult.UPDATED;
    }
}
