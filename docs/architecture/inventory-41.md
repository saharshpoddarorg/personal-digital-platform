# Java dependency inventory at 71742ca

[Architecture findings](after-41.md) · [Work stack](work-stack.md)

One row per tracked Java file. Counts are distinct internal dependencies
from JDK 25 jdeps class output with filtering disabled. Nested classes
are grouped by their enclosing type. API counts use the production
-apionly scan. Cross-project entries name direct target projects and
count target types. Test files are grouped by build project even when
their package resembles another module. The counts measure coupling,
not code quality, runtime calls or test coverage.

## Production · notes (13)

| Package | Type | Internal | API | Other projects |
| --- | --- | ---: | ---: | --- |
| knowledge | [NoteAccessFailure](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteAccessFailure.java) | 2 | 2 | — |
| knowledge | [NoteAccessOperation](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteAccessOperation.java) | 0 | 0 | — |
| knowledge | [NoteAccessReason](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteAccessReason.java) | 0 | 0 | — |
| knowledge | [NoteReference](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteReference.java) | 1 | 0 | — |
| knowledge.search | [NoteMatch](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/search/NoteMatch.java) | 1 | 1 | — |
| knowledge.search | [NoteSearch](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/search/NoteSearch.java) | 3 | 2 | — |
| recap.note | [RecapNote](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/note/RecapNote.java) | 0 | 0 | — |
| recap.note | [RecapReader](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/note/RecapReader.java) | 3 | 3 | — |
| recap.note | [RevisionQuestion](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/note/RevisionQuestion.java) | 1 | 0 | — |
| recap.note | [StudyNote](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/note/StudyNote.java) | 2 | 2 | — |
| recap.note | [StudyReader](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/note/StudyReader.java) | 5 | 5 | — |
| text | [LineEndings](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/text/LineEndings.java) | 0 | 0 | — |
| text | [TextChecks](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/text/TextChecks.java) | 0 | 0 | — |

## Production · study (77)

| Package | Type | Internal | API | Other projects |
| --- | --- | ---: | ---: | --- |
| recap | [RecapWorkflow](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/RecapWorkflow.java) | 17 | 7 | notes (7) |
| recap.recommendation | [RecapRecommendationProvider](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/recommendation/RecapRecommendationProvider.java) | 3 | 2 | notes (1) |
| recap.recommendation | [RecapSuggestion](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/recommendation/RecapSuggestion.java) | 1 | 1 | — |
| recap.recommendation | [RecommendationAction](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/recommendation/RecommendationAction.java) | 0 | 0 | — |
| recap.request | [RecapRequest](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/request/RecapRequest.java) | 2 | 0 | — |
| recap.request | [SearchNotes](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/request/SearchNotes.java) | 2 | 1 | notes (1) |
| recap.request | [SelectNote](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/request/SelectNote.java) | 2 | 2 | notes (1) |
| recap.result | [NoteFound](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/NoteFound.java) | 2 | 2 | notes (1) |
| recap.result | [NoteNotFound](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/NoteNotFound.java) | 2 | 2 | notes (1) |
| recap.result | [RecapResult](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/RecapResult.java) | 4 | 0 | — |
| recap.result | [SearchResults](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/SearchResults.java) | 2 | 2 | notes (1) |
| recap.result | [StudyResult](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/StudyResult.java) | 3 | 2 | notes (1) |
| recap.result | [UnsupportedMode](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/UnsupportedMode.java) | 2 | 2 | — |
| revision | [GuidedRevision](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/revision/GuidedRevision.java) | 5 | 4 | notes (2) |
| revision | [RevisionPosition](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/revision/RevisionPosition.java) | 1 | 0 | — |
| revision | [RevisionStep](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/revision/RevisionStep.java) | 0 | 0 | — |
| study | [StudyWorkflowEngine](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/StudyWorkflowEngine.java) | 52 | 7 | notes (1) |
| study.activity | [AnswerQuestion](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/AnswerQuestion.java) | 1 | 1 | — |
| study.activity | [CloseSession](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/CloseSession.java) | 2 | 2 | — |
| study.activity | [EditEnhancement](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/EditEnhancement.java) | 1 | 1 | — |
| study.activity | [LookupActivity](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/LookupActivity.java) | 2 | 2 | — |
| study.activity | [NavigationActivity](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/NavigationActivity.java) | 1 | 1 | — |
| study.activity | [OpenEnhancement](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/OpenEnhancement.java) | 1 | 1 | — |
| study.activity | [ResumeRevision](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/ResumeRevision.java) | 1 | 1 | — |
| study.activity | [ReviewDecision](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/ReviewDecision.java) | 0 | 0 | — |
| study.activity | [ReviewEnhancement](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/ReviewEnhancement.java) | 2 | 2 | — |
| study.activity | [RevisionActivity](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/RevisionActivity.java) | 1 | 1 | — |
| study.activity | [SessionActivity](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/SessionActivity.java) | 1 | 1 | — |
| study.activity | [SetObjective](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/SetObjective.java) | 1 | 1 | — |
| study.activity | [StartDraft](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/StartDraft.java) | 1 | 1 | — |
| study.activity | [StudyActivity](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/StudyActivity.java) | 13 | 0 | — |
| study.activity | [SwitchSession](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/SwitchSession.java) | 1 | 1 | — |
| study.enhancement | [EnhancementHandler](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/enhancement/EnhancementHandler.java) | 17 | 5 | notes (1) |
| study.enhancement | [EnhancementWorkflow](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/enhancement/EnhancementWorkflow.java) | 19 | 5 | notes (1) |
| study.model | [EnhancementFrame](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/EnhancementFrame.java) | 2 | 2 | — |
| study.model | [EnhancementReview](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/EnhancementReview.java) | 1 | 1 | — |
| study.model | [EnhancementView](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/EnhancementView.java) | 3 | 3 | — |
| study.model | [NoteView](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/NoteView.java) | 8 | 6 | notes (2) |
| study.model | [QuestionView](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/QuestionView.java) | 1 | 1 | — |
| study.model | [RecapView](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/RecapView.java) | 11 | 5 | — |
| study.model | [ReviewStatus](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/ReviewStatus.java) | 0 | 0 | — |
| study.model | [RevisionFrame](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/RevisionFrame.java) | 3 | 3 | — |
| study.model | [SearchView](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/SearchView.java) | 5 | 5 | — |
| study.model | [SessionDraft](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/SessionDraft.java) | 6 | 3 | notes (1) |
| study.model | [SessionOutcome](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/SessionOutcome.java) | 0 | 0 | — |
| study.model | [StudyFrame](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/StudyFrame.java) | 12 | 2 | notes (1) |
| study.model | [StudyView](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/StudyView.java) | 3 | 0 | — |
| study.model | [Visit](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/Visit.java) | 11 | 3 | — |
| study.model | [VisitKind](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/VisitKind.java) | 0 | 0 | — |
| study.session | [DraftStartResult](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/DraftStartResult.java) | 0 | 0 | — |
| study.session | [ExplorationSession](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/ExplorationSession.java) | 23 | 12 | notes (3) |
| study.session | [ExplorationSessions](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/ExplorationSessions.java) | 8 | 5 | — |
| study.session | [RecapNavigation](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/RecapNavigation.java) | 8 | 3 | notes (1) |
| study.session | [RevisionReturnResult](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/RevisionReturnResult.java) | 0 | 0 | — |
| study.session | [SessionRevision](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/SessionRevision.java) | 8 | 3 | — |
| study.session | [VisitLimitExceeded](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/VisitLimitExceeded.java) | 0 | 0 | — |
| study.source | [EnhancementPublicationResult](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/source/EnhancementPublicationResult.java) | 0 | 0 | — |
| study.source | [EnhancementTarget](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/source/EnhancementTarget.java) | 4 | 4 | notes (1) |
| study.source | [StudySource](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/source/StudySource.java) | 8 | 6 | notes (3) |
| study.transition | [DraftDiscarded](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/DraftDiscarded.java) | 2 | 2 | — |
| study.transition | [DraftStarted](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/DraftStarted.java) | 2 | 2 | — |
| study.transition | [FocusTransition](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/FocusTransition.java) | 2 | 2 | — |
| study.transition | [LookupTransition](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/LookupTransition.java) | 2 | 2 | — |
| study.transition | [ObjectiveChanged](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/ObjectiveChanged.java) | 1 | 1 | — |
| study.transition | [RefreshResult](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/RefreshResult.java) | 0 | 0 | — |
| study.transition | [RefreshTransition](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/RefreshTransition.java) | 3 | 3 | — |
| study.transition | [RejectedActivity](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/RejectedActivity.java) | 1 | 1 | — |
| study.transition | [ReviewResult](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/ReviewResult.java) | 0 | 0 | — |
| study.transition | [ReviewTransition](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/ReviewTransition.java) | 3 | 3 | — |
| study.transition | [RevisionResult](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/RevisionResult.java) | 0 | 0 | — |
| study.transition | [RevisionTransition](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/RevisionTransition.java) | 3 | 3 | — |
| study.transition | [SessionClosed](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/SessionClosed.java) | 2 | 2 | — |
| study.transition | [SessionRestarted](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/SessionRestarted.java) | 1 | 1 | — |
| study.transition | [StudyTransition](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/StudyTransition.java) | 12 | 0 | — |
| study.transition | [UnavailableSession](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/UnavailableSession.java) | 1 | 1 | — |
| workflow | [ExecutionMode](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/workflow/ExecutionMode.java) | 0 | 0 | — |
| workflow | [WorkflowEngine](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/workflow/WorkflowEngine.java) | 1 | 1 | notes (1) |

## Production · app (81)

| Package | Type | Internal | API | Other projects |
| --- | --- | ---: | ---: | --- |
| (root) | [Application](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/Application.java) | 3 | 1 | study (1) |
| cli | [CheckpointCommands](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/CheckpointCommands.java) | 17 | 8 | notes (1), study (3) |
| cli | [CommandLoopOutcome](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/CommandLoopOutcome.java) | 0 | 0 | — |
| cli | [ExplorationCommands](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/ExplorationCommands.java) | 38 | 10 | notes (2), study (19) |
| cli | [RecapCli](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCli.java) | 11 | 4 | notes (1), study (3) |
| cli | [RecapCommandLoop](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCommandLoop.java) | 27 | 7 | notes (1), study (12) |
| cli | [RecapInput](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapInput.java) | 7 | 3 | notes (1) |
| cli | [RevisionCommands](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RevisionCommands.java) | 10 | 5 | study (6) |
| cli | [StudyTransitionPresenter](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/StudyTransitionPresenter.java) | 40 | 7 | notes (1), study (32) |
| cli.command | [AnswerCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/AnswerCommand.java) | 1 | 1 | — |
| cli.command | [CheckpointManagementCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/CheckpointManagementCommand.java) | 4 | 1 | — |
| cli.command | [CloseSessionCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/CloseSessionCommand.java) | 2 | 2 | study (1) |
| cli.command | [DeleteSaveCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/DeleteSaveCommand.java) | 1 | 1 | — |
| cli.command | [DoneCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/DoneCommand.java) | 1 | 1 | — |
| cli.command | [EditEnhancementCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/EditEnhancementCommand.java) | 1 | 1 | — |
| cli.command | [EnhanceCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/EnhanceCommand.java) | 1 | 1 | — |
| cli.command | [ExplorationAction](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/ExplorationAction.java) | 2 | 1 | — |
| cli.command | [ExplorationCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/ExplorationCommand.java) | 11 | 1 | — |
| cli.command | [InspectSaveCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/InspectSaveCommand.java) | 1 | 1 | — |
| cli.command | [ListSavesCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/ListSavesCommand.java) | 1 | 1 | — |
| cli.command | [LookupCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/LookupCommand.java) | 2 | 2 | study (1) |
| cli.command | [NumberedChoices](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/NumberedChoices.java) | 0 | 0 | — |
| cli.command | [PauseCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/PauseCommand.java) | 1 | 1 | — |
| cli.command | [RecapCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RecapCommand.java) | 6 | 0 | — |
| cli.command | [RecapCommandSyntax](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RecapCommandSyntax.java) | 1 | 1 | notes (1) |
| cli.command | [RecoverSessionCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RecoverSessionCommand.java) | 2 | 2 | — |
| cli.command | [RecoveryCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RecoveryCommand.java) | 3 | 1 | — |
| cli.command | [RestoreStudyCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RestoreStudyCommand.java) | 1 | 1 | — |
| cli.command | [ResumeRevisionCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/ResumeRevisionCommand.java) | 1 | 1 | — |
| cli.command | [ReviewEnhancementCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/ReviewEnhancementCommand.java) | 2 | 2 | study (1) |
| cli.command | [RevisionAction](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RevisionAction.java) | 2 | 1 | — |
| cli.command | [RevisionCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RevisionCommand.java) | 3 | 1 | — |
| cli.command | [SetObjectiveCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/SetObjectiveCommand.java) | 1 | 1 | — |
| cli.command | [StartDraftCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/StartDraftCommand.java) | 1 | 1 | — |
| cli.command | [SwitchSessionCommand](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/SwitchSessionCommand.java) | 1 | 1 | — |
| cli.input | [CheckpointCommandParser](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/CheckpointCommandParser.java) | 10 | 2 | — |
| cli.input | [CommandNumber](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/CommandNumber.java) | 2 | 1 | — |
| cli.input | [InputProblem](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/InputProblem.java) | 0 | 0 | — |
| cli.input | [InvalidInput](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/InvalidInput.java) | 1 | 1 | — |
| cli.input | [RecapCommandParser](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/RecapCommandParser.java) | 31 | 3 | notes (2), study (6) |
| cli.input | [RecapOptions](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/RecapOptions.java) | 1 | 1 | study (1) |
| cli.output | [CheckpointNotice](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/CheckpointNotice.java) | 0 | 0 | — |
| cli.output | [RecapCliMessages](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RecapCliMessages.java) | 14 | 7 | notes (3), study (4) |
| cli.output | [RecapOutput](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RecapOutput.java) | 23 | 18 | notes (1), study (11) |
| cli.output | [RecapResultFormatter](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RecapResultFormatter.java) | 11 | 1 | notes (4), study (5) |
| cli.output | [RecapSessionFormatter](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RecapSessionFormatter.java) | 19 | 7 | notes (3), study (12) |
| cli.output | [RevisionFormatter](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RevisionFormatter.java) | 4 | 2 | notes (1), study (1) |
| cli.output | [RevisionNotice](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RevisionNotice.java) | 0 | 0 | — |
| sample | [SampleStudy](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/sample/SampleStudy.java) | 8 | 3 | notes (2), study (3) |
| storage | [FileType](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/FileType.java) | 0 | 0 | — |
| storage.markdown | [MarkdownCopy](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownCopy.java) | 0 | 0 | — |
| storage.markdown | [MarkdownEnhancements](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownEnhancements.java) | 21 | 5 | notes (4), study (9) |
| storage.markdown | [MarkdownNote](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownNote.java) | 3 | 1 | notes (2) |
| storage.markdown | [MarkdownNoteRepository](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownNoteRepository.java) | 11 | 6 | notes (9) |
| storage.markdown | [MarkdownRecapInsertion](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownRecapInsertion.java) | 2 | 1 | notes (1) |
| storage.markdown | [MarkdownSourceChangedException](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownSourceChangedException.java) | 0 | 0 | — |
| storage.study | [PublicationCheck](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/PublicationCheck.java) | 1 | 1 | notes (1) |
| storage.study | [SaveResult](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/SaveResult.java) | 0 | 0 | — |
| storage.study | [StudyFileStore](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/StudyFileStore.java) | 5 | 4 | notes (1) |
| storage.study | [TemporaryFileCleanup](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/TemporaryFileCleanup.java) | 0 | 0 | — |
| study.checkpoint | [CheckpointEntry](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/CheckpointEntry.java) | 0 | 0 | — |
| study.checkpoint | [CheckpointRestorer](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/CheckpointRestorer.java) | 24 | 6 | notes (1), study (15) |
| study.checkpoint | [CheckpointSessionStatus](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/CheckpointSessionStatus.java) | 1 | 1 | — |
| study.checkpoint | [CheckpointVerification](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/CheckpointVerification.java) | 0 | 0 | — |
| study.checkpoint | [RecoveryMode](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/RecoveryMode.java) | 0 | 0 | — |
| study.checkpoint | [RetainedViews](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/RetainedViews.java) | 14 | 8 | notes (1), study (10) |
| study.checkpoint | [StudyCheckpoints](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/StudyCheckpoints.java) | 18 | 7 | notes (1), study (3) |
| study.checkpoint.codec | [CheckpointBuffer](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointBuffer.java) | 2 | 0 | — |
| study.checkpoint.codec | [CheckpointDigests](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointDigests.java) | 9 | 1 | notes (4), study (5) |
| study.checkpoint.codec | [CheckpointFormat](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointFormat.java) | 0 | 0 | — |
| study.checkpoint.codec | [CheckpointLayout](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointLayout.java) | 0 | 0 | — |
| study.checkpoint.codec | [CheckpointLimit](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointLimit.java) | 0 | 0 | — |
| study.checkpoint.codec | [CheckpointLimitExceeded](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointLimitExceeded.java) | 1 | 1 | — |
| study.checkpoint.codec | [CheckpointReader](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointReader.java) | 20 | 1 | notes (2), study (9) |
| study.checkpoint.codec | [CheckpointWriter](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointWriter.java) | 26 | 1 | notes (1), study (19) |
| study.checkpoint.codec | [SavedDraft](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/SavedDraft.java) | 2 | 2 | study (1) |
| study.checkpoint.codec | [SavedFrame](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/SavedFrame.java) | 2 | 2 | study (1) |
| study.checkpoint.codec | [SavedSession](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/SavedSession.java) | 3 | 3 | study (1) |
| study.checkpoint.codec | [SavedStudy](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/SavedStudy.java) | 4 | 2 | study (2) |
| study.checkpoint.codec | [SavedView](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/SavedView.java) | 1 | 1 | study (1) |
| study.checkpoint.codec | [StudyCheckpointSerializer](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/StudyCheckpointSerializer.java) | 4 | 2 | study (1) |

## Tests · notes (2)

| Package | Type | Internal | API | Other projects |
| --- | --- | ---: | ---: | --- |
| knowledge | [NoteReferenceTest](../../notes/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteReferenceTest.java) | 1 | — | — |
| text | [LineEndingsTest](../../notes/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/text/LineEndingsTest.java) | 1 | — | — |

## Tests · study (7)

| Package | Type | Internal | API | Other projects |
| --- | --- | ---: | ---: | --- |
| recap | [RecapWorkflowTest](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/RecapWorkflowTest.java) | 20 | — | notes (9) |
| revision | [GuidedRevisionTest](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/revision/GuidedRevisionTest.java) | 5 | — | notes (1) |
| study | [StudyEngineSessionTest](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/StudyEngineSessionTest.java) | 34 | — | notes (5) |
| study.model | [EnhancementReviewTest](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/EnhancementReviewTest.java) | 2 | — | — |
| study.session | [ExplorationSessionsTest](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/ExplorationSessionsTest.java) | 21 | — | notes (3) |
| study.session | [RecapNavigationTest](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/RecapNavigationTest.java) | 15 | — | notes (3) |
| study.source | [StudySourceTest](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/source/StudySourceTest.java) | 10 | — | notes (4) |

## Tests · app (16)

| Package | Type | Internal | API | Other projects |
| --- | --- | ---: | ---: | --- |
| cli | [InterruptedLine](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/InterruptedLine.java) | 0 | — | — |
| cli | [RecapCliHarness](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCliHarness.java) | 5 | — | study (2) |
| cli | [RecapCliTest](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCliTest.java) | 11 | — | notes (8), study (1) |
| cli | [RecapCommandLoopTest](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCommandLoopTest.java) | 5 | — | notes (2), study (1) |
| cli | [RecapSourceIsolationTest](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapSourceIsolationTest.java) | 8 | — | notes (5), study (2) |
| cli | [RevisionCommandsTest](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RevisionCommandsTest.java) | 6 | — | notes (2), study (2) |
| cli | [StudyCheckpointTest](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/StudyCheckpointTest.java) | 22 | — | notes (8), study (6) |
| cli.input | [RecapCommandParserTest](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/RecapCommandParserTest.java) | 29 | — | notes (2), study (8) |
| cli.input | [RecapOptionsTest](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/RecapOptionsTest.java) | 2 | — | study (1) |
| sample | [SampleStudyTest](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/sample/SampleStudyTest.java) | 10 | — | notes (2), study (7) |
| storage.markdown | [MarkdownNoteRepositoryTest](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownNoteRepositoryTest.java) | 5 | — | notes (4) |
| storage.markdown | [MarkdownNoteTest](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownNoteTest.java) | 2 | — | notes (1) |
| storage.study | [StudyFileStoreTest](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/StudyFileStoreTest.java) | 7 | — | notes (3) |
| study | [StudyWorkflowEngineTest](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/StudyWorkflowEngineTest.java) | 37 | — | notes (4), study (30) |
| study.checkpoint | [StudyCheckpointsTest](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/StudyCheckpointsTest.java) | 26 | — | notes (5), study (12) |
| study.checkpoint.codec | [StudyCheckpointSerializerTest](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/StudyCheckpointSerializerTest.java) | 32 | — | notes (2), study (19) |
