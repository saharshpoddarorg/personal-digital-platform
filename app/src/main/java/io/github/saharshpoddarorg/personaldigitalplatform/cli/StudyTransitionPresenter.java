package io.github.saharshpoddarorg.personaldigitalplatform.cli;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecoverSessionCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecoveryCommand;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.input.InputProblem;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.output.RecapOutput;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.output.RevisionNotice;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.recommendation.RecapRecommendationProvider;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.NavigationActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.activity.StudyActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.RecoveryMode;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.EnhancementView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.NoteView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.QuestionView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.RecapView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.ReviewStatus;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionDraft;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.StudyView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.DraftStartResult;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.source.EnhancementTarget;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.DraftDiscarded;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.DraftStarted;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.FocusTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.LookupTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.ObjectiveChanged;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RefreshTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RejectedActivity;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.ReviewResult;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.ReviewTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.RevisionTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.SessionClosed;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.SessionRestarted;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.StudyTransition;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.UnavailableSession;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** Presents one run's transitions using the session set supplied after each operation. */
public final class StudyTransitionPresenter
{

    @NotNull private final RecapOutput output;
    @NotNull private final RevisionCommands revision;
    @NotNull private final RecapRecommendationProvider recommendations = new RecapRecommendationProvider();
    @NotNull private final Optional<EnhancementTarget> target;
    private final boolean canSave;
    private boolean suggestionsEnabled = true;

    public StudyTransitionPresenter(
            @NotNull RecapOutput output,
            @NotNull RevisionCommands revision,
            boolean canSave,
            @NotNull Optional<EnhancementTarget> target)
    {
        this.output = output;
        this.revision = revision;
        this.canSave = canSave;
        this.target = target;
    }

    private void showEnhancement(@NotNull EnhancementView preview, boolean updated)
    {
        // Replayed approvals describe a future copy. Past publications have no stored path.
        var destination = preview.review()
                .filter(review -> review.status() != ReviewStatus.APPLIED || updated)
                .flatMap(review -> target.flatMap(adapter -> adapter.copyDestination(review.id())));
        output.showEnhancement(preview, destination);
    }

    public void present(
            @NotNull StudyActivity activity,
            @NotNull StudyTransition transition,
            @NotNull ExplorationSessions sessions)
    {
        var draft = sessions.active().draft();
        switch (transition) {
            case SessionRestarted(int number, var objective) -> {
                output.showRestarted(number);
                output.showObjective(objective);
            }
            case SessionClosed(int number, var outcome, _) -> {
                output.showSessionClosure(number, outcome, true);
                output.showActiveSession(sessions);
            }
            case ObjectiveChanged(var label) -> output.showObjective(Optional.of(label));
            case DraftStarted _ -> output.showDraftStart(DraftStartResult.STARTED, canSave);
            case DraftDiscarded(var returningView) -> {
                output.showDraftDiscarded();
                showReturningFrame(returningView, draft);
            }
            case RefreshTransition result -> presentRefresh(result, draft);
            case ReviewTransition(var result, var preview) -> {
                showEnhancement(preview, result == ReviewResult.UPDATED || result == ReviewResult.CLEANUP_WARNING);
                output.showReviewResult(result);
            }
            case LookupTransition(var view) -> presentLookup(view, draft);
            case RevisionTransition result -> revision.present(result).ifPresent(view -> display(view, draft));
            case FocusTransition focus -> {
                if (activity != NavigationActivity.BACK) {
                    output.showActiveSession(sessions);
                }
                showReturningFrame(focus.view(), draft);
            }
            case UnavailableSession(int number) -> showUnavailableSession(number, sessions);
            case RejectedActivity.VISIT_FIELD_LIMIT -> output.showVisitFieldLimit();
            case RejectedActivity.VISIT_LIMIT -> output.showVisitLimit();
            case RejectedActivity.SESSION_LIMIT -> output.showSessionLimit();
            case RejectedActivity.NOTE_REQUIRED -> output.showDraftStart(DraftStartResult.NOTE_REQUIRED, canSave);
            case RejectedActivity.DRAFT_EXISTS -> output.showDraftStart(DraftStartResult.ALREADY_EXISTS, canSave);
            case RejectedActivity.DRAFT_REQUIRED -> output.showNoDraft();
            case RejectedActivity.ENHANCEMENT_REQUIRED -> output.showEnhancementRequired();
            case RejectedActivity.NOTE_MISSING -> output.showUnknownReference();
            case RejectedActivity.NO_REVISION -> output.showRevisionNotice(RevisionNotice.NO_REVISION);
            case RejectedActivity.MODE_UNAVAILABLE -> output.showRevisionNotice(RevisionNotice.MODE_UNAVAILABLE);
        }
    }

    public void presentRestored(@NotNull RecoveryCommand command, @NotNull ExplorationSessions sessions)
    {
        output.showActiveSession(sessions);
        var active = sessions.active();
        if (command instanceof RecoverSessionCommand recovery && recovery.kind() == RecoveryMode.FRESH) {
            active.currentView().ifPresent(view -> display(view, active.draft()));
        }
        else {
            showReturningFrame(active.currentView(), active.draft());
        }
    }

    public void setSuggestionsEnabled(boolean enabled)
    {
        suggestionsEnabled = enabled;
        showSuggestionsSetting();
    }

    public void showSuggestionsSetting()
    {
        output.showSuggestionsSetting(suggestionsEnabled);
    }

    public void showDraft(@NotNull ExplorationSessions sessions)
    {
        var session = sessions.active();
        session.draft().ifPresentOrElse(output::showDraft, output::showNoDraft);
        if (session.currentView().orElse(null) instanceof RecapView view) {
            showDraftWarning(view, session.draft());
        }
    }

    /** Only a deliberate lookup can offer a next step. Restores and refreshes stay quiet. */
    private void presentLookup(@NotNull RecapView view, @NotNull Optional<SessionDraft> draft)
    {
        display(view, draft);
        if (suggestionsEnabled && view instanceof NoteView note) {
            var recap = note.result().note();
            recommendations.recommend(recap, draft.isPresent()).ifPresent(output::showSuggestion);
        }
    }

    private void display(@NotNull StudyView frame, @NotNull Optional<SessionDraft> draft)
    {
        switch (frame) {
            case EnhancementView preview -> showEnhancement(preview, false);
            case QuestionView revision -> output.showRevision(revision);
            case RecapView view -> {
                output.showView(view);
                showDraftWarning(view, draft);
            }
        }
    }

    private void showDraftWarning(@NotNull RecapView view, @NotNull Optional<SessionDraft> draft)
    {
        if (draft.filter(saved -> saved.hasChangedRecapForSameNote(view)).isPresent()) {
            output.showDraftWarning();
        }
    }

    private void showUnavailableSession(int number, @NotNull ExplorationSessions sessions)
    {
        var outcome = sessions.closedOutcome(number);
        if (outcome.isPresent()) {
            output.showClosedSession(number, outcome.get());
            return;
        }
        output.showInputError(InputProblem.INVALID_SESSION);
    }

    private void showReturningFrame(
            @NotNull Optional<StudyView> returningFrame, @NotNull Optional<SessionDraft> draft)
    {
        returningFrame.ifPresent(frame -> {
            if (frame instanceof RecapView) {
                output.showSnapshotNotice();
            }
            display(frame, draft);
        });
    }

    private void presentRefresh(@NotNull RefreshTransition refresh, @NotNull Optional<SessionDraft> draft)
    {
        switch (refresh.result()) {
            case NOTHING_TO_REFRESH -> output.showNothingToRefresh();
            case UNAVAILABLE -> output.showRefreshUnavailable();
            case PINNED_ENHANCEMENT -> output.showPinnedEnhancement();
            case PINNED_QUESTION -> output.showRevisionNotice(RevisionNotice.PINNED_QUESTION);
            case MISSING -> {
                output.showUnknownReference();
                output.showRefreshUnavailable();
            }
            case UNCHANGED -> output.showUnchanged();
            case UPDATED -> {
                output.showChanged();
                refresh.updatedView().ifPresent(view -> display(view, draft));
            }
        }
    }
}
