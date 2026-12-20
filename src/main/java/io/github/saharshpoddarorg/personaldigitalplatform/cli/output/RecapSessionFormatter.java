package io.github.saharshpoddarorg.personaldigitalplatform.cli.output;

import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.NumberedChoices;
import io.github.saharshpoddarorg.personaldigitalplatform.cli.command.RecapCommandSyntax;
import io.github.saharshpoddarorg.personaldigitalplatform.storage.FileType;
import io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.CheckpointSessionStatus;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.EnhancementView;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionDraft;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.SessionOutcome;
import io.github.saharshpoddarorg.personaldigitalplatform.study.model.Visit;
import io.github.saharshpoddarorg.personaldigitalplatform.study.session.ExplorationSessions;
import io.github.saharshpoddarorg.personaldigitalplatform.study.transition.ReviewResult;
import io.github.saharshpoddarorg.personaldigitalplatform.text.LineEndings;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/** Formats the return path's current focus separately from chronological visits. */
public final class RecapSessionFormatter
{

    private static final String ACTIVE_MARKER = "* ";
    private static final String COMPLETED_LABEL = "COMPLETED";
    private static final String ABANDONED_LABEL = "ABANDONED";

    @NotNull
    public String formatInspection(@NotNull CheckpointSessionStatus status)
    {
        String description = switch (status.verification()) {
            case VERIFIED -> "verified";
            case CHANGED_OR_MISSING -> "changed or missing";
            case COMPLETED -> COMPLETED_LABEL;
            case ABANDONED -> ABANDONED_LABEL;
        };
        return "Session " + status.number() +
                (status.active() ? " (active)" : "") +
                " | " + description;
    }

    @NotNull
    public String formatClosedSession(int number, @NotNull SessionOutcome outcome)
    {
        return "Session " + number + " is closed (" + outcomeLabel(outcome) + ").";
    }

    @NotNull
    private String outcomeLabel(SessionOutcome outcome)
    {
        return switch (outcome) {
            case COMPLETED -> COMPLETED_LABEL;
            case ABANDONED -> ABANDONED_LABEL;
        };
    }

    @NotNull
    public String formatEnhancement(@NotNull EnhancementView preview)
    {
        String proposed =
                preview.original()
                        .map(original -> LineEndings.SYSTEM.join(original, preview.addition()))
                        .orElse(preview.addition());
        return LineEndings.SYSTEM.join(
                "Enhancement preview for " + preview.title() + " [" +
                        RecapCommandSyntax.formatReference(preview.request().reference()) + "]",
                "Original recap",
                preview.original().orElse("(no recap)"),
                "Proposed recap",
                proposed, "Original snapshot. " + RecapCommandSyntax.BACK + " keeps the draft.",
                preview.review()
                        .map(review -> {
                            String id = review.id();
                            String file =
                                    RecapCliMessages.SAVE_DIRECTORY_LABEL +
                                            "/" +
                                            FileType.MARKDOWN.filename(id);
                            return switch (review.status()) {
                                case REVIEWED ->
                                        "Reviewed " + id + ". Copy destination " + file + ". " +
                                                RecapCommandSyntax.APPROVE + " " + id + " or " +
                                                RecapCommandSyntax.REJECT + " " + id;
                                case APPROVED ->
                                        "Approved " + id + ". " + RecapCommandSyntax.APPLY + " " + id + " creates " +
                                                file + " or revoke with " +
                                                RecapCommandSyntax.REJECT + " " + id;
                                case REJECTED -> "Rejected " + id + ". Edit to start a new version.";
                                case APPLIED -> "Applied as a separate copy at " + file + ".";
                            };
                        })
                        .orElse("Draft. Use " + RecapCommandSyntax.REVIEW + " to check this version."));
    }

    @NotNull
    public String reviewNotice(ReviewResult result)
    {
        return switch (result) {
            case WRONG_VERSION -> "Review the draft and use its exact ID. No decision changed.";
            case WRONG_STAGE -> "Decision unavailable at this stage. Edit for a new proposal.";
            case SOURCE_CHANGED -> "Source changed or missing. No copy created. Reopen the current note to reconcile.";
            case UNAVAILABLE -> "This source has no copy destination.";
            case COPY_FAILED -> "Could not prepare or publish copy. Check the text and destination. No overwrite.";
            case CLEANUP_WARNING -> "Copy published. A temporary copy may remain.";
            case UPDATED -> "";
        };
    }

    @NotNull
    public String formatDraft(@NotNull SessionDraft draft)
    {
        var original = draft.original();
        String heading =
                "Draft for " +
                        original.result().note().title() +
                        " [" +
                        RecapCommandSyntax.formatReference(original.request().reference()) +
                        "]";
        return LineEndings.SYSTEM.join(heading, draft.text());
    }

    @NotNull
    public String formatHistory(@NotNull List<@NotNull Visit> visits)
    {
        if (visits.isEmpty()) {
            return "No visits yet.";
        }
        var lines = LineEndings.SYSTEM.newJoiner();
        lines.add("Visit history:");
        for (var visit : visits) {
            lines.add("  " + label(visit));
        }
        return lines.toString();
    }

    @NotNull
    public String formatSessions(@NotNull ExplorationSessions sessions)
    {
        var lines = LineEndings.SYSTEM.newJoiner();
        lines.add("Sessions:");
        int number = 1;
        for (var visit : sessions.currentVisitsBySession()) {
            String marker = number == sessions.activeNumber() ? ACTIVE_MARKER : " ".repeat(ACTIVE_MARKER.length());
            String title =
                    visit.map(this::label)
                            .orElse("Topic prompt");
            String description =
                    sessions.closedOutcome(number)
                            .map(this::outcomeLabel)
                            .orElse(title);
            lines.add(marker + NumberedChoices.label(number, description));
            number++;
        }
        lines.add(ACTIVE_MARKER + "ACTIVE. Other open sessions are SUSPENDED.");
        return lines.toString();
    }

    @NotNull
    private String label(@NotNull Visit visit)
    {
        return switch (visit.kind()) {
            case SEARCH -> "Search: " + visit.subject();
            case ENHANCEMENT -> "Enhancement: " + visit.subject();
            case REVISION -> "Revision: " + visit.subject();
            case NOTE -> "Note: " + visit.subject();
        };
    }
}
