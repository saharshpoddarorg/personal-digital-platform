# Direct Java dependencies

This review records the migration baseline. For the later session activities,
see the [engine contract](../../README.md#study-workflow-engine) and
[verification](../sessions/2026-12-20-study-activities.md).

[Design and migration](module-review.md) · [Class decisions](class-inventory.md)

The headings show the optional six-project breakdown. In the current
three-project build, app also owns files, markdown and checkpoints.
Source links point to the project that actually builds each file.

[notes](#notes) · [study](#study) · [files](#files) · [markdown](#markdown) · [checkpoints](#checkpoints) · [app](#app)

## Method

For the `0e6dc70` snapshot, combine Java 25 `jdeps -verbose:class -filter:none` on the
production JAR and compiled tests with source references to the 179 unique top-level
names. Exclude ordinary import declarations, comments and literals when scanning source.
Attribute generated switch helpers and inner classes to their source file. Drop self
references and deduplicate pairs. The two JUnit nested groups belong to RecapCommandLoopTest.
Type names below are unique within this repository. The links go to source.

There are 749 production pairs in bytecode. Six additional source references bring
the total to **755**. They cover explicit enum cases, an erased local type argument
and command-line constants. Test files contribute **253** pairs including references
to test helpers. A pair means one file mentions another type or compiled symbol.
It does not imply method invocation. Reflection, resources, Gradle tasks and configuration
are outside this graph. The [review](module-review.md) covers these separately.

The table splits outgoing references by the proposed owner. In the last column,
`jdeps -apionly` identifies other modules visible through the type's public or protected
binary signatures. The application is an executable, so these observations do not
require it to publish a library. A dash means no project type in that category.


## notes


### notes production

| Source | Same group | Other groups and their types | External signature groups |
|---|---|---|---|
| [`NoteAccessFailure`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteAccessFailure.java) | `NoteAccessOperation`, `NoteAccessReason` | — | — |
| [`NoteAccessOperation`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteAccessOperation.java) | — | — | — |
| [`NoteAccessReason`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteAccessReason.java) | — | — | — |
| [`NoteReference`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteReference.java) | `TextChecks` | — | — |
| [`NoteMatch`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/search/NoteMatch.java) | `NoteReference` | — | — |
| [`NoteSearch`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/search/NoteSearch.java) | `NoteAccessFailure`, `NoteMatch`, `TextChecks` | — | — |
| [`RecapNote`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/note/RecapNote.java) | — | — | — |
| [`RecapReader`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/note/RecapReader.java) | `NoteAccessFailure`, `NoteReference`, `RecapNote` | — | — |
| [`RevisionQuestion`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/note/RevisionQuestion.java) | `TextChecks` | — | — |
| [`StudyNote`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/note/StudyNote.java) | `RecapNote`, `RevisionQuestion` | — | — |
| [`StudyReader`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/note/StudyReader.java) | `NoteAccessFailure`, `NoteReference`, `RecapNote`, `RecapReader`, `StudyNote` | — | — |
| [`LineEndings`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/text/LineEndings.java) | — | — | — |
| [`TextChecks`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/text/TextChecks.java) | — | — | — |

### notes tests

| Source | Same group | Other groups and their types | External signature groups |
|---|---|---|---|
| [`NoteReferenceTest`](../../notes/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteReferenceTest.java) | `NoteReference` | — | — |
| [`LineEndingsTest`](../../notes/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/text/LineEndingsTest.java) | `LineEndings` | — | — |

## study


### study production

| Source | Same group | Other groups and their types | External signature groups |
|---|---|---|---|
| [`RecapWorkflow`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/RecapWorkflow.java) | `ExecutionMode`, `NoteFound`, `NoteNotFound`, `RecapRequest`, `RecapResult`, `SearchNotes`, `SearchResults`, `SelectNote`, `StudyResult`, `UnsupportedMode` | **notes** → `NoteAccessFailure`, `NoteReference`, `NoteSearch`, `RecapNote`, `RecapReader`, `StudyNote`, `StudyReader` | `notes` |
| [`RecapRecommendationProvider`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/recommendation/RecapRecommendationProvider.java) | `RecapSuggestion`, `RecommendationAction` | **notes** → `RecapNote` | `notes` |
| [`RecapSuggestion`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/recommendation/RecapSuggestion.java) | `RecommendationAction` | — | — |
| [`RecommendationAction`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/recommendation/RecommendationAction.java) | — | — | — |
| [`RecapRequest`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/request/RecapRequest.java) | `SearchNotes`, `SelectNote` | — | — |
| [`SearchNotes`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/request/SearchNotes.java) | `RecapRequest` | **notes** → `NoteSearch` | — |
| [`SelectNote`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/request/SelectNote.java) | `RecapRequest` | **notes** → `NoteReference` | `notes` |
| [`NoteFound`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/NoteFound.java) | `RecapResult` | **notes** → `RecapNote` | `notes` |
| [`NoteNotFound`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/NoteNotFound.java) | `RecapResult` | **notes** → `NoteReference` | `notes` |
| [`RecapResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/RecapResult.java) | `NoteFound`, `NoteNotFound`, `SearchResults`, `UnsupportedMode` | — | — |
| [`SearchResults`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/SearchResults.java) | `RecapResult` | **notes** → `NoteMatch` | `notes` |
| [`StudyResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/StudyResult.java) | `NoteFound`, `RecapResult` | **notes** → `RevisionQuestion` | `notes` |
| [`UnsupportedMode`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/UnsupportedMode.java) | `ExecutionMode`, `RecapResult` | — | — |
| [`GuidedRevision`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/revision/GuidedRevision.java) | `ExecutionMode`, `RevisionPosition`, `RevisionStep` | **notes** → `RevisionQuestion`, `TextChecks` | `notes` |
| [`RevisionPosition`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/revision/RevisionPosition.java) | `GuidedRevision` | — | — |
| [`RevisionStep`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/revision/RevisionStep.java) | — | — | — |
| [`StudyWorkflowEngine`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/StudyWorkflowEngine.java) | `AnswerQuestion`, `EditEnhancement`, `EnhancementFrame`, `EnhancementHandler`, `EnhancementWorkflow`, `ExecutionMode`, `ExplorationSession`, `ExplorationSessions`, `FocusTransition`, `LookupActivity`, `LookupTransition`, `NavigationActivity`, `NoteFound`, `NoteNotFound`, `NoteView`, `OpenEnhancement`, `RecapNavigation`, `RecapRequest`, `RecapResult`, `RecapView`, `RejectedActivity`, `ResumeRevision`, `ReviewEnhancement`, `RevisionActivity`, `RevisionResult`, `RevisionReturnResult`, `RevisionTransition`, `SearchResults`, `SessionRevision`, `StudyActivity`, `StudyResult`, `StudySource`, `StudyTransition`, `SwitchSession`, `UnavailableSession`, `UnsupportedMode`, `WorkflowEngine` | **notes** → `NoteAccessFailure` | `notes` |
| [`AnswerQuestion`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/AnswerQuestion.java) | `StudyActivity` | — | — |
| [`EditEnhancement`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/EditEnhancement.java) | `StudyActivity` | — | — |
| [`LookupActivity`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/LookupActivity.java) | `RecapRequest`, `StudyActivity` | — | — |
| [`NavigationActivity`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/NavigationActivity.java) | `StudyActivity` | — | — |
| [`OpenEnhancement`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/OpenEnhancement.java) | `StudyActivity` | — | — |
| [`ResumeRevision`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/ResumeRevision.java) | `StudyActivity` | — | — |
| [`ReviewDecision`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/ReviewDecision.java) | — | — | — |
| [`ReviewEnhancement`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/ReviewEnhancement.java) | `ReviewDecision`, `StudyActivity` | — | — |
| [`RevisionActivity`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/RevisionActivity.java) | `StudyActivity` | — | — |
| [`StudyActivity`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/StudyActivity.java) | `AnswerQuestion`, `EditEnhancement`, `LookupActivity`, `NavigationActivity`, `OpenEnhancement`, `ResumeRevision`, `ReviewEnhancement`, `RevisionActivity`, `SwitchSession` | — | — |
| [`SwitchSession`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/SwitchSession.java) | `StudyActivity` | — | — |
| [`EnhancementHandler`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/enhancement/EnhancementHandler.java) | `EnhancementFrame`, `EnhancementView`, `EnhancementWorkflow`, `ExplorationSession`, `ExplorationSessions`, `FocusTransition`, `NoteView`, `RecapNavigation`, `RejectedActivity`, `ReviewEnhancement`, `ReviewResult`, `ReviewTransition`, `RevisionFrame`, `SessionDraft`, `StudyFrame`, `StudyTransition` | **notes** → `NoteAccessFailure` | `notes` |
| [`EnhancementWorkflow`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/enhancement/EnhancementWorkflow.java) | `EnhancementPublicationResult`, `EnhancementReview`, `EnhancementTarget`, `ExecutionMode`, `ExplorationSession`, `NoteFound`, `NoteView`, `RecapRequest`, `RecapResult`, `RecapView`, `ReviewDecision`, `ReviewEnhancement`, `ReviewResult`, `ReviewStatus`, `SelectNote`, `SessionDraft`, `StudyResult`, `StudySource` | **notes** → `NoteAccessFailure` | `notes` |
| [`EnhancementFrame`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/EnhancementFrame.java) | `NoteView`, `StudyFrame` | — | — |
| [`EnhancementReview`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/EnhancementReview.java) | `ReviewStatus` | — | — |
| [`EnhancementView`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/EnhancementView.java) | `EnhancementReview`, `SelectNote`, `StudyView` | — | — |
| [`NoteView`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/NoteView.java) | `GuidedRevision`, `NoteFound`, `RecapRequest`, `RecapResult`, `RecapView`, `SelectNote` | **notes** → `RecapNote`, `RevisionQuestion` | `notes` |
| [`QuestionView`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/QuestionView.java) | `StudyView` | — | — |
| [`RecapView`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/RecapView.java) | `NoteFound`, `NoteView`, `RecapRequest`, `RecapResult`, `SearchNotes`, `SearchResults`, `SearchView`, `SelectNote`, `StudyFrame`, `StudyResult`, `StudyView` | — | — |
| [`ReviewStatus`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/ReviewStatus.java) | — | — | — |
| [`RevisionFrame`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/RevisionFrame.java) | `GuidedRevision`, `NoteView`, `StudyFrame` | — | — |
| [`SearchView`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/SearchView.java) | `RecapRequest`, `RecapResult`, `RecapView`, `SearchNotes`, `SearchResults` | — | — |
| [`SessionDraft`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/SessionDraft.java) | `EnhancementReview`, `NoteFound`, `NoteView`, `RecapView`, `SelectNote` | **notes** → `TextChecks` | — |
| [`SessionOutcome`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/SessionOutcome.java) | — | — | — |
| [`StudyFrame`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/StudyFrame.java) | `EnhancementFrame`, `EnhancementView`, `GuidedRevision`, `NoteFound`, `NoteView`, `QuestionView`, `RecapView`, `RevisionFrame`, `SelectNote`, `SessionDraft`, `StudyView` | **notes** → `RecapNote` | — |
| [`StudyView`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/StudyView.java) | `EnhancementView`, `QuestionView`, `RecapView` | — | — |
| [`Visit`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/Visit.java) | `EnhancementFrame`, `GuidedRevision`, `NoteView`, `RecapRequest`, `RevisionFrame`, `SearchNotes`, `SearchResults`, `SearchView`, `SelectNote`, `StudyFrame`, `VisitKind` | — | — |
| [`VisitKind`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/VisitKind.java) | — | — | — |
| [`DraftStartResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/DraftStartResult.java) | — | — | — |
| [`ExplorationSession`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/ExplorationSession.java) | `DraftStartResult`, `EnhancementFrame`, `ExecutionMode`, `NoteFound`, `NoteNotFound`, `NoteView`, `RecapNavigation`, `RecapRequest`, `RecapResult`, `RecapView`, `RefreshResult`, `SearchResults`, `SessionDraft`, `SessionRevision`, `StudyFrame`, `StudyResult`, `StudySource`, `StudyView`, `UnsupportedMode`, `Visit` | **notes** → `NoteAccessFailure`, `NoteMatch`, `TextChecks` | `notes` |
| [`ExplorationSessions`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/ExplorationSessions.java) | `ExplorationSession`, `FocusTransition`, `RecapNavigation`, `RevisionResult`, `RevisionReturnResult`, `SessionOutcome`, `SessionRevision`, `Visit` | — | — |
| [`RecapNavigation`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/RecapNavigation.java) | `EnhancementFrame`, `RevisionFrame`, `SearchResults`, `SearchView`, `StudyFrame`, `Visit` | **notes** → `NoteMatch` | `notes` |
| [`RefreshResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/RefreshResult.java) | — | — | — |
| [`RevisionReturnResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/RevisionReturnResult.java) | — | — | — |
| [`SessionRevision`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/SessionRevision.java) | `ExecutionMode`, `GuidedRevision`, `NoteView`, `RecapNavigation`, `RevisionFrame`, `RevisionResult`, `RevisionStep`, `StudyFrame` | — | — |
| [`EnhancementPublicationResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/source/EnhancementPublicationResult.java) | — | — | — |
| [`EnhancementTarget`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/source/EnhancementTarget.java) | `EnhancementPublicationResult`, `SessionDraft`, `StudySource` | **notes** → `NoteAccessFailure` | `notes` |
| [`StudySource`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/source/StudySource.java) | `EnhancementTarget`, `ExecutionMode`, `RecapRequest`, `RecapWorkflow`, `StudyResult` | **notes** → `NoteAccessFailure`, `NoteAccessOperation`, `NoteAccessReason` | `notes` |
| [`FocusTransition`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/FocusTransition.java) | `StudyTransition`, `StudyView` | — | — |
| [`LookupTransition`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/LookupTransition.java) | `RecapView`, `StudyTransition` | — | — |
| [`RejectedActivity`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/RejectedActivity.java) | `StudyTransition` | — | — |
| [`ReviewResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/ReviewResult.java) | — | — | — |
| [`ReviewTransition`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/ReviewTransition.java) | `EnhancementView`, `ReviewResult`, `StudyTransition` | — | — |
| [`RevisionResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/RevisionResult.java) | — | — | — |
| [`RevisionTransition`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/RevisionTransition.java) | `RevisionResult`, `StudyTransition`, `StudyView` | — | — |
| [`StudyTransition`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/StudyTransition.java) | `FocusTransition`, `LookupTransition`, `RejectedActivity`, `ReviewTransition`, `RevisionTransition`, `UnavailableSession` | — | — |
| [`UnavailableSession`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/UnavailableSession.java) | `StudyTransition` | — | — |
| [`ExecutionMode`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/workflow/ExecutionMode.java) | — | — | — |
| [`WorkflowEngine`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/workflow/WorkflowEngine.java) | — | **notes** → `NoteAccessFailure` | `notes` |

### study tests

| Source | Same group | Other groups and their types | External signature groups |
|---|---|---|---|
| [`RecapWorkflowTest`](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/RecapWorkflowTest.java) | `ExecutionMode`, `NoteFound`, `NoteNotFound`, `RecapRequest`, `RecapResult`, `RecapWorkflow`, `SearchNotes`, `SearchResults`, `SelectNote`, `StudyResult`, `UnsupportedMode` | **notes** → `NoteAccessFailure`, `NoteMatch`, `NoteReference`, `NoteSearch`, `RecapNote`, `RecapReader`, `RevisionQuestion`, `StudyNote`, `StudyReader` | — |
| [`GuidedRevisionTest`](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/revision/GuidedRevisionTest.java) | `ExecutionMode`, `GuidedRevision`, `RevisionPosition`, `RevisionStep` | **notes** → `RevisionQuestion` | — |
| [`EnhancementReviewTest`](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/EnhancementReviewTest.java) | `EnhancementReview`, `ReviewStatus` | — | — |
| [`ExplorationSessionsTest`](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/ExplorationSessionsTest.java) | `DraftStartResult`, `ExecutionMode`, `ExplorationSession`, `ExplorationSessions`, `NoteFound`, `NoteView`, `QuestionView`, `RecapNavigation`, `RecapView`, `RevisionResult`, `SearchNotes`, `SearchResults`, `SearchView`, `SelectNote`, `SessionDraft`, `SessionOutcome`, `SessionRevision`, `StudyFrame` | **notes** → `NoteReference`, `RecapNote`, `RevisionQuestion` | — |
| [`RecapNavigationTest`](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/RecapNavigationTest.java) | `NoteFound`, `NoteView`, `RecapNavigation`, `RecapRequest`, `RecapResult`, `RecapView`, `SearchNotes`, `SearchResults`, `SearchView`, `SelectNote`, `StudyFrame`, `StudyResult` | **notes** → `NoteMatch`, `NoteReference`, `RecapNote` | — |
| [`StudySourceTest`](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/source/StudySourceTest.java) | `ExecutionMode`, `RecapRequest`, `RecapWorkflow`, `SearchNotes`, `StudyResult`, `StudySource` | **notes** → `NoteAccessFailure`, `NoteReference`, `NoteSearch`, `RecapReader` | — |

## files


### files production

| Source | Same group | Other groups and their types | External signature groups |
|---|---|---|---|
| [`FileType`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/FileType.java) | — | — | — |
| [`PublicationCheck`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/PublicationCheck.java) | — | **notes** → `NoteAccessFailure` | `notes` |
| [`SaveResult`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/SaveResult.java) | — | — | — |
| [`StudyFileStore`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/StudyFileStore.java) | `FileType`, `PublicationCheck`, `SaveResult`, `TemporaryFileCleanup` | **notes** → `NoteAccessFailure` | `notes` |
| [`TemporaryFileCleanup`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/TemporaryFileCleanup.java) | — | — | — |

### files tests

| Source | Same group | Other groups and their types | External signature groups |
|---|---|---|---|
| [`StudyFileStoreTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/StudyFileStoreTest.java) | `PublicationCheck`, `SaveResult`, `StudyFileStore`, `TemporaryFileCleanup` | **notes** → `NoteAccessFailure`, `NoteAccessOperation`, `NoteAccessReason` | — |

## markdown


### markdown production

| Source | Same group | Other groups and their types | External signature groups |
|---|---|---|---|
| [`MarkdownCopy`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownCopy.java) | — | — | — |
| [`MarkdownEnhancements`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownEnhancements.java) | `MarkdownCopy`, `MarkdownNote`, `MarkdownNoteRepository`, `MarkdownSourceChangedException` | **notes** → `LineEndings`, `NoteAccessFailure`, `NoteReference`, `RecapNote`<br>**study** → `EnhancementPublicationResult`, `EnhancementReview`, `EnhancementTarget`, `NoteFound`, `NoteView`, `ReviewStatus`, `SelectNote`, `SessionDraft`, `StudySource`<br>**files** → `PublicationCheck`, `SaveResult`, `StudyFileStore` | `notes`, `study` |
| [`MarkdownNote`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownNote.java) | `MarkdownRecapInsertion` | **notes** → `LineEndings`, `RevisionQuestion` | `notes` |
| [`MarkdownNoteRepository`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownNoteRepository.java) | `MarkdownNote` | **notes** → `NoteAccessFailure`, `NoteAccessOperation`, `NoteAccessReason`, `NoteMatch`, `NoteReference`, `NoteSearch`, `RecapNote`, `StudyNote`, `StudyReader`<br>**files** → `FileType` | `notes` |
| [`MarkdownRecapInsertion`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownRecapInsertion.java) | `MarkdownNote` | **notes** → `LineEndings` | — |
| [`MarkdownSourceChangedException`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownSourceChangedException.java) | — | — | — |

### markdown tests

| Source | Same group | Other groups and their types | External signature groups |
|---|---|---|---|
| [`MarkdownNoteRepositoryTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownNoteRepositoryTest.java) | `MarkdownNoteRepository` | **notes** → `NoteAccessFailure`, `NoteAccessOperation`, `NoteMatch`, `NoteReference` | — |
| [`MarkdownNoteTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownNoteTest.java) | `MarkdownNote` | **notes** → `RevisionQuestion` | — |

## checkpoints


### checkpoints production

| Source | Same group | Other groups and their types | External signature groups |
|---|---|---|---|
| [`CheckpointEntry`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/CheckpointEntry.java) | — | — | — |
| [`CheckpointRestorer`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/CheckpointRestorer.java) | `CheckpointDigests`, `SavedDraft`, `SavedFrame`, `SavedSession`, `SavedStudy`, `SavedView` | **notes** → `NoteAccessFailure`<br>**study** → `EnhancementFrame`, `ExecutionMode`, `ExplorationSession`, `ExplorationSessions`, `GuidedRevision`, `NoteNotFound`, `NoteView`, `RecapNavigation`, `RecapRequest`, `RecapResult`, `RecapView`, `RevisionFrame`, `RevisionPosition`, `SessionDraft`, `StudyFrame`, `StudyResult`, `StudySource`, `Visit` | `notes`, `study` |
| [`CheckpointSessionStatus`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/CheckpointSessionStatus.java) | `CheckpointVerification` | — | — |
| [`CheckpointVerification`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/CheckpointVerification.java) | — | — | — |
| [`RecoveryMode`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/RecoveryMode.java) | — | — | — |
| [`StudyCheckpoints`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/StudyCheckpoints.java) | `CheckpointBuffer`, `CheckpointDigests`, `CheckpointEntry`, `CheckpointRestorer`, `CheckpointSessionStatus`, `CheckpointVerification`, `RecoveryMode`, `SavedSession`, `SavedStudy`, `StudyCheckpointSerializer` | **notes** → `NoteAccessFailure`<br>**study** → `ExplorationSessions`, `SessionOutcome`, `StudySource`<br>**files** → `PublicationCheck`, `SaveResult`, `StudyFileStore` | `files`, `notes`, `study` |
| [`CheckpointBuffer`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointBuffer.java) | — | — | — |
| [`CheckpointDigests`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointDigests.java) | — | **notes** → `NoteMatch`, `NoteReference`, `RecapNote`, `RevisionQuestion`<br>**study** → `NoteFound`, `NoteView`, `RecapView`, `SearchResults`, `SearchView` | `study` |
| [`CheckpointFormat`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointFormat.java) | — | — | — |
| [`CheckpointLayout`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointLayout.java) | — | — | — |
| [`CheckpointReader`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointReader.java) | `CheckpointBuffer`, `CheckpointDigests`, `CheckpointFormat`, `CheckpointLayout`, `SavedDraft`, `SavedFrame`, `SavedSession`, `SavedStudy`, `SavedView` | **notes** → `NoteReference`, `TextChecks`<br>**study** → `EnhancementReview`, `RecapRequest`, `ReviewStatus`, `RevisionPosition`, `SearchNotes`, `SelectNote`, `SessionOutcome`, `Visit`, `VisitKind` | — |
| [`CheckpointWriter`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointWriter.java) | `CheckpointBuffer`, `CheckpointDigests`, `CheckpointFormat`, `CheckpointLayout` | **notes** → `NoteReference`<br>**study** → `EnhancementFrame`, `EnhancementReview`, `ExplorationSession`, `ExplorationSessions`, `GuidedRevision`, `NoteView`, `RecapNavigation`, `RecapRequest`, `RecapView`, `ReviewStatus`, `RevisionFrame`, `RevisionPosition`, `SearchNotes`, `SelectNote`, `SessionDraft`, `SessionOutcome`, `StudyFrame`, `Visit`, `VisitKind` | `study` |
| [`SavedDraft`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/SavedDraft.java) | `SavedView` | **study** → `EnhancementReview` | `study` |
| [`SavedFrame`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/SavedFrame.java) | `SavedView` | **study** → `RevisionPosition` | `study` |
| [`SavedSession`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/SavedSession.java) | `SavedDraft`, `SavedFrame` | **study** → `Visit` | `study` |
| [`SavedStudy`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/SavedStudy.java) | `SavedSession` | **study** → `ExplorationSessions`, `SessionOutcome` | `study` |
| [`SavedView`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/SavedView.java) | — | **study** → `RecapRequest` | `study` |
| [`StudyCheckpointSerializer`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/StudyCheckpointSerializer.java) | `CheckpointReader`, `CheckpointWriter`, `SavedStudy` | **study** → `ExplorationSessions` | `study` |

### checkpoints tests

| Source | Same group | Other groups and their types | External signature groups |
|---|---|---|---|
| [`StudyCheckpointsTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/StudyCheckpointsTest.java) | `CheckpointEntry`, `RecoveryMode`, `StudyCheckpoints` | **notes** → `NoteAccessFailure`, `NoteReference`, `NoteSearch`, `RecapReader`<br>**study** → `ExplorationSession`, `ExplorationSessions`, `RecapWorkflow`, `StudySource`<br>**files** → `SaveResult` | — |
| [`StudyCheckpointSerializerTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/StudyCheckpointSerializerTest.java) | `CheckpointDigests`, `CheckpointWriter`, `SavedDraft`, `SavedFrame`, `SavedSession`, `SavedStudy`, `SavedView`, `StudyCheckpointSerializer` | **notes** → `NoteReference`, `RecapNote`<br>**study** → `EnhancementFrame`, `EnhancementReview`, `ExplorationSession`, `ExplorationSessions`, `NoteFound`, `NoteView`, `RecapNavigation`, `RecapRequest`, `ReviewStatus`, `SearchNotes`, `SearchResults`, `SearchView`, `SelectNote`, `SessionDraft`, `SessionOutcome`, `StudyFrame`, `Visit`, `VisitKind` | — |

## app


### app production

| Source | Same group | Other groups and their types | External signature groups |
|---|---|---|---|
| [`Application`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/Application.java) | `RecapCli`, `SampleStudy` | **study** → `RecapWorkflow` | `study` |
| [`CommandLoopOutcome`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/CommandLoopOutcome.java) | — | — | — |
| [`ExplorationCommands`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/ExplorationCommands.java) | `CheckpointManagementCommand`, `CheckpointNotice`, `CloseSessionCommand`, `DeleteSaveCommand`, `EditEnhancementCommand`, `EnhanceCommand`, `ExplorationAction`, `ExplorationCommand`, `InputProblem`, `InspectSaveCommand`, `ListSavesCommand`, `RecapOutput`, `RecoverSessionCommand`, `RecoveryCommand`, `RestoreStudyCommand`, `ResumeRevisionCommand`, `ReviewEnhancementCommand`, `RevisionCommand`, `RevisionCommands`, `RevisionNotice`, `SetObjectiveCommand`, `StartDraftCommand`, `SwitchSessionCommand` | **notes** → `NoteAccessFailure`, `NoteMatch`, `RecapNote`<br>**study** → `DraftStartResult`, `EditEnhancement`, `EnhancementView`, `ExecutionMode`, `ExplorationSession`, `ExplorationSessions`, `FocusTransition`, `LookupTransition`, `NavigationActivity`, `NoteFound`, `NoteView`, `OpenEnhancement`, `QuestionView`, `RecapRecommendationProvider`, `RecapSuggestion`, `RecapView`, `RefreshResult`, `RejectedActivity`, `ResumeRevision`, `ReviewEnhancement`, `ReviewResult`, `ReviewTransition`, `RevisionTransition`, `SessionDraft`, `SessionOutcome`, `StudyActivity`, `StudySource`, `StudyTransition`, `StudyView`, `StudyWorkflowEngine`, `SwitchSession`, `UnavailableSession`, `WorkflowEngine`<br>**files** → `SaveResult`<br>**checkpoints** → `RecoveryMode`, `StudyCheckpoints` | `checkpoints`, `notes`, `study` |
| [`RecapCli`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCli.java) | `CommandLoopOutcome`, `RecapCommandLoop`, `RecapInput`, `RecapOptions`, `RecapOutput`, `SampleStudy` | **notes** → `NoteAccessFailure`<br>**study** → `ExecutionMode`, `RecapWorkflow`, `StudySource`<br>**checkpoints** → `StudyCheckpoints` | `checkpoints`, `study` |
| [`RecapCommandLoop`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCommandLoop.java) | `CheckpointManagementCommand`, `CheckpointNotice`, `CommandLoopOutcome`, `DoneCommand`, `ExplorationCommand`, `ExplorationCommands`, `LookupCommand`, `PauseCommand`, `RecapCommand`, `RecapInput`, `RecapOptions`, `RecapOutput`, `RecoveryCommand` | **notes** → `NoteAccessFailure`, `NoteMatch`<br>**study** → `ExecutionMode`, `LookupActivity`, `NoteFound`, `NoteNotFound`, `RecapRequest`, `RecapResult`, `RecapView`, `SearchResults`, `StudyActivity`, `StudyResult`, `StudySource`, `UnsupportedMode`<br>**checkpoints** → `StudyCheckpoints` | `checkpoints`, `notes`, `study` |
| [`RecapInput`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapInput.java) | `InputProblem`, `InvalidInput`, `RecapCommand`, `RecapCommandParser`, `RecapCommandSyntax`, `RecapOutput` | **notes** → `NoteMatch` | `notes` |
| [`RevisionCommands`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RevisionCommands.java) | `AnswerCommand`, `RecapOutput`, `RevisionAction`, `RevisionCommand`, `RevisionNotice` | **study** → `AnswerQuestion`, `RevisionActivity`, `RevisionResult`, `RevisionTransition`, `StudyActivity`, `StudyView` | `study` |
| [`AnswerCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/AnswerCommand.java) | `RevisionCommand` | — | — |
| [`CheckpointManagementCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/CheckpointManagementCommand.java) | `DeleteSaveCommand`, `InspectSaveCommand`, `ListSavesCommand`, `RecapCommand` | — | — |
| [`CloseSessionCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/CloseSessionCommand.java) | `ExplorationCommand` | **study** → `SessionOutcome` | `study` |
| [`DeleteSaveCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/DeleteSaveCommand.java) | `CheckpointManagementCommand` | — | — |
| [`DoneCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/DoneCommand.java) | `RecapCommand` | — | — |
| [`EditEnhancementCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/EditEnhancementCommand.java) | `ExplorationCommand` | — | — |
| [`EnhanceCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/EnhanceCommand.java) | `ExplorationCommand` | — | — |
| [`ExplorationAction`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/ExplorationAction.java) | `ExplorationCommand`, `RecapCommandSyntax` | — | — |
| [`ExplorationCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/ExplorationCommand.java) | `CloseSessionCommand`, `EditEnhancementCommand`, `EnhanceCommand`, `ExplorationAction`, `RecapCommand`, `ResumeRevisionCommand`, `ReviewEnhancementCommand`, `RevisionCommand`, `SetObjectiveCommand`, `StartDraftCommand`, `SwitchSessionCommand` | — | — |
| [`InspectSaveCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/InspectSaveCommand.java) | `CheckpointManagementCommand` | — | — |
| [`ListSavesCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/ListSavesCommand.java) | `CheckpointManagementCommand` | — | — |
| [`LookupCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/LookupCommand.java) | `RecapCommand` | **study** → `RecapRequest` | `study` |
| [`NumberedChoices`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/NumberedChoices.java) | — | — | — |
| [`PauseCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/PauseCommand.java) | `RecapCommand` | — | — |
| [`RecapCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RecapCommand.java) | `CheckpointManagementCommand`, `DoneCommand`, `ExplorationCommand`, `LookupCommand`, `PauseCommand`, `RecoveryCommand` | — | — |
| [`RecapCommandSyntax`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RecapCommandSyntax.java) | — | **notes** → `NoteReference` | `notes` |
| [`RecoverSessionCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RecoverSessionCommand.java) | `RecoveryCommand` | **checkpoints** → `RecoveryMode` | `checkpoints` |
| [`RecoveryCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RecoveryCommand.java) | `RecapCommand`, `RecoverSessionCommand`, `RestoreStudyCommand` | — | — |
| [`RestoreStudyCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RestoreStudyCommand.java) | `RecoveryCommand` | — | — |
| [`ResumeRevisionCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/ResumeRevisionCommand.java) | `ExplorationCommand` | — | — |
| [`ReviewEnhancementCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/ReviewEnhancementCommand.java) | `ExplorationCommand` | **study** → `ReviewEnhancement` | `study` |
| [`RevisionAction`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RevisionAction.java) | `RecapCommandSyntax`, `RevisionCommand` | — | — |
| [`RevisionCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RevisionCommand.java) | `AnswerCommand`, `ExplorationCommand`, `RevisionAction` | — | — |
| [`SetObjectiveCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/SetObjectiveCommand.java) | `ExplorationCommand` | — | — |
| [`StartDraftCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/StartDraftCommand.java) | `ExplorationCommand` | — | — |
| [`SwitchSessionCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/SwitchSessionCommand.java) | `ExplorationCommand` | — | — |
| [`CheckpointCommandParser`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/CheckpointCommandParser.java) | `CommandNumber`, `DeleteSaveCommand`, `InputProblem`, `InspectSaveCommand`, `InvalidInput`, `ListSavesCommand`, `RecapCommand`, `RecapCommandSyntax`, `RecoverSessionCommand` | **checkpoints** → `RecoveryMode` | — |
| [`CommandNumber`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/CommandNumber.java) | `InputProblem`, `InvalidInput` | — | — |
| [`InputProblem`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/InputProblem.java) | — | — | — |
| [`InvalidInput`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/InvalidInput.java) | `InputProblem` | — | — |
| [`RecapCommandParser`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/RecapCommandParser.java) | `AnswerCommand`, `CheckpointCommandParser`, `CloseSessionCommand`, `CommandNumber`, `DoneCommand`, `EditEnhancementCommand`, `EnhanceCommand`, `ExplorationAction`, `ExplorationCommand`, `InputProblem`, `InvalidInput`, `LookupCommand`, `NumberedChoices`, `PauseCommand`, `RecapCommand`, `RecapCommandSyntax`, `RestoreStudyCommand`, `ResumeRevisionCommand`, `ReviewEnhancementCommand`, `RevisionAction`, `SetObjectiveCommand`, `StartDraftCommand`, `SwitchSessionCommand` | **notes** → `NoteMatch`, `NoteReference`<br>**study** → `RecapRequest`, `ReviewDecision`, `ReviewEnhancement`, `SearchNotes`, `SelectNote`, `SessionOutcome` | `notes` |
| [`RecapOptions`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/RecapOptions.java) | — | **study** → `ExecutionMode` | `study` |
| [`CheckpointNotice`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/CheckpointNotice.java) | — | — | — |
| [`RecapCliMessages`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RecapCliMessages.java) | `CheckpointNotice`, `InputProblem`, `RecapCommandSyntax`, `RecapOptions`, `SampleStudy` | **notes** → `LineEndings`, `NoteAccessFailure`, `NoteAccessOperation`<br>**study** → `DraftStartResult`, `ExecutionMode`, `RecapSuggestion`, `RecommendationAction`<br>**files** → `StudyFileStore` | `notes`, `study` |
| [`RecapOutput`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RecapOutput.java) | `CheckpointNotice`, `InputProblem`, `RecapCliMessages`, `RecapCommandSyntax`, `RecapResultFormatter`, `RecapSessionFormatter`, `RevisionFormatter`, `RevisionNotice` | **notes** → `NoteAccessFailure`<br>**study** → `DraftStartResult`, `EnhancementView`, `ExecutionMode`, `ExplorationSessions`, `QuestionView`, `RecapSuggestion`, `RecapView`, `ReviewResult`, `SessionDraft`, `SessionOutcome`, `Visit`<br>**checkpoints** → `CheckpointEntry`, `CheckpointSessionStatus` | `checkpoints`, `notes`, `study` |
| [`RecapResultFormatter`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RecapResultFormatter.java) | `NumberedChoices`, `RecapCommandSyntax` | **notes** → `LineEndings`, `NoteMatch`, `NoteReference`, `RecapNote`<br>**study** → `NoteFound`, `NoteView`, `RecapView`, `SearchResults`, `SearchView` | `study` |
| [`RecapSessionFormatter`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RecapSessionFormatter.java) | `NumberedChoices`, `RecapCliMessages`, `RecapCommandSyntax` | **notes** → `LineEndings`, `NoteReference`, `RecapNote`<br>**study** → `EnhancementReview`, `EnhancementView`, `ExplorationSessions`, `NoteFound`, `NoteView`, `ReviewResult`, `ReviewStatus`, `SelectNote`, `SessionDraft`, `SessionOutcome`, `Visit`, `VisitKind`<br>**files** → `FileType`<br>**checkpoints** → `CheckpointSessionStatus`, `CheckpointVerification` | `checkpoints`, `study` |
| [`RevisionFormatter`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RevisionFormatter.java) | `RecapCommandSyntax`, `RevisionNotice` | **notes** → `LineEndings`<br>**study** → `QuestionView` | `study` |
| [`RevisionNotice`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RevisionNotice.java) | — | — | — |
| [`SampleStudy`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/sample/SampleStudy.java) | — | **notes** → `NoteSearch`, `RecapReader`<br>**study** → `EnhancementTarget`, `RecapWorkflow`, `StudySource`<br>**markdown** → `MarkdownEnhancements`, `MarkdownNoteRepository`<br>**checkpoints** → `StudyCheckpoints` | `checkpoints`, `study` |

### app tests

| Source | Same group | Other groups and their types | External signature groups |
|---|---|---|---|
| [`InterruptedLine`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/InterruptedLine.java) | — | — | — |
| [`RecapCliHarness`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCliHarness.java) | `RecapCli`, `RecapOutput` | **study** → `RecapWorkflow`, `StudySource`<br>**checkpoints** → `StudyCheckpoints` | — |
| [`RecapCliTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCliTest.java) | `InterruptedLine`, `RecapCliHarness` | **notes** → `NoteAccessFailure`, `NoteAccessOperation`, `NoteAccessReason`, `NoteMatch`, `NoteReference`, `NoteSearch`, `RecapNote`, `RecapReader`<br>**study** → `RecapWorkflow` | — |
| [`RecapCommandLoopTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCommandLoopTest.java) | `RecapCliHarness` | **notes** → `NoteSearch`, `RecapReader`<br>**study** → `RecapWorkflow`<br>**markdown** → `MarkdownNoteRepository` | — |
| [`RecapSourceIsolationTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapSourceIsolationTest.java) | `RecapCliHarness` | **notes** → `NoteAccessFailure`, `NoteReference`, `NoteSearch`, `RecapNote`, `RecapReader`<br>**study** → `RecapWorkflow`, `StudySource` | — |
| [`RevisionCommandsTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RevisionCommandsTest.java) | `RecapCliHarness` | **notes** → `NoteSearch`, `RecapReader`<br>**study** → `RecapWorkflow`, `StudySource`<br>**markdown** → `MarkdownNoteRepository` | — |
| [`StudyCheckpointTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/StudyCheckpointTest.java) | `CheckpointNotice`, `RecapCliHarness`, `RecapCliMessages` | **notes** → `NoteAccessFailure`, `NoteReference`, `NoteSearch`, `RecapNote`, `RecapReader`, `RevisionQuestion`, `StudyNote`, `StudyReader`<br>**study** → `RecapWorkflow`, `StudySource`<br>**markdown** → `MarkdownEnhancements`, `MarkdownNoteRepository`<br>**checkpoints** → `CheckpointEntry`, `StudyCheckpoints` | — |
| [`RecapCommandParserTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/RecapCommandParserTest.java) | `EditEnhancementCommand`, `ExplorationCommand`, `InputProblem`, `InvalidInput`, `LookupCommand`, `PauseCommand`, `RecapCommand`, `RecapCommandParser`, `RecapResultFormatter`, `RecoverSessionCommand`, `RestoreStudyCommand`, `ResumeRevisionCommand`, `ReviewEnhancementCommand`, `RevisionAction`, `StartDraftCommand`, `SwitchSessionCommand` | **notes** → `NoteMatch`, `NoteReference`<br>**study** → `RecapRequest`, `RecapView`, `ReviewDecision`, `ReviewEnhancement`, `SearchNotes`, `SearchResults`, `SearchView`, `SelectNote`<br>**checkpoints** → `RecoveryMode` | — |
| [`RecapOptionsTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/RecapOptionsTest.java) | `RecapOptions` | **study** → `ExecutionMode` | — |
| [`SampleStudyTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/sample/SampleStudyTest.java) | `SampleStudy` | **notes** → `NoteAccessFailure`, `NoteReference`<br>**study** → `ExecutionMode`, `NoteFound`, `RecapRequest`, `RecapResult`, `SelectNote`, `StudyResult`, `StudySource` | — |
| [`StudyWorkflowEngineTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/StudyWorkflowEngineTest.java) | — | **notes** → `NoteAccessFailure`, `NoteReference`, `NoteSearch`, `RecapReader`<br>**study** → `AnswerQuestion`, `EditEnhancement`, `ExecutionMode`, `ExplorationSession`, `ExplorationSessions`, `FocusTransition`, `LookupActivity`, `NavigationActivity`, `NoteView`, `OpenEnhancement`, `QuestionView`, `RecapRequest`, `RecapWorkflow`, `RejectedActivity`, `ResumeRevision`, `ReviewDecision`, `ReviewEnhancement`, `RevisionActivity`, `RevisionResult`, `RevisionTransition`, `SelectNote`, `StudyActivity`, `StudySource`, `StudyTransition`, `StudyWorkflowEngine`, `WorkflowEngine`<br>**files** → `SaveResult`<br>**markdown** → `MarkdownNoteRepository`<br>**checkpoints** → `StudyCheckpoints` | — |
