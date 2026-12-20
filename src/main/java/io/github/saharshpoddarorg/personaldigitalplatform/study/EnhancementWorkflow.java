package io.github.saharshpoddarorg.personaldigitalplatform.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.ExecutionMode;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow.NoteFound;
import io.github.saharshpoddarorg.personaldigitalplatform.study.EnhancementReview.Status;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyActivity.Decision;
import io.github.saharshpoddarorg.personaldigitalplatform.study.StudyTransition.ReviewResult;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.Optional;

/** Only an explicit command on the focused draft may advance its decision. */
public record EnhancementWorkflow(StudySource source)
{

    @NotNull
    public ReviewResult decide(@NotNull ExplorationSession session, @NotNull StudyActivity.ReviewEnhancement command)
            throws NoteAccessFailure
    {
        var draft = session.draft().orElseThrow();
        var review = draft.review().orElse(null);
        if (command.decision() != Decision.REVIEW &&
                (review == null || !review.id().equals(command.id()))) {
            return ReviewResult.WRONG_VERSION;
        }
        if (review != null &&
                (review.status() == Status.APPLIED || review.status() == Status.REJECTED)) {
            return ReviewResult.WRONG_STAGE;
        }
        if (command.decision() == Decision.REJECT) {
            return update(session, draft, review.withStatus(Status.REJECTED));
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
                        review.status() == Status.REVIEWED ?
                                update(session, draft, review.withStatus(Status.APPROVED)) :
                                ReviewResult.WRONG_STAGE;
                case APPLY -> {
                    if (review.status() != Status.APPROVED) {
                        yield ReviewResult.WRONG_STAGE;
                    }
                    var publication = target.publish(draft, source);
                    if (publication == EnhancementTarget.Result.CONFLICT) {
                        yield ReviewResult.SOURCE_CHANGED;
                    }
                    update(session, draft, review.withStatus(Status.APPLIED));
                    yield publication == EnhancementTarget.Result.CLEANUP_WARNING ?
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
            @NotNull ExplorationSession.Draft draft,
            @NotNull EnhancementReview review)
    {
        session.setDraft(new ExplorationSession.Draft(draft.original(), draft.text(), Optional.of(review)));
        return ReviewResult.UPDATED;
    }
}
