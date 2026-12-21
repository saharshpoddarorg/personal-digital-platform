# Java dependency snapshot · 2026-12-21

At implementation `40552c2`. [Findings and priorities](2026-12-21-review.md) · [Verification](../sessions/2026-12-21-architecture.md).

All 167 production and 25 test source files in this snapshot have unique simple names. Links follow the working tree. Counts and references describe this commit only.

## How to read the tables

Java 25 `jdeps -verbose:class -filter:none` on all three production JARs and then the three compiled test directories supplied direct references. A second production run with `-apionly` identified project types visible in public and protected signatures. Fold generated classes into their enclosing file, exclude self references, JDK and external types, and deduplicate directed pairs. Supplement with a scan for unique project type names after removing ordinary imports, comments and literals. The source scan is heuristic. Its eight extra pairs appear below. Counts include sealed alternatives and do not indicate runtime frequency.

The source and bytecode union has 827 production pairs and 287 test pairs. Compiled production alone has 819 pairs. Both show the same package cycle. The 328 API pairs are a subset, not additional references.

Source additions beyond bytecode: ‹ExplorationCommands → ExplorationAction›, ‹RecapCliMessages → RecapOptions›, ‹RecapCommandLoop → NoteMatch›, ‹RevisionCommands → RevisionAction›, ‹StudyTransitionPresenter → RejectedActivity›, ‹StudyWorkflowEngine → NavigationActivity›, ‹StudyWorkflowEngine → SessionActivity›, ‹StudyWorkflowEngine → StudyView›.

Test callers count distinct test files directly naming a type. Zero does not imply a lack of coverage. Cases count executed JUnit invocations, including parameters. Nested tests are grouped with their source and the CLI harness is a helper.

## Package dependencies

Package names omit the shared prefix. The root package contains Application.

| Module | Package | Files | Other production packages used |
|---|---|---:|---|
| app | (root) | 1 | cli, recap, sample |
| app | cli | 8 | cli.command, cli.input, cli.output, knowledge, knowledge.search, recap, recap.note, recap.recommendation, recap.request, recap.result, sample, storage.study, study, study.activity, study.checkpoint, study.model, study.session, study.source, study.transition, workflow |
| app | cli.command | 26 | knowledge, recap.request, study.activity, study.checkpoint, study.model |
| app | cli.input | 6 | cli.command, knowledge, knowledge.search, recap.request, study.activity, study.checkpoint, study.model, workflow |
| app | cli.output | 7 | cli.command, cli.input, knowledge, knowledge.search, recap.note, recap.recommendation, recap.request, recap.result, sample, storage, storage.study, study.checkpoint, study.model, study.session, study.transition, text, workflow |
| notes | knowledge | 4 | text |
| notes | knowledge.search | 2 | knowledge, text |
| study | recap | 1 | knowledge, knowledge.search, recap.note, recap.request, recap.result, workflow |
| notes | recap.note | 5 | knowledge, text |
| study | recap.recommendation | 3 | recap.note |
| study | recap.request | 3 | knowledge, knowledge.search |
| study | recap.result | 6 | knowledge, knowledge.search, recap.note, workflow |
| study | revision | 3 | recap.note, text, workflow |
| app | sample | 1 | knowledge.search, recap, recap.note, storage.markdown, study.checkpoint, study.source |
| app | storage | 1 | — |
| app | storage.markdown | 6 | knowledge, knowledge.search, recap.note, recap.request, recap.result, storage, storage.study, study.model, study.source, text |
| app | storage.study | 4 | knowledge, storage |
| study | study | 1 | knowledge, recap.request, recap.result, study.activity, study.enhancement, study.model, study.session, study.source, study.transition, workflow |
| study | study.activity | 15 | recap.request, study.model |
| app | study.checkpoint | 6 | knowledge, recap.request, recap.result, revision, storage.study, study.checkpoint.codec, study.model, study.session, study.source, workflow |
| app | study.checkpoint.codec | 12 | knowledge, knowledge.search, recap.note, recap.request, recap.result, revision, study.model, study.session, text |
| study | study.enhancement | 2 | knowledge, recap.request, recap.result, study.activity, study.model, study.session, study.source, study.transition, workflow |
| study | study.model | 15 | recap.note, recap.request, recap.result, revision, text |
| study | study.session | 7 | knowledge, knowledge.search, recap.request, recap.result, revision, study.model, study.source, study.transition, text, workflow |
| study | study.source | 3 | knowledge, recap, recap.request, recap.result, study.model, workflow |
| study | study.transition | 15 | study.model, study.session |
| notes | text | 2 | — |
| study | workflow | 2 | knowledge |

## notes production

| Source | Production callers | Test callers | Direct references | Other modules’ types in API |
|---|---:|---:|---|---|
| [`NoteAccessFailure`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteAccessFailure.java) | 23 | 11 | NoteAccessOperation, NoteAccessReason | — |
| [`NoteAccessOperation`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteAccessOperation.java) | 4 | 3 | — | — |
| [`NoteAccessReason`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteAccessReason.java) | 3 | 2 | — | — |
| [`NoteReference`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteReference.java) | 15 | 15 | TextChecks | — |
| [`NoteMatch`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/search/NoteMatch.java) | 11 | 5 | NoteReference | — |
| [`NoteSearch`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/search/NoteSearch.java) | 4 | 10 | NoteAccessFailure, NoteMatch, TextChecks | — |
| [`RecapNote`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/note/RecapNote.java) | 14 | 8 | — | — |
| [`RecapReader`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/note/RecapReader.java) | 3 | 10 | NoteAccessFailure, NoteReference, RecapNote | — |
| [`RevisionQuestion`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/note/RevisionQuestion.java) | 6 | 5 | TextChecks | — |
| [`StudyNote`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/note/StudyNote.java) | 3 | 2 | RecapNote, RevisionQuestion | — |
| [`StudyReader`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/note/StudyReader.java) | 2 | 2 | NoteAccessFailure, NoteReference, RecapNote, RecapReader, StudyNote | — |
| [`LineEndings`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/text/LineEndings.java) | 7 | 1 | — | — |
| [`TextChecks`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/text/TextChecks.java) | 7 | 0 | — | — |

## notes tests

| Source | Cases | Direct references |
|---|---:|---|
| [`NoteReferenceTest`](../../notes/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteReferenceTest.java) | 5 | NoteReference |
| [`LineEndingsTest`](../../notes/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/text/LineEndingsTest.java) | 2 | LineEndings |

## study production

| Source | Production callers | Test callers | Direct references | Other modules’ types in API |
|---|---:|---:|---|---|
| [`RecapWorkflow`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/RecapWorkflow.java) | 4 | 11 | ExecutionMode, NoteAccessFailure, NoteFound, NoteNotFound, NoteReference, NoteSearch, RecapNote, RecapReader, RecapRequest, RecapResult, SearchNotes, SearchResults, SelectNote, StudyNote, StudyReader, StudyResult, UnsupportedMode | NoteAccessFailure, NoteSearch, RecapReader |
| [`RecapRecommendationProvider`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/recommendation/RecapRecommendationProvider.java) | 1 | 0 | RecapNote, RecapSuggestion, RecommendationAction | RecapNote |
| [`RecapSuggestion`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/recommendation/RecapSuggestion.java) | 4 | 0 | RecommendationAction | — |
| [`RecommendationAction`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/recommendation/RecommendationAction.java) | 3 | 0 | — | — |
| [`RecapRequest`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/request/RecapRequest.java) | 19 | 8 | SearchNotes, SelectNote | — |
| [`SearchNotes`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/request/SearchNotes.java) | 8 | 6 | NoteSearch, RecapRequest | — |
| [`SelectNote`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/request/SelectNote.java) | 14 | 8 | NoteReference, RecapRequest | NoteReference |
| [`NoteFound`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/NoteFound.java) | 16 | 5 | RecapNote, RecapResult | RecapNote |
| [`NoteNotFound`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/NoteNotFound.java) | 6 | 1 | NoteReference, RecapResult | NoteReference |
| [`RecapResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/RecapResult.java) | 14 | 3 | NoteFound, NoteNotFound, SearchResults, UnsupportedMode | — |
| [`SearchResults`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/SearchResults.java) | 11 | 5 | NoteMatch, RecapResult | NoteMatch |
| [`StudyResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/StudyResult.java) | 8 | 4 | NoteFound, RecapResult, RevisionQuestion | RevisionQuestion |
| [`UnsupportedMode`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/UnsupportedMode.java) | 5 | 1 | ExecutionMode, RecapResult | — |
| [`GuidedRevision`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/revision/GuidedRevision.java) | 8 | 1 | ExecutionMode, RevisionPosition, RevisionQuestion, RevisionStep, TextChecks | RevisionQuestion |
| [`RevisionPosition`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/revision/RevisionPosition.java) | 5 | 1 | GuidedRevision | — |
| [`RevisionStep`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/revision/RevisionStep.java) | 2 | 1 | — | — |
| [`StudyWorkflowEngine`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/StudyWorkflowEngine.java) | 1 | 2 | AnswerQuestion, CloseSession, DraftDiscarded, DraftStartResult, DraftStarted, EditEnhancement, EnhancementFrame, EnhancementHandler, EnhancementWorkflow, ExecutionMode, ExplorationSession, ExplorationSessions, FocusTransition, LookupActivity, LookupTransition, NavigationActivity, NoteAccessFailure, NoteFound, NoteNotFound, NoteView, ObjectiveChanged, OpenEnhancement, RecapNavigation, RecapRequest, RecapResult, RecapView, RefreshResult, RefreshTransition, RejectedActivity, ResumeRevision, ReviewEnhancement, RevisionActivity, RevisionResult, RevisionReturnResult, RevisionTransition, SearchResults, SessionActivity, SessionClosed, SessionDraft, SessionOutcome, SessionRestarted, SessionRevision, SetObjective, StartDraft, StudyActivity, StudyResult, StudySource, StudyTransition, StudyView, SwitchSession, UnavailableSession, UnsupportedMode, WorkflowEngine | NoteAccessFailure |
| [`AnswerQuestion`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/AnswerQuestion.java) | 3 | 1 | StudyActivity | — |
| [`CloseSession`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/CloseSession.java) | 3 | 1 | SessionOutcome, StudyActivity | — |
| [`EditEnhancement`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/EditEnhancement.java) | 3 | 1 | StudyActivity | — |
| [`LookupActivity`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/LookupActivity.java) | 3 | 2 | RecapRequest, StudyActivity | — |
| [`NavigationActivity`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/NavigationActivity.java) | 4 | 2 | StudyActivity | — |
| [`OpenEnhancement`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/OpenEnhancement.java) | 3 | 2 | StudyActivity | — |
| [`ResumeRevision`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/ResumeRevision.java) | 3 | 1 | StudyActivity | — |
| [`ReviewDecision`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/ReviewDecision.java) | 3 | 2 | — | — |
| [`ReviewEnhancement`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/ReviewEnhancement.java) | 7 | 2 | ReviewDecision, StudyActivity | — |
| [`RevisionActivity`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/RevisionActivity.java) | 3 | 1 | StudyActivity | — |
| [`SessionActivity`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/SessionActivity.java) | 3 | 1 | StudyActivity | — |
| [`SetObjective`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/SetObjective.java) | 3 | 1 | StudyActivity | — |
| [`StartDraft`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/StartDraft.java) | 3 | 1 | StudyActivity | — |
| [`StudyActivity`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/StudyActivity.java) | 18 | 2 | AnswerQuestion, CloseSession, EditEnhancement, LookupActivity, NavigationActivity, OpenEnhancement, ResumeRevision, ReviewEnhancement, RevisionActivity, SessionActivity, SetObjective, StartDraft, SwitchSession | — |
| [`SwitchSession`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/SwitchSession.java) | 3 | 1 | StudyActivity | — |
| [`EnhancementHandler`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/enhancement/EnhancementHandler.java) | 1 | 0 | EnhancementFrame, EnhancementView, EnhancementWorkflow, ExplorationSession, ExplorationSessions, FocusTransition, NoteAccessFailure, NoteView, RecapNavigation, RejectedActivity, ReviewEnhancement, ReviewResult, ReviewTransition, RevisionFrame, SessionDraft, StudyFrame, StudyTransition | NoteAccessFailure |
| [`EnhancementWorkflow`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/enhancement/EnhancementWorkflow.java) | 2 | 0 | EnhancementPublicationResult, EnhancementReview, EnhancementTarget, ExecutionMode, ExplorationSession, NoteAccessFailure, NoteFound, NoteView, RecapRequest, RecapResult, RecapView, ReviewDecision, ReviewEnhancement, ReviewResult, ReviewStatus, SelectNote, SessionDraft, StudyResult, StudySource | NoteAccessFailure |
| [`EnhancementFrame`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/EnhancementFrame.java) | 8 | 1 | NoteView, StudyFrame | — |
| [`EnhancementReview`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/EnhancementReview.java) | 8 | 2 | ReviewStatus | — |
| [`EnhancementView`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/EnhancementView.java) | 7 | 0 | EnhancementReview, SelectNote, StudyView | — |
| [`NoteView`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/NoteView.java) | 18 | 4 | GuidedRevision, NoteFound, RecapNote, RecapRequest, RecapResult, RecapView, RevisionQuestion, SelectNote | RevisionQuestion |
| [`QuestionView`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/QuestionView.java) | 5 | 2 | StudyView | — |
| [`RecapView`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/RecapView.java) | 16 | 3 | NoteFound, NoteView, RecapRequest, RecapResult, SearchNotes, SearchResults, SearchView, SelectNote, StudyFrame, StudyResult, StudyView | — |
| [`ReviewStatus`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/ReviewStatus.java) | 6 | 2 | — | — |
| [`RevisionFrame`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/RevisionFrame.java) | 7 | 0 | GuidedRevision, NoteView, StudyFrame | — |
| [`SearchView`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/SearchView.java) | 5 | 4 | RecapRequest, RecapResult, RecapView, SearchNotes, SearchResults | — |
| [`SessionDraft`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/SessionDraft.java) | 13 | 3 | EnhancementReview, NoteFound, NoteView, RecapView, SelectNote, TextChecks | — |
| [`SessionOutcome`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/SessionOutcome.java) | 14 | 3 | — | — |
| [`StudyFrame`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/StudyFrame.java) | 10 | 3 | EnhancementFrame, EnhancementView, GuidedRevision, NoteFound, NoteView, QuestionView, RecapNote, RecapView, RevisionFrame, SelectNote, SessionDraft, StudyView | — |
| [`StudyView`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/StudyView.java) | 12 | 0 | EnhancementView, QuestionView, RecapView | — |
| [`Visit`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/Visit.java) | 9 | 1 | EnhancementFrame, GuidedRevision, NoteView, RecapRequest, RevisionFrame, SearchNotes, SearchResults, SearchView, SelectNote, StudyFrame, VisitKind | — |
| [`VisitKind`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/VisitKind.java) | 4 | 1 | — | — |
| [`DraftStartResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/DraftStartResult.java) | 5 | 1 | — | — |
| [`ExplorationSession`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/ExplorationSession.java) | 8 | 5 | DraftStartResult, EnhancementFrame, ExecutionMode, NoteAccessFailure, NoteFound, NoteMatch, NoteNotFound, NoteView, RecapNavigation, RecapRequest, RecapResult, RecapView, RefreshResult, SearchResults, SessionDraft, SessionRevision, StudyFrame, StudyResult, StudySource, StudyView, TextChecks, UnsupportedMode, Visit | NoteAccessFailure, NoteMatch |
| [`ExplorationSessions`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/ExplorationSessions.java) | 12 | 5 | ExplorationSession, FocusTransition, RecapNavigation, RevisionResult, RevisionReturnResult, SessionOutcome, SessionRevision, Visit | — |
| [`RecapNavigation`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/RecapNavigation.java) | 7 | 3 | EnhancementFrame, NoteMatch, RevisionFrame, SearchResults, SearchView, StudyFrame, Visit | NoteMatch |
| [`RefreshResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/RefreshResult.java) | 4 | 1 | — | — |
| [`RevisionReturnResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/RevisionReturnResult.java) | 2 | 0 | — | — |
| [`SessionRevision`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/SessionRevision.java) | 3 | 1 | ExecutionMode, GuidedRevision, NoteView, RecapNavigation, RevisionFrame, RevisionResult, RevisionStep, StudyFrame | — |
| [`EnhancementPublicationResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/source/EnhancementPublicationResult.java) | 3 | 0 | — | — |
| [`EnhancementTarget`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/source/EnhancementTarget.java) | 4 | 0 | EnhancementPublicationResult, NoteAccessFailure, SessionDraft, StudySource | NoteAccessFailure |
| [`StudySource`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/source/StudySource.java) | 12 | 9 | EnhancementTarget, ExecutionMode, NoteAccessFailure, NoteAccessOperation, NoteAccessReason, RecapRequest, RecapWorkflow, StudyResult | NoteAccessFailure |
| [`DraftDiscarded`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/DraftDiscarded.java) | 3 | 1 | StudyTransition, StudyView | — |
| [`DraftStarted`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/DraftStarted.java) | 3 | 1 | SessionDraft, StudyTransition | — |
| [`FocusTransition`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/FocusTransition.java) | 5 | 1 | StudyTransition, StudyView | — |
| [`LookupTransition`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/LookupTransition.java) | 3 | 0 | RecapView, StudyTransition | — |
| [`ObjectiveChanged`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/ObjectiveChanged.java) | 3 | 1 | StudyTransition | — |
| [`RefreshTransition`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/RefreshTransition.java) | 3 | 1 | RefreshResult, StudyTransition, StudyView | — |
| [`RejectedActivity`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/RejectedActivity.java) | 4 | 2 | StudyTransition | — |
| [`ReviewResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/ReviewResult.java) | 6 | 0 | — | — |
| [`ReviewTransition`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/ReviewTransition.java) | 3 | 0 | EnhancementView, ReviewResult, StudyTransition | — |
| [`RevisionResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/RevisionResult.java) | 5 | 2 | — | — |
| [`RevisionTransition`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/RevisionTransition.java) | 4 | 1 | RevisionResult, StudyTransition, StudyView | — |
| [`SessionClosed`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/SessionClosed.java) | 3 | 1 | SessionOutcome, StudyTransition | — |
| [`SessionRestarted`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/SessionRestarted.java) | 3 | 1 | StudyTransition | — |
| [`StudyTransition`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/StudyTransition.java) | 16 | 2 | DraftDiscarded, DraftStarted, FocusTransition, LookupTransition, ObjectiveChanged, RefreshTransition, RejectedActivity, ReviewTransition, RevisionTransition, SessionClosed, SessionRestarted, UnavailableSession | — |
| [`UnavailableSession`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/UnavailableSession.java) | 3 | 1 | StudyTransition | — |
| [`ExecutionMode`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/workflow/ExecutionMode.java) | 16 | 8 | — | — |
| [`WorkflowEngine`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/workflow/WorkflowEngine.java) | 2 | 1 | NoteAccessFailure | NoteAccessFailure |

## study tests

| Source | Cases | Direct references |
|---|---:|---|
| [`RecapWorkflowTest`](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/RecapWorkflowTest.java) | 7 | ExecutionMode, NoteAccessFailure, NoteFound, NoteMatch, NoteNotFound, NoteReference, NoteSearch, RecapNote, RecapReader, RecapRequest, RecapResult, RecapWorkflow, RevisionQuestion, SearchNotes, SearchResults, SelectNote, StudyNote, StudyReader, StudyResult, UnsupportedMode |
| [`GuidedRevisionTest`](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/revision/GuidedRevisionTest.java) | 6 | ExecutionMode, GuidedRevision, RevisionPosition, RevisionQuestion, RevisionStep |
| [`StudyEngineSessionTest`](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/StudyEngineSessionTest.java) | 6 | CloseSession, DraftDiscarded, DraftStarted, ExecutionMode, ExplorationSession, ExplorationSessions, LookupActivity, NavigationActivity, NoteAccessFailure, NoteReference, NoteSearch, ObjectiveChanged, OpenEnhancement, RecapNote, RecapReader, RecapRequest, RecapWorkflow, RefreshResult, RefreshTransition, RejectedActivity, SelectNote, SessionActivity, SessionClosed, SessionDraft, SessionOutcome, SessionRestarted, SetObjective, StartDraft, StudyActivity, StudySource, StudyTransition, StudyWorkflowEngine, SwitchSession, UnavailableSession |
| [`EnhancementReviewTest`](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/EnhancementReviewTest.java) | 2 | EnhancementReview, ReviewStatus |
| [`ExplorationSessionsTest`](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/ExplorationSessionsTest.java) | 14 | DraftStartResult, ExecutionMode, ExplorationSession, ExplorationSessions, NoteFound, NoteReference, NoteView, QuestionView, RecapNavigation, RecapNote, RecapView, RevisionQuestion, RevisionResult, SearchNotes, SearchResults, SearchView, SelectNote, SessionDraft, SessionOutcome, SessionRevision, StudyFrame |
| [`RecapNavigationTest`](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/RecapNavigationTest.java) | 2 | NoteFound, NoteMatch, NoteReference, NoteView, RecapNavigation, RecapNote, RecapRequest, RecapResult, RecapView, SearchNotes, SearchResults, SearchView, SelectNote, StudyFrame, StudyResult |
| [`StudySourceTest`](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/source/StudySourceTest.java) | 1 | ExecutionMode, NoteAccessFailure, NoteReference, NoteSearch, RecapReader, RecapRequest, RecapWorkflow, SearchNotes, StudyResult, StudySource |

## app production

| Source | Production callers | Test callers | Direct references | Other modules’ types in API |
|---|---:|---:|---|---|
| [`Application`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/Application.java) | 0 | 0 | RecapCli, RecapWorkflow, SampleStudy | RecapWorkflow |
| [`CheckpointCommands`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/CheckpointCommands.java) | 1 | 0 | CheckpointManagementCommand, CheckpointNotice, DeleteSaveCommand, ExecutionMode, ExplorationSessions, InspectSaveCommand, ListSavesCommand, NoteAccessFailure, RecapOutput, RecoverSessionCommand, RecoveryCommand, RecoveryMode, RestoreStudyCommand, SaveResult, StudyCheckpoints, StudySource | ExecutionMode, ExplorationSessions, NoteAccessFailure, StudySource |
| [`CommandLoopOutcome`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/CommandLoopOutcome.java) | 2 | 0 | — | — |
| [`ExplorationCommands`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/ExplorationCommands.java) | 1 | 0 | CheckpointCommands, CheckpointManagementCommand, CloseSession, CloseSessionCommand, EditEnhancement, EditEnhancementCommand, EnhanceCommand, ExecutionMode, ExplorationAction, ExplorationCommand, ExplorationSession, ExplorationSessions, NavigationActivity, NoteAccessFailure, NoteMatch, OpenEnhancement, RecapOutput, RecoveryCommand, ResumeRevision, ResumeRevisionCommand, ReviewEnhancement, ReviewEnhancementCommand, RevisionCommand, RevisionCommands, SessionActivity, SessionOutcome, SetObjective, SetObjectiveCommand, StartDraft, StartDraftCommand, StudyActivity, StudyCheckpoints, StudySource, StudyTransition, StudyTransitionPresenter, StudyWorkflowEngine, SwitchSession, SwitchSessionCommand, WorkflowEngine | ExecutionMode, NoteAccessFailure, NoteMatch, StudyActivity, StudySource |
| [`RecapCli`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCli.java) | 1 | 1 | CommandLoopOutcome, ExecutionMode, NoteAccessFailure, RecapCommandLoop, RecapInput, RecapOptions, RecapOutput, RecapWorkflow, SampleStudy, StudyCheckpoints, StudySource | RecapWorkflow, StudySource |
| [`RecapCommandLoop`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCommandLoop.java) | 1 | 0 | CheckpointManagementCommand, CheckpointNotice, CommandLoopOutcome, DoneCommand, ExecutionMode, ExplorationCommand, ExplorationCommands, LookupActivity, LookupCommand, NoteAccessFailure, NoteFound, NoteMatch, NoteNotFound, PauseCommand, RecapCommand, RecapInput, RecapOptions, RecapOutput, RecapRequest, RecapResult, RecapView, RecoveryCommand, SearchResults, StudyActivity, StudyCheckpoints, StudyResult, StudySource, UnsupportedMode | NoteAccessFailure, StudySource |
| [`RecapInput`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapInput.java) | 2 | 0 | InputProblem, InvalidInput, NoteMatch, RecapCommand, RecapCommandParser, RecapCommandSyntax, RecapOutput | NoteMatch |
| [`RevisionCommands`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RevisionCommands.java) | 2 | 0 | AnswerCommand, AnswerQuestion, RecapOutput, RevisionAction, RevisionActivity, RevisionCommand, RevisionNotice, RevisionResult, RevisionTransition, StudyActivity, StudyView | RevisionTransition, StudyActivity, StudyView |
| [`StudyTransitionPresenter`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/StudyTransitionPresenter.java) | 1 | 0 | DraftDiscarded, DraftStartResult, DraftStarted, EnhancementView, ExplorationSession, ExplorationSessions, FocusTransition, InputProblem, LookupTransition, NavigationActivity, NoteFound, NoteView, ObjectiveChanged, QuestionView, RecapNote, RecapOutput, RecapRecommendationProvider, RecapSuggestion, RecapView, RecoverSessionCommand, RecoveryCommand, RecoveryMode, RefreshResult, RefreshTransition, RejectedActivity, ReviewResult, ReviewTransition, RevisionCommands, RevisionNotice, RevisionTransition, SessionClosed, SessionDraft, SessionOutcome, SessionRestarted, StudyActivity, StudyTransition, StudyView, UnavailableSession | ExplorationSessions, StudyActivity, StudyTransition |
| [`AnswerCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/AnswerCommand.java) | 3 | 0 | RevisionCommand | — |
| [`CheckpointManagementCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/CheckpointManagementCommand.java) | 7 | 0 | DeleteSaveCommand, InspectSaveCommand, ListSavesCommand, RecapCommand | — |
| [`CloseSessionCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/CloseSessionCommand.java) | 3 | 0 | ExplorationCommand, SessionOutcome | SessionOutcome |
| [`DeleteSaveCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/DeleteSaveCommand.java) | 3 | 0 | CheckpointManagementCommand | — |
| [`DoneCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/DoneCommand.java) | 3 | 0 | RecapCommand | — |
| [`EditEnhancementCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/EditEnhancementCommand.java) | 3 | 1 | ExplorationCommand | — |
| [`EnhanceCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/EnhanceCommand.java) | 3 | 0 | ExplorationCommand | — |
| [`ExplorationAction`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/ExplorationAction.java) | 3 | 0 | ExplorationCommand, RecapCommandSyntax | — |
| [`ExplorationCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/ExplorationCommand.java) | 14 | 1 | CloseSessionCommand, EditEnhancementCommand, EnhanceCommand, ExplorationAction, RecapCommand, ResumeRevisionCommand, ReviewEnhancementCommand, RevisionCommand, SetObjectiveCommand, StartDraftCommand, SwitchSessionCommand | — |
| [`InspectSaveCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/InspectSaveCommand.java) | 3 | 0 | CheckpointManagementCommand | — |
| [`ListSavesCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/ListSavesCommand.java) | 3 | 0 | CheckpointManagementCommand | — |
| [`LookupCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/LookupCommand.java) | 3 | 1 | RecapCommand, RecapRequest | RecapRequest |
| [`NumberedChoices`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/NumberedChoices.java) | 3 | 0 | — | — |
| [`PauseCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/PauseCommand.java) | 3 | 1 | RecapCommand | — |
| [`RecapCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RecapCommand.java) | 10 | 1 | CheckpointManagementCommand, DoneCommand, ExplorationCommand, LookupCommand, PauseCommand, RecoveryCommand | — |
| [`RecapCommandSyntax`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RecapCommandSyntax.java) | 10 | 0 | NoteReference | NoteReference |
| [`RecoverSessionCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RecoverSessionCommand.java) | 4 | 1 | RecoveryCommand, RecoveryMode | — |
| [`RecoveryCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RecoveryCommand.java) | 7 | 0 | RecapCommand, RecoverSessionCommand, RestoreStudyCommand | — |
| [`RestoreStudyCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RestoreStudyCommand.java) | 3 | 1 | RecoveryCommand | — |
| [`ResumeRevisionCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/ResumeRevisionCommand.java) | 3 | 1 | ExplorationCommand | — |
| [`ReviewEnhancementCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/ReviewEnhancementCommand.java) | 3 | 1 | ExplorationCommand, ReviewEnhancement | ReviewEnhancement |
| [`RevisionAction`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RevisionAction.java) | 3 | 1 | RecapCommandSyntax, RevisionCommand | — |
| [`RevisionCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RevisionCommand.java) | 5 | 0 | AnswerCommand, ExplorationCommand, RevisionAction | — |
| [`SetObjectiveCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/SetObjectiveCommand.java) | 3 | 0 | ExplorationCommand | — |
| [`StartDraftCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/StartDraftCommand.java) | 3 | 1 | ExplorationCommand | — |
| [`SwitchSessionCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/SwitchSessionCommand.java) | 3 | 1 | ExplorationCommand | — |
| [`CheckpointCommandParser`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/CheckpointCommandParser.java) | 1 | 0 | CommandNumber, DeleteSaveCommand, InputProblem, InspectSaveCommand, InvalidInput, ListSavesCommand, RecapCommand, RecapCommandSyntax, RecoverSessionCommand, RecoveryMode | — |
| [`CommandNumber`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/CommandNumber.java) | 2 | 0 | InputProblem, InvalidInput | — |
| [`InputProblem`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/InputProblem.java) | 8 | 1 | — | — |
| [`InvalidInput`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/InvalidInput.java) | 4 | 1 | InputProblem | — |
| [`RecapCommandParser`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/RecapCommandParser.java) | 1 | 1 | AnswerCommand, CheckpointCommandParser, CloseSessionCommand, CommandNumber, DoneCommand, EditEnhancementCommand, EnhanceCommand, ExplorationAction, ExplorationCommand, InputProblem, InvalidInput, LookupCommand, NoteMatch, NoteReference, NumberedChoices, PauseCommand, RecapCommand, RecapCommandSyntax, RecapRequest, RestoreStudyCommand, ResumeRevisionCommand, ReviewDecision, ReviewEnhancement, ReviewEnhancementCommand, RevisionAction, SearchNotes, SelectNote, SessionOutcome, SetObjectiveCommand, StartDraftCommand, SwitchSessionCommand | NoteMatch |
| [`RecapOptions`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/RecapOptions.java) | 3 | 1 | ExecutionMode | ExecutionMode |
| [`CheckpointNotice`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/CheckpointNotice.java) | 4 | 1 | — | — |
| [`RecapCliMessages`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RecapCliMessages.java) | 2 | 1 | CheckpointNotice, DraftStartResult, ExecutionMode, InputProblem, LineEndings, NoteAccessFailure, NoteAccessOperation, RecapCommandSyntax, RecapOptions, RecapSuggestion, RecommendationAction, SampleStudy, StudyFileStore | DraftStartResult, ExecutionMode, NoteAccessFailure, RecapSuggestion |
| [`RecapOutput`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RecapOutput.java) | 7 | 1 | CheckpointEntry, CheckpointNotice, CheckpointSessionStatus, DraftStartResult, EnhancementView, ExecutionMode, ExplorationSessions, InputProblem, NoteAccessFailure, QuestionView, RecapCliMessages, RecapCommandSyntax, RecapResultFormatter, RecapSessionFormatter, RecapSuggestion, RecapView, ReviewResult, RevisionFormatter, RevisionNotice, SessionDraft, SessionOutcome, Visit | DraftStartResult, EnhancementView, ExecutionMode, ExplorationSessions, NoteAccessFailure, QuestionView, RecapSuggestion, RecapView, ReviewResult, SessionDraft, SessionOutcome, Visit |
| [`RecapResultFormatter`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RecapResultFormatter.java) | 1 | 1 | LineEndings, NoteFound, NoteMatch, NoteReference, NoteView, NumberedChoices, RecapCommandSyntax, RecapNote, RecapView, SearchResults, SearchView | RecapView |
| [`RecapSessionFormatter`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RecapSessionFormatter.java) | 1 | 0 | CheckpointSessionStatus, CheckpointVerification, EnhancementReview, EnhancementView, ExplorationSessions, FileType, LineEndings, NoteFound, NoteReference, NoteView, NumberedChoices, RecapCliMessages, RecapCommandSyntax, RecapNote, ReviewResult, ReviewStatus, SelectNote, SessionDraft, SessionOutcome, Visit, VisitKind | EnhancementView, ExplorationSessions, ReviewResult, SessionDraft, SessionOutcome, Visit |
| [`RevisionFormatter`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RevisionFormatter.java) | 1 | 0 | LineEndings, QuestionView, RecapCommandSyntax, RevisionNotice | QuestionView |
| [`RevisionNotice`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RevisionNotice.java) | 4 | 0 | — | — |
| [`SampleStudy`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/sample/SampleStudy.java) | 3 | 1 | EnhancementTarget, MarkdownEnhancements, MarkdownNoteRepository, NoteSearch, RecapReader, RecapWorkflow, StudyCheckpoints, StudySource | RecapWorkflow, StudySource |
| [`FileType`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/FileType.java) | 3 | 0 | — | — |
| [`MarkdownCopy`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownCopy.java) | 1 | 0 | — | — |
| [`MarkdownEnhancements`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownEnhancements.java) | 1 | 1 | EnhancementPublicationResult, EnhancementReview, EnhancementTarget, LineEndings, MarkdownCopy, MarkdownNote, MarkdownNoteRepository, MarkdownSourceChangedException, NoteAccessFailure, NoteFound, NoteReference, NoteView, PublicationCheck, RecapNote, ReviewStatus, SaveResult, SelectNote, SessionDraft, StudyFileStore, StudySource | EnhancementPublicationResult, EnhancementTarget, NoteAccessFailure, SessionDraft, StudySource |
| [`MarkdownNote`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownNote.java) | 3 | 1 | LineEndings, MarkdownRecapInsertion, RevisionQuestion | RevisionQuestion |
| [`MarkdownNoteRepository`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownNoteRepository.java) | 2 | 5 | FileType, MarkdownNote, NoteAccessFailure, NoteAccessOperation, NoteAccessReason, NoteMatch, NoteReference, NoteSearch, RecapNote, StudyNote, StudyReader | NoteAccessFailure, NoteMatch, NoteReference, NoteSearch, StudyNote, StudyReader |
| [`MarkdownRecapInsertion`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownRecapInsertion.java) | 1 | 0 | LineEndings, MarkdownNote | — |
| [`MarkdownSourceChangedException`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownSourceChangedException.java) | 1 | 0 | — | — |
| [`PublicationCheck`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/PublicationCheck.java) | 3 | 1 | NoteAccessFailure | NoteAccessFailure |
| [`SaveResult`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/SaveResult.java) | 4 | 3 | — | — |
| [`StudyFileStore`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/StudyFileStore.java) | 3 | 1 | FileType, NoteAccessFailure, PublicationCheck, SaveResult, TemporaryFileCleanup | NoteAccessFailure |
| [`TemporaryFileCleanup`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/TemporaryFileCleanup.java) | 1 | 1 | — | — |
| [`CheckpointEntry`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/CheckpointEntry.java) | 2 | 2 | — | — |
| [`CheckpointRestorer`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/CheckpointRestorer.java) | 1 | 0 | CheckpointDigests, EnhancementFrame, ExecutionMode, ExplorationSession, ExplorationSessions, GuidedRevision, NoteAccessFailure, NoteNotFound, NoteView, RecapNavigation, RecapRequest, RecapResult, RecapView, RevisionFrame, RevisionPosition, SavedDraft, SavedFrame, SavedSession, SavedStudy, SavedView, SessionDraft, StudyFrame, StudyResult, StudySource, Visit | ExplorationSessions, NoteAccessFailure, StudySource |
| [`CheckpointSessionStatus`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/CheckpointSessionStatus.java) | 3 | 0 | CheckpointVerification | — |
| [`CheckpointVerification`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/CheckpointVerification.java) | 3 | 0 | — | — |
| [`RecoveryMode`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/RecoveryMode.java) | 5 | 2 | — | — |
| [`StudyCheckpoints`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/StudyCheckpoints.java) | 5 | 4 | CheckpointBuffer, CheckpointDigests, CheckpointEntry, CheckpointRestorer, CheckpointSessionStatus, CheckpointVerification, ExplorationSessions, NoteAccessFailure, PublicationCheck, RecoveryMode, SaveResult, SavedSession, SavedStudy, SessionOutcome, StudyCheckpointSerializer, StudyFileStore, StudySource | ExplorationSessions, NoteAccessFailure, StudySource |
| [`CheckpointBuffer`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointBuffer.java) | 3 | 0 | — | — |
| [`CheckpointDigests`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointDigests.java) | 4 | 1 | NoteFound, NoteMatch, NoteReference, NoteView, RecapNote, RecapView, RevisionQuestion, SearchResults, SearchView | RecapView |
| [`CheckpointFormat`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointFormat.java) | 2 | 0 | — | — |
| [`CheckpointLayout`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointLayout.java) | 2 | 0 | — | — |
| [`CheckpointReader`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointReader.java) | 1 | 0 | CheckpointBuffer, CheckpointDigests, CheckpointFormat, CheckpointLayout, EnhancementReview, NoteReference, RecapRequest, ReviewStatus, RevisionPosition, SavedDraft, SavedFrame, SavedSession, SavedStudy, SavedView, SearchNotes, SelectNote, SessionOutcome, TextChecks, Visit, VisitKind | — |
| [`CheckpointWriter`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointWriter.java) | 1 | 1 | CheckpointBuffer, CheckpointDigests, CheckpointFormat, CheckpointLayout, EnhancementFrame, EnhancementReview, ExplorationSession, ExplorationSessions, GuidedRevision, NoteReference, NoteView, RecapNavigation, RecapRequest, RecapView, ReviewStatus, RevisionFrame, RevisionPosition, SearchNotes, SelectNote, SessionDraft, SessionOutcome, StudyFrame, Visit, VisitKind | ExplorationSessions |
| [`SavedDraft`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/SavedDraft.java) | 3 | 1 | EnhancementReview, SavedView | EnhancementReview |
| [`SavedFrame`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/SavedFrame.java) | 3 | 1 | RevisionPosition, SavedView | RevisionPosition |
| [`SavedSession`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/SavedSession.java) | 4 | 1 | SavedDraft, SavedFrame, Visit | Visit |
| [`SavedStudy`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/SavedStudy.java) | 4 | 1 | ExplorationSessions, SavedSession, SessionOutcome | SessionOutcome |
| [`SavedView`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/SavedView.java) | 4 | 1 | RecapRequest | RecapRequest |
| [`StudyCheckpointSerializer`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/StudyCheckpointSerializer.java) | 1 | 1 | CheckpointReader, CheckpointWriter, ExplorationSessions, SavedStudy | ExplorationSessions |

## app tests

| Source | Cases | Direct references |
|---|---:|---|
| [`InterruptedLine`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/InterruptedLine.java) | 0 | — |
| [`RecapCliHarness`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCliHarness.java) | 0 | RecapCli, RecapOutput, RecapWorkflow, StudyCheckpoints, StudySource |
| [`RecapCliTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCliTest.java) | 24 | InterruptedLine, NoteAccessFailure, NoteAccessOperation, NoteAccessReason, NoteMatch, NoteReference, NoteSearch, RecapCliHarness, RecapNote, RecapReader, RecapWorkflow |
| [`RecapCommandLoopTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCommandLoopTest.java) | 37 | MarkdownNoteRepository, NoteSearch, RecapCliHarness, RecapReader, RecapWorkflow |
| [`RecapSourceIsolationTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapSourceIsolationTest.java) | 12 | NoteAccessFailure, NoteReference, NoteSearch, RecapCliHarness, RecapNote, RecapReader, RecapWorkflow, StudySource |
| [`RevisionCommandsTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RevisionCommandsTest.java) | 9 | MarkdownNoteRepository, NoteSearch, RecapCliHarness, RecapReader, RecapWorkflow, StudySource |
| [`StudyCheckpointTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/StudyCheckpointTest.java) | 52 | CheckpointEntry, CheckpointNotice, MarkdownEnhancements, MarkdownNoteRepository, NoteAccessFailure, NoteReference, NoteSearch, RecapCliHarness, RecapCliMessages, RecapNote, RecapReader, RecapWorkflow, RevisionQuestion, StudyCheckpoints, StudyNote, StudyReader, StudySource |
| [`RecapCommandParserTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/RecapCommandParserTest.java) | 35 | EditEnhancementCommand, ExplorationCommand, InputProblem, InvalidInput, LookupCommand, NoteMatch, NoteReference, PauseCommand, RecapCommand, RecapCommandParser, RecapRequest, RecapResultFormatter, RecapView, RecoverSessionCommand, RecoveryMode, RestoreStudyCommand, ResumeRevisionCommand, ReviewDecision, ReviewEnhancement, ReviewEnhancementCommand, RevisionAction, SearchNotes, SearchResults, SearchView, SelectNote, StartDraftCommand, SwitchSessionCommand |
| [`RecapOptionsTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/RecapOptionsTest.java) | 7 | ExecutionMode, RecapOptions |
| [`SampleStudyTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/sample/SampleStudyTest.java) | 7 | ExecutionMode, NoteAccessFailure, NoteFound, NoteReference, RecapRequest, RecapResult, SampleStudy, SelectNote, StudyResult, StudySource |
| [`MarkdownNoteRepositoryTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownNoteRepositoryTest.java) | 4 | MarkdownNoteRepository, NoteAccessFailure, NoteAccessOperation, NoteMatch, NoteReference |
| [`MarkdownNoteTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownNoteTest.java) | 13 | MarkdownNote, RevisionQuestion |
| [`StudyFileStoreTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/StudyFileStoreTest.java) | 8 | NoteAccessFailure, NoteAccessOperation, NoteAccessReason, PublicationCheck, SaveResult, StudyFileStore, TemporaryFileCleanup |
| [`StudyWorkflowEngineTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/StudyWorkflowEngineTest.java) | 4 | AnswerQuestion, EditEnhancement, ExecutionMode, ExplorationSession, ExplorationSessions, FocusTransition, LookupActivity, MarkdownNoteRepository, NavigationActivity, NoteAccessFailure, NoteReference, NoteSearch, NoteView, OpenEnhancement, QuestionView, RecapReader, RecapRequest, RecapWorkflow, RejectedActivity, ResumeRevision, ReviewDecision, ReviewEnhancement, RevisionActivity, RevisionResult, RevisionTransition, SaveResult, SelectNote, StudyActivity, StudyCheckpoints, StudySource, StudyTransition, StudyWorkflowEngine, WorkflowEngine |
| [`StudyCheckpointsTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/StudyCheckpointsTest.java) | 2 | CheckpointEntry, ExplorationSession, ExplorationSessions, NoteAccessFailure, NoteReference, NoteSearch, RecapReader, RecapWorkflow, RecoveryMode, SaveResult, StudyCheckpoints, StudySource |
| [`StudyCheckpointSerializerTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/StudyCheckpointSerializerTest.java) | 21 | CheckpointDigests, CheckpointWriter, EnhancementFrame, EnhancementReview, ExplorationSession, ExplorationSessions, NoteFound, NoteReference, NoteView, RecapNavigation, RecapNote, RecapRequest, ReviewStatus, SavedDraft, SavedFrame, SavedSession, SavedStudy, SavedView, SearchNotes, SearchResults, SearchView, SelectNote, SessionDraft, SessionOutcome, StudyCheckpointSerializer, StudyFrame, Visit, VisitKind |
