# Class-by-class review

This review records the migration baseline. For the later session activities,
see the [engine contract](../../README.md#study-workflow-engine) and
[verification](../sessions/2026-12-20-study-activities.md).

[Design and migration](module-review.md) · [Exact references](class-dependencies.md)

The headings show the optional six-project breakdown. In the current
three-project build, app also owns files, markdown and checkpoints.
Source links point to the project that actually builds each file.

Snapshot of Java sources at `0e6dc70` on 2026-12-20.
Each linked name opens its current source. The package prefix is
`io.github.saharshpoddarorg.personaldigitalplatform`.

**How to read the numbers.** Out counts distinct project types referenced by this file.
In counts production files that refer to it. Tests counts test files that refer to it directly.
These are static references, including declared types and sealed alternatives, so they
do not measure runtime frequency or test coverage. A zero in Tests can still mean
extensive coverage through another class. See [measurement details](class-dependencies.md#method).
The test tables give executed cases, including parameterizations. They assign integration
tests where their dependencies are available.

**Roles.** Contract describes a collaboration or closed family. Value describes data or a fixed vocabulary.
State holds or retains live progress. Policy owns a rule. Service and coordinator own sequences of
operations. Adapter connects to a format, I/O or terminal. Presentation supplies displayed text.
Wiring assembles implementations. Support identifies local mechanisms. The role is a recommendation
about ownership, independent of Java visibility.

[notes](#notes) · [study](#study) · [files](#files) · [markdown](#markdown) · [checkpoints](#checkpoints) · [app](#app)

## notes

13 production files · 2 test files · 7 executed cases

### knowledge

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`NoteAccessFailure`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteAccessFailure.java) | class | Contract | 2 | 22 | 10 | Carry the failed operation, source and denial classification. Keep denial distinguishable through publication callbacks. |
| [`NoteAccessOperation`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteAccessOperation.java) | enum | Value | 0 | 4 | 3 | Identify check, list and read failures without importing the file adapter. |
| [`NoteAccessReason`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteAccessReason.java) | enum | Value | 0 | 3 | 2 | Distinguish an explicit denial from an unclassified failure. Consumers must preserve this distinction. |
| [`NoteReference`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteReference.java) | record | Value | 1 | 15 | 14 | Preserve opaque, nonblank identity. Parsing it as a path would couple callers to Markdown. |

### knowledge.search

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`NoteMatch`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/search/NoteMatch.java) | record | Value | 1 | 11 | 5 | Pair a reference with display text. Consumers should select by the retained reference. |
| [`NoteSearch`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/search/NoteSearch.java) | interface | Contract | 3 | 4 | 9 | Define ordered results and topic validation. Leave discovery and access checks with the provider. |

### recap.note

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`RecapNote`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/note/RecapNote.java) | record | Value | 0 | 14 | 7 | Represent the three fields a recap-only reader can supply. Keep authored text optional. |
| [`RecapReader`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/note/RecapReader.java) | interface | Contract | 3 | 3 | 9 | Read one reference with an explicit missing result. An access failure remains distinct. |
| [`RevisionQuestion`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/note/RevisionQuestion.java) | record | Value | 1 | 6 | 5 | Keep authored prompt and guidance together. The revision engine decides when guidance is visible. |
| [`StudyNote`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/note/StudyNote.java) | record | Value | 2 | 3 | 2 | Capture note and question list from a single read. Copy the list at this boundary. |
| [`StudyReader`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/note/StudyReader.java) | interface | Contract | 5 | 2 | 2 | Extend the basic read contract with questions while supplying the recap-only projection. |

### text

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`LineEndings`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/text/LineEndings.java) | record | Support | 0 | 7 | 1 | Share LF and host rendering conventions. Co-locate with TextChecks to keep text under one owner. Revisit if publishing notes alone. |
| [`TextChecks`](../../notes/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/text/TextChecks.java) | class | Support | 0 | 7 | 0 | Centralize required text semantics while preserving whitespace. Foundational for references and questions. |

### notes tests

| Test file | Role | Cases | Required production groups | Decision |
|---|---|---:|---|---|
| [`NoteReferenceTest`](../../notes/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/knowledge/NoteReferenceTest.java) | Test | 5 | `notes` | Check source identity preservation and rejection of blank references. |
| [`LineEndingsTest`](../../notes/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/text/LineEndingsTest.java) | Test | 2 | `notes` | Check normalization of mixed breaks, preservation of empty lines and invalid separators. |

## study

66 production files · 6 test files · 28 executed cases

### recap

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`RecapWorkflow`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/RecapWorkflow.java) | class | Service | 17 | 4 | 10 | Dispatch search and selection after mode checks. Its constructor accepts readers, so no storage dependency is needed. |

### recap.recommendation

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`RecapRecommendationProvider`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/recommendation/RecapRecommendationProvider.java) | class | Policy | 3 | 1 | 0 | Offer a deterministic suggestion only when recap and draft conditions allow it. Display timing belongs to the client. |
| [`RecapSuggestion`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/recommendation/RecapSuggestion.java) | record | Value | 1 | 4 | 0 | Pair the suggested action with its reason without executing anything. |
| [`RecommendationAction`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/recommendation/RecommendationAction.java) | enum | Value | 0 | 3 | 0 | Name the supported suggestion independently of terminal wording. |

### recap.request

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`RecapRequest`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/request/RecapRequest.java) | interface | Contract | 2 | 19 | 7 | Close the request family over search and selection. Keep the permits list and variants together. |
| [`SearchNotes`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/request/SearchNotes.java) | record | Value | 2 | 8 | 6 | Validate the query using the same topic rule as direct search. |
| [`SelectNote`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/request/SelectNote.java) | record | Value | 2 | 14 | 7 | Carry an opaque reference. Keep terminal prefix recognition in the parser. |

### recap.result

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`NoteFound`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/NoteFound.java) | record | Value | 2 | 16 | 5 | Wrap a recap without introducing exercise state into the basic lookup. |
| [`NoteNotFound`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/NoteNotFound.java) | record | Value | 2 | 6 | 1 | Preserve the missing reference so clients can distinguish it from source failure. |
| [`RecapResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/RecapResult.java) | interface | Contract | 4 | 14 | 3 | Model the complete lookup outcome set, including unsupported mode, for exhaustive consumers. |
| [`SearchResults`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/SearchResults.java) | record | Value | 2 | 11 | 5 | Freeze the displayed match order so a subsequent number still selects the same note. |
| [`StudyResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/StudyResult.java) | record | Value | 3 | 8 | 4 | Attach authored questions only to a found note and preserve recap-only construction. |
| [`UnsupportedMode`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/result/UnsupportedMode.java) | record | Value | 2 | 5 | 1 | Return the unavailable mode explicitly. The CLI owns its exit code. |

### revision

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`GuidedRevision`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/revision/GuidedRevision.java) | class | State | 5 | 8 | 1 | Own one exercise, its question limit, response and progression. Session navigation remains separate. |
| [`RevisionPosition`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/revision/RevisionPosition.java) | record | Value | 1 | 5 | 1 | Validate resumable progress including response visibility. Share the invariant with live revision and saved data. |
| [`RevisionStep`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/revision/RevisionStep.java) | enum | Value | 0 | 2 | 1 | Communicate exercise-level progress before mapping it to a session outcome. |

### study

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`StudyWorkflowEngine`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/StudyWorkflowEngine.java) | class | Service | 38 | 1 | 1 | Check mode and live access, dispatch the activity, and return a typed transition. Keep file and CLI concerns out. |

### study.activity

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`AnswerQuestion`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/AnswerQuestion.java) | record | Value | 1 | 3 | 1 | Carry response text into an active exercise. Validation belongs to the exercise. |
| [`EditEnhancement`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/EditEnhancement.java) | record | Value | 1 | 3 | 1 | Request replacement of the preview text, distinct from creating a new draft. |
| [`LookupActivity`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/LookupActivity.java) | record | Value | 2 | 3 | 1 | Wrap a recap request for a session visit. A plain recap lookup need not create a visit. |
| [`NavigationActivity`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/NavigationActivity.java) | enum | Value | 1 | 3 | 1 | Represent back and new-session operations without command tokens. |
| [`OpenEnhancement`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/OpenEnhancement.java) | record | Value | 1 | 3 | 1 | Distinguish a supplied addition from reopening the current draft. |
| [`ResumeRevision`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/ResumeRevision.java) | record | Value | 1 | 3 | 1 | Select the session whose nearest suspended exercise should resume. |
| [`ReviewDecision`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/ReviewDecision.java) | enum | Value | 0 | 3 | 2 | Represent review, approval, rejection and application independently of CLI spelling. |
| [`ReviewEnhancement`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/ReviewEnhancement.java) | record | Value | 2 | 7 | 2 | Carry the decision and displayed identifier. The workflow validates stage and version. |
| [`RevisionActivity`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/RevisionActivity.java) | enum | Value | 1 | 3 | 1 | Represent fixed exercise operations including returning to the pinned note. |
| [`StudyActivity`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/StudyActivity.java) | interface | Contract | 9 | 13 | 1 | Close the set of supported engine requests. CLI-only help, confirmations and persistence stay outside it. |
| [`SwitchSession`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/activity/SwitchSession.java) | record | Value | 1 | 3 | 0 | Ask to change focus by number without implicitly resuming an exercise. |

### study.enhancement

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`EnhancementHandler`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/enhancement/EnhancementHandler.java) | class | Service | 17 | 1 | 0 | Coordinate opening, editing and reviewing against the active frame. Delegate approval rules to the workflow. |
| [`EnhancementWorkflow`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/enhancement/EnhancementWorkflow.java) | record | Policy | 19 | 2 | 0 | Check identity, live content, version and review stage before calling the publication contract. Preserve cleanup warnings. |

### study.model

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`EnhancementFrame`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/EnhancementFrame.java) | record | State | 2 | 8 | 1 | Pin the note behind a preview while draft text remains session-owned. |
| [`EnhancementReview`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/EnhancementReview.java) | record | Value | 1 | 8 | 2 | Bind a review ID and version to a status. Keep identity validation independent of Markdown file naming. |
| [`EnhancementView`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/EnhancementView.java) | record | Value | 3 | 7 | 0 | Expose original text, proposed addition and current decision without a writable target. |
| [`NoteView`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/NoteView.java) | record | Value | 8 | 18 | 4 | Bind a selected reference, found note and authored questions. Provide the exercise subset without losing the full list. |
| [`QuestionView`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/QuestionView.java) | record | Value | 1 | 5 | 2 | Expose only the guidance already revealed. Keep the mutable exercise behind the frame. |
| [`RecapView`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/RecapView.java) | interface | Contract | 11 | 16 | 3 | Shared subtype of frame and visible view. Pair matching requests and results in its factory. |
| [`ReviewStatus`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/ReviewStatus.java) | enum | Value | 0 | 6 | 2 | Represent the recorded decision stage. Persist explicit tags rather than Java ordinals. |
| [`RevisionFrame`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/RevisionFrame.java) | record | State | 3 | 7 | 0 | Retain the live exercise and origin together. A record holding a mutable exercise is not a frozen checkpoint. |
| [`SearchView`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/SearchView.java) | record | Value | 5 | 5 | 4 | Bind the originating query to its ordered matches for back and refresh. |
| [`SessionDraft`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/SessionDraft.java) | record | Value | 6 | 11 | 2 | Keep the original note, text and optional review together even after leaving the note. |
| [`SessionOutcome`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/SessionOutcome.java) | enum | Value | 0 | 10 | 2 | Retain completed or abandoned status under a stable session number. |
| [`StudyFrame`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/StudyFrame.java) | interface | Contract | 12 | 10 | 3 | Project the return path into a view using the current draft. Keep both sealed families together. |
| [`StudyView`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/StudyView.java) | interface | Contract | 3 | 9 | 0 | Describe what a client can display without exposing the navigation stack. |
| [`Visit`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/Visit.java) | record | Value | 11 | 9 | 1 | Validate the history subject against its request and retain a compact history entry after Back. |
| [`VisitKind`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/VisitKind.java) | enum | Value | 0 | 4 | 1 | Discriminate search, note, revision and enhancement visits independently of wire tags. |

### study.session

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`DraftStartResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/DraftStartResult.java) | enum | Value | 0 | 4 | 1 | Explain whether a draft started or requires a note or prior discard. |
| [`ExplorationSession`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/ExplorationSession.java) | class | State | 23 | 7 | 4 | Own objective, navigation, exercise, refresh and draft lifetime. Treat setDraft as a trusted installation operation. |
| [`ExplorationSessions`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/ExplorationSessions.java) | class | State | 8 | 10 | 4 | Own numbering, switching, closure and outcomes. Use verified recovery before calling restoreOutcomes. |
| [`RecapNavigation`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/RecapNavigation.java) | class | State | 7 | 7 | 3 | Separate the return stack from chronological history. Derive choices from the focused frame. |
| [`RefreshResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/RefreshResult.java) | enum | Value | 0 | 2 | 0 | Report missing, unchanged, unavailable or pinned content separately from a successful refresh. |
| [`RevisionReturnResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/RevisionReturnResult.java) | enum | Value | 0 | 2 | 0 | Distinguish a missing session from a session with no resumable exercise. |
| [`SessionRevision`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/SessionRevision.java) | class | Service | 8 | 3 | 1 | Adapt one exercise to the return stack and translate exercise steps into revision results. |

### study.source

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`EnhancementPublicationResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/source/EnhancementPublicationResult.java) | enum | Value | 0 | 3 | 0 | Distinguish conflict, publication and cleanup warning. A warning can follow successful publication. |
| [`EnhancementTarget`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/source/EnhancementTarget.java) | interface | Contract | 4 | 4 | 0 | Define copy versioning and publication. The StudySource argument gives broad access. Consider a smaller permission check only with another writer. |
| [`StudySource`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/source/StudySource.java) | class | Service | 8 | 11 | 8 | Bind the workflow, live permission supplier and optional enhancement target. Recheck after blocking reads. |

### study.transition

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`FocusTransition`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/FocusTransition.java) | record | Value | 2 | 5 | 1 | Return the active session number and optional visible view after navigation. |
| [`LookupTransition`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/LookupTransition.java) | record | Value | 2 | 3 | 0 | Return a matched recap view after recording the visit. |
| [`RejectedActivity`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/RejectedActivity.java) | enum | Value | 1 | 4 | 1 | Explain why a request could not run without exposing terminal text. |
| [`ReviewResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/ReviewResult.java) | enum | Value | 0 | 6 | 0 | Report wrong stage, wrong version, source change or copy outcome separately from durable status. |
| [`ReviewTransition`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/ReviewTransition.java) | record | Value | 3 | 3 | 0 | Return both the decision result and current preview for redisplay. |
| [`RevisionResult`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/RevisionResult.java) | enum | Value | 0 | 5 | 2 | Describe the session-level revision outcome, including missing context and invalid progression. |
| [`RevisionTransition`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/RevisionTransition.java) | record | Value | 3 | 4 | 1 | Attach a visible snapshot only where a revision outcome calls for it. |
| [`StudyTransition`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/StudyTransition.java) | interface | Contract | 6 | 9 | 1 | Close the result family over lookup, revision, focus, review and failure variants. |
| [`UnavailableSession`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/transition/UnavailableSession.java) | record | Value | 1 | 3 | 0 | Return the invalid number so the caller can present a useful error. |

### workflow

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`ExecutionMode`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/workflow/ExecutionMode.java) | enum | Value | 0 | 15 | 7 | Name supported vocabulary across requests and revision. Availability belongs to each workflow. |
| [`WorkflowEngine`](../../study/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/workflow/WorkflowEngine.java) | interface | Contract | 1 | 2 | 1 | Keep the typed single-step execution interface beside its only engine. Its checked exception is note-specific. |

### study tests

| Test file | Role | Cases | Required production groups | Decision |
|---|---|---:|---|---|
| [`RecapWorkflowTest`](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/recap/RecapWorkflowTest.java) | Test | 7 | `notes`, `study` | Verify dispatch and result invariants through mocked contracts without a filesystem. Keep Mockito test-scoped. |
| [`GuidedRevisionTest`](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/revision/GuidedRevisionTest.java) | Test | 6 | `notes`, `study` | Verify exercise progression, mode rejection, response validity and restoration. |
| [`EnhancementReviewTest`](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/model/EnhancementReviewTest.java) | Test | 2 | `study` | Check review identity validation and status transitions without writing a copy. |
| [`ExplorationSessionsTest`](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/ExplorationSessionsTest.java) | Test | 10 | `notes`, `study` | Check stable numbering, switching, closure and the preservation of live work. |
| [`RecapNavigationTest`](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/session/RecapNavigationTest.java) | Test | 2 | `notes`, `study` | Verify request and view pairing and the restoration of earlier choices on Back. |
| [`StudySourceTest`](../../study/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/source/StudySourceTest.java) | Test | 1 | `notes`, `study` | Ensure source-wide denial stops lookup before touching the reader. |

## files

5 production files · 1 test files · 8 executed cases

### storage

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`FileType`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/FileType.java) | enum | Policy | 0 | 3 | 0 | Own exact suffixes and filename construction shared by the file store, Markdown and displayed copy paths. |

### storage.study

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`PublicationCheck`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/PublicationCheck.java) | interface | Contract | 1 | 3 | 1 | Let callers recheck permission or current content immediately before a file change. Its declared NoteAccessFailure explains the notes dependency. |
| [`SaveResult`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/SaveResult.java) | enum | Value | 0 | 4 | 3 | Report whether a completed publication also left cleanup work. It is exposed by StudyCheckpoints.pause. |
| [`StudyFileStore`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/StudyFileStore.java) | class | Adapter | 5 | 3 | 1 | Bound reads, check private file conditions, publish without overwrite and recheck deletion. Keep content interpretation outside this class. |
| [`TemporaryFileCleanup`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/TemporaryFileCleanup.java) | interface | Support | 0 | 1 | 1 | Inject deletion of temporary files to exercise cleanup failures. Keep this test seam local to files. |

### files tests

| Test file | Role | Cases | Required production groups | Decision |
|---|---|---:|---|---|
| [`StudyFileStoreTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/study/StudyFileStoreTest.java) | Integration | 8 | `files`, `notes` | Verify private save operations, last-moment denial, changed contents and cleanup failures using temporary files. |

## markdown

6 production files · 2 test files · 17 executed cases

### storage.markdown

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`MarkdownCopy`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownCopy.java) | record | Value | 0 | 1 | 0 | Bundle prepared bytes and version within the adapter. Its array is mutable, so keep it out of consumer contracts. |
| [`MarkdownEnhancements`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownEnhancements.java) | class | Adapter | 20 | 1 | 1 | Verify the pinned note and approved version and publish a separate copy. This class accounts for the dependency on study. |
| [`MarkdownNote`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownNote.java) | record | Policy | 3 | 3 | 1 | Interpret titles, recap sections and question pairs. Keep insertion coordinated with the same heading rules. |
| [`MarkdownNoteRepository`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownNoteRepository.java) | class | Adapter | 11 | 2 | 5 | Implement both search and study reads. Resolve a specific reference before inspecting unrelated entries. |
| [`MarkdownRecapInsertion`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownRecapInsertion.java) | class | Policy | 2 | 1 | 0 | Validate one addition, locate its offset and preserve source line separators. Keep it with MarkdownNote. |
| [`MarkdownSourceChangedException`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownSourceChangedException.java) | class | Support | 0 | 1 | 0 | Signal a last-moment source change so publication can report conflict distinctly from a generic I/O failure. |

### markdown tests

| Test file | Role | Cases | Required production groups | Decision |
|---|---|---:|---|---|
| [`MarkdownNoteRepositoryTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownNoteRepositoryTest.java) | Integration | 4 | `markdown`, `notes` | Check discovery order, reference resolution, suffix policy and validation before disk access. |
| [`MarkdownNoteTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/storage/markdown/MarkdownNoteTest.java) | Test | 13 | `markdown`, `notes` | Exercise authored sections, question pairing and insertion while preserving line endings. |

## checkpoints

18 production files · 2 test files · 23 executed cases

### study.checkpoint

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`CheckpointEntry`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/CheckpointEntry.java) | record | Value | 0 | 2 | 2 | Expose save name and age with the 30-day review reminder. This is a retention prompt, not automatic deletion. |
| [`CheckpointRestorer`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/CheckpointRestorer.java) | class | Service | 25 | 1 | 0 | Verify retained content, histories and return paths before exposing reconstructed sessions. Keep live checks out of decoding. |
| [`CheckpointSessionStatus`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/CheckpointSessionStatus.java) | record | Value | 1 | 3 | 0 | Combine session number, active marker and verification for inspection. |
| [`CheckpointVerification`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/CheckpointVerification.java) | enum | Value | 0 | 3 | 0 | Distinguish content verification from closed outcomes and changed or missing material. |
| [`RecoveryMode`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/RecoveryMode.java) | enum | Value | 0 | 4 | 2 | Select exact, fresh or enclosing recovery, including explicit draft omission. |
| [`StudyCheckpoints`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/StudyCheckpoints.java) | class | Service | 17 | 4 | 4 | Coordinate bounded file access, checksum, decoding, inspection, recovery and delete. Concrete file construction belongs to this local adapter boundary. |

### study.checkpoint.codec

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`CheckpointBuffer`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointBuffer.java) | class | Support | 0 | 3 | 0 | Bound payload writes before a large buffer can be returned. Share the payload ceiling with reading. |
| [`CheckpointDigests`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointDigests.java) | class | Policy | 9 | 4 | 1 | Compute payload integrity and view identity using stable encodings. Coordinate any field changes with compatibility fixtures. |
| [`CheckpointFormat`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointFormat.java) | class | Policy | 0 | 2 | 0 | Own on-disk tags and collection limits independently of Java enum names. |
| [`CheckpointLayout`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointLayout.java) | enum | Policy | 0 | 2 | 0 | Resolve versioned headers and capabilities. Keep layout choice and decoding in agreement. |
| [`CheckpointReader`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointReader.java) | class | Adapter | 20 | 1 | 0 | Decode a bounded payload and reject invalid structure or trailing content. Live source checks happen later. |
| [`CheckpointWriter`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/CheckpointWriter.java) | class | Adapter | 24 | 1 | 1 | Select a compatible layout and encode one payload. Keep source stable from construction to write and prefer the serializer entry point. |
| [`SavedDraft`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/SavedDraft.java) | record | Value | 2 | 3 | 1 | Pair the serialized origin and text with an optional retained review. |
| [`SavedFrame`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/SavedFrame.java) | record | Value | 2 | 3 | 1 | Represent saved focus, optional revision position and enhancement marker without a live exercise. |
| [`SavedSession`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/SavedSession.java) | record | Value | 3 | 4 | 1 | Group objective, draft, frames and history. Omit drafts only for the explicit recovery mode. |
| [`SavedStudy`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/SavedStudy.java) | record | Value | 3 | 4 | 1 | Represent decoded sessions and outcomes. Validate the requested open session before partial recovery. |
| [`SavedView`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/SavedView.java) | record | Value | 1 | 4 | 1 | Store the request and version digest for later comparison with live content. |
| [`StudyCheckpointSerializer`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/StudyCheckpointSerializer.java) | class | Service | 4 | 1 | 1 | Bind the sample root and create a fresh reader or writer per call. Keep checksum and file lifecycle outside it. |

### checkpoints tests

| Test file | Role | Cases | Required production groups | Decision |
|---|---|---:|---|---|
| [`StudyCheckpointsTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/StudyCheckpointsTest.java) | Integration | 2 | `checkpoints`, `files`, `notes`, `study` | Verify direct Java recovery and the retention threshold without the terminal. |
| [`StudyCheckpointSerializerTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/checkpoint/codec/StudyCheckpointSerializerTest.java) | Test | 21 | `checkpoints`, `notes`, `study` | Guard fixed layouts, malformed input and bounds independently of file management. Keep byte fixtures independent of production constants. |

## app

47 production files · 11 test files · 185 executed cases

### (application root)

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`Application`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/Application.java) | class | Wiring | 3 | 0 | 0 | Own the sample root and process exit. Keep the read-only workflow factory usable independently of terminal input. |

### cli

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`CommandLoopOutcome`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/CommandLoopOutcome.java) | enum | Value | 0 | 2 | 0 | Report successful completion or unsupported execution to the exit-code mapper. |
| [`ExplorationCommands`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/ExplorationCommands.java) | class | Coordinator | 62 | 1 | 0 | Translate terminal actions, manage confirmations, bind recovered sessions and render results. Separate checkpoint dialogue here first if it expands. |
| [`RecapCli`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCli.java) | class | Wiring | 11 | 1 | 1 | Launch a supplied workflow or sample, check options and assign process outcomes. Its sample shortcut keeps CLI and assembly in one project. |
| [`RecapCommandLoop`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCommandLoop.java) | class | Coordinator | 28 | 1 | 0 | Own quick choices, the restore window, permission checks for cached commands and end-of-input handling. |
| [`RecapInput`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapInput.java) | class | Adapter | 7 | 2 | 0 | Coordinate prompts, retries, Other and partial input failures. Keep stream handling out of the parser. |
| [`RevisionCommands`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RevisionCommands.java) | class | Coordinator | 11 | 1 | 0 | Translate terminal exercise actions to activities and revision outcomes to notices. Keep prompts out of the engine. |

### cli.command

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`AnswerCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/AnswerCommand.java) | record | Value | 1 | 3 | 0 | Carry terminal answer text until it becomes an AnswerQuestion activity. |
| [`CheckpointManagementCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/CheckpointManagementCommand.java) | interface | Contract | 4 | 6 | 0 | Group listing, inspection and deletion separately from changing the active session. |
| [`CloseSessionCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/CloseSessionCommand.java) | record | Value | 2 | 3 | 0 | Carry both closure outcome and explicit confirmation. The session model records the completed operation. |
| [`DeleteSaveCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/DeleteSaveCommand.java) | record | Value | 1 | 3 | 0 | Keep preview and confirmed deletion distinct in the terminal protocol. |
| [`DoneCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/DoneCommand.java) | record | Value | 1 | 3 | 0 | Represent explicit exit and the command loop's end-of-input fallback. |
| [`EditEnhancementCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/EditEnhancementCommand.java) | record | Value | 1 | 3 | 1 | Capture replacement text for the focused preview without performing the edit. |
| [`EnhanceCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/EnhanceCommand.java) | record | Value | 1 | 3 | 0 | Capture an optional addition so a bare command can reopen a draft. |
| [`ExplorationAction`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/ExplorationAction.java) | enum | Policy | 2 | 3 | 0 | Map fixed exploration tokens to actions. Derived confirmation and setting states belong to argument parsing. |
| [`ExplorationCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/ExplorationCommand.java) | interface | Contract | 11 | 14 | 1 | Define the exploration-only command family including its nested level of revision commands. |
| [`InspectSaveCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/InspectSaveCommand.java) | record | Value | 1 | 3 | 0 | Carry the name to inspect. The checkpoint service decides which sessions verify. |
| [`ListSavesCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/ListSavesCommand.java) | record | Value | 1 | 3 | 0 | Request a filtered listing without handing file paths to the prompt. |
| [`LookupCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/LookupCommand.java) | record | Value | 2 | 3 | 1 | Wrap a typed recap request for quick lookup or exploration dispatch. |
| [`NumberedChoices`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/NumberedChoices.java) | class | Policy | 0 | 3 | 0 | Pair one-based range checks with ASCII display labels so displayed choices parse consistently. |
| [`PauseCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/PauseCommand.java) | record | Value | 1 | 3 | 1 | Name a whole-session save. Successful publication ends the current loop. |
| [`RecapCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RecapCommand.java) | interface | Contract | 6 | 10 | 1 | Keep all terminal routing alternatives in the same sealed family. The study engine accepts activities instead. |
| [`RecapCommandSyntax`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RecapCommandSyntax.java) | class | Policy | 1 | 10 | 0 | Share flags, reference prefix and command spelling between terminal parsing and display. Keep startup options separate. |
| [`RecoverSessionCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RecoverSessionCommand.java) | record | Value | 2 | 3 | 1 | Carry a save, session number and recovery mode. The restorer owns the consequences of that choice. |
| [`RecoveryCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RecoveryCommand.java) | interface | Contract | 3 | 5 | 0 | Group whole-save restore and single-session recovery under the same prompt timing rule. |
| [`RestoreStudyCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RestoreStudyCommand.java) | record | Value | 1 | 3 | 1 | Request full restore by name without a session selector. |
| [`ResumeRevisionCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/ResumeRevisionCommand.java) | record | Value | 1 | 3 | 1 | Represent a numbered return to a suspended exercise as distinct from a bare resume. |
| [`ReviewEnhancementCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/ReviewEnhancementCommand.java) | record | Value | 2 | 3 | 1 | Wrap an already interpreted review request so CLI spelling stays out of approval policy. |
| [`RevisionAction`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RevisionAction.java) | enum | Policy | 2 | 3 | 1 | Map fixed slash tokens to exercise actions. Parameterized answers have a separate record. |
| [`RevisionCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/RevisionCommand.java) | interface | Contract | 3 | 5 | 0 | Restrict the revision translator to answer text or a fixed revision action. |
| [`SetObjectiveCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/SetObjectiveCommand.java) | record | Value | 1 | 3 | 0 | Pass a label to the active exploration without interpreting its meaning. |
| [`StartDraftCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/StartDraftCommand.java) | record | Value | 1 | 3 | 1 | Capture draft content separately from previewing or applying a copy. |
| [`SwitchSessionCommand`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/command/SwitchSessionCommand.java) | record | Value | 1 | 3 | 1 | Pass the parsed number to session navigation. Existence is a runtime decision. |

### cli.input

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`CheckpointCommandParser`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/CheckpointCommandParser.java) | class | Policy | 10 | 1 | 0 | Parse recovery and management arguments. Its direct entry assumes a nonempty token array from the outer parser. |
| [`CommandNumber`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/CommandNumber.java) | enum | Policy | 2 | 2 | 0 | Keep session and displayed-selection grammars distinct. Current callers match before parsing. Do not reuse parse alone as validation. |
| [`InputProblem`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/InputProblem.java) | enum | Value | 0 | 8 | 1 | Name input failures independently of their human-readable messages. |
| [`InvalidInput`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/InvalidInput.java) | class | Support | 1 | 4 | 1 | Carry an input problem to the retry loop without converting source errors into syntax failures. |
| [`RecapCommandParser`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/RecapCommandParser.java) | class | Policy | 31 | 1 | 1 | Resolve one line against displayed choices and mode. Delegate save syntax and preserve raw references. |
| [`RecapOptions`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/RecapOptions.java) | record | Policy | 1 | 3 | 1 | Interpret startup flags, defaults and duplicates. The workflow decides mode availability. |

### cli.output

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`CheckpointNotice`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/CheckpointNotice.java) | enum | Value | 0 | 4 | 1 | Name help, recovery, cleanup and failure feedback for terminal presentation. |
| [`RecapCliMessages`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RecapCliMessages.java) | class | Presentation | 13 | 2 | 1 | Render prompts, diagnostics and usage. It reads the sample directory label and save-name limit, which constrain a future standalone CLI. |
| [`RecapOutput`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RecapOutput.java) | class | Adapter | 22 | 5 | 1 | Route notices and views to terminal streams and flush prompts. Leave formatting in presenters. |
| [`RecapResultFormatter`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RecapResultFormatter.java) | class | Presentation | 11 | 1 | 1 | Render ordered matches with references and note content with source and host line separators. |
| [`RecapSessionFormatter`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RecapSessionFormatter.java) | class | Presentation | 21 | 1 | 0 | Render history, focus, save inspection and copy destinations. Filename and sample label dependencies belong at this outer boundary. |
| [`RevisionFormatter`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RevisionFormatter.java) | class | Presentation | 4 | 1 | 0 | Show only the guidance exposed by the question view. Translate revision notices into text. |
| [`RevisionNotice`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/output/RevisionNotice.java) | enum | Value | 0 | 4 | 0 | Describe terminal feedback independently of exercise state changes. |

### sample

| Type | Java form | Role | Out | In | Tests | Responsibility and decision |
|---|---|---|---:|---:|---:|---|
| [`SampleStudy`](../../app/src/main/java/io/github/saharshpoddarorg/personaldigitalplatform/sample/SampleStudy.java) | class | Wiring | 8 | 3 | 1 | Construct a single repository for both reader roles. Resolve the optional destination once for saves and reviewed copies. |

### app tests

| Test file | Role | Cases | Required production groups | Decision |
|---|---|---:|---|---|
| [`InterruptedLine`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/InterruptedLine.java) | Fixture | 0 | — | Simulate a partial line followed by an I/O failure. Keep beside the terminal tests. |
| [`RecapCliHarness`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCliHarness.java) | Fixture | 0 | `app`, `checkpoints`, `study` | Supply controlled streams, capture diagnostics and interleave actions with reads. Keep out of the application artifact. |
| [`RecapCliTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCliTest.java) | Test | 24 | `notes`, `study` | Exercise exit codes, lookup, failures and stream handling with mocked note contracts. Preserve Mockito test resources. |
| [`RecapCommandLoopTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapCommandLoopTest.java) | Integration | 37 | `markdown`, `notes`, `study` | Cover quick lookup and exploration navigation against real notes. Retain Drafts and Suggestions as nested fixture groups. |
| [`RecapSourceIsolationTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RecapSourceIsolationTest.java) | Integration | 12 | `notes`, `study` | Revoke access between actions and during reads. Confirm cached data is not disclosed. |
| [`RevisionCommandsTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/RevisionCommandsTest.java) | Integration | 9 | `markdown`, `notes`, `study` | Drive exercise commands through the CLI and verify behavior around denial, resume and missing questions. |
| [`StudyCheckpointTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/StudyCheckpointTest.java) | Integration | 50 | `app`, `checkpoints`, `markdown`, `notes`, `study` | Exercise end-to-end save, recovery, review and copy flows with real Markdown and files. Keep at the assembly boundary. |
| [`RecapCommandParserTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/RecapCommandParserTest.java) | Test | 35 | `app`, `checkpoints`, `notes`, `study` | Cover reference, number, command and recovery grammar plus round trips with presented choices. |
| [`RecapOptionsTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/cli/input/RecapOptionsTest.java) | Test | 7 | `app`, `study` | Check defaults, recognized modes, argument order and rejection of malformed startup flags. |
| [`SampleStudyTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/sample/SampleStudyTest.java) | Integration | 7 | `app`, `notes`, `study` | Exercise actual source and destination wiring including the missing-home fallback. Protect the shared JVM property. |
| [`StudyWorkflowEngineTest`](../../app/src/test/java/io/github/saharshpoddarorg/personaldigitalplatform/study/StudyWorkflowEngineTest.java) | Integration | 4 | `checkpoints`, `files`, `markdown`, `notes`, `study` | Uses real Markdown and checkpoints despite the engine name. Run in app tests to avoid a reverse study dependency. Retain package identity for this probe. |

`RecapCommandLoopTest` includes 29 outer cases, four in `Drafts` and four in `Suggestions`. Both groups reuse the enclosing CLI fixture. Keep their JUnit lifecycle intact. `StudyWorkflowEngineTest` stays in its original Java test package in the probe. Its proposed test project is app.
