# 2026-12-14 · Java review

The user requested a full Java review and refactoring for local review.
Started clean on main at 734f20b. Verified implementation #5 and planning #10
merged and branched from fetched origin/main at 446fab0.

## Proposed changes

- Application owns process termination. RecapCli.run returns an int instead of
  void so a caller can handle failures without exiting the JVM. Recompile callers.
- The user asked for an architecture review with special attention to scattered
  formatting. The first pass extracted print methods but still sent exception
  messages straight to the terminal. RecapCliMessages now owns prompts, usage,
  validation feedback and error text. RecapInput owns command syntax
  and reports specific input problems. RecapCli coordinates workflow calls.
  RecapInput handles retries. Unexpected backend argument errors no longer become usage errors.
- NoteAccessFailure replaces NoteSearch.SearchFailure and takes an operation, source description and cause. External
  adapters using the old message/cause constructor would need updating.
  The CLI renders these fields without parsing diagnostic messages. Blank
  input diagnostics in Java can change independently of terminal messages.
- SearchResults snapshots the search result to keep displayed numbering stable
  even with a mutable search implementation. The mode check remains at both
  entry points so unsupported modes cannot prompt or access notes.
- MarkdownNoteSearch handles file access and lookup. A package-private
  MarkdownNote handles title and recap parsing independently of file access.
  Heading rules can change without editing filesystem code. No new interface
  or parser framework is needed for this one fixture format.
  Full file decoding retains error reporting even after the first title.

## Type and nullness review

The user requested a review of type boundaries, nesting, optional arguments,
variables and annotation libraries. These choices are local proposals.

- NoteSearch and RecapReader are separate functional interfaces. Both can
  report NoteAccessFailure, so the failure stands alone. Its operation enum
  stays nested. No interface is needed for every concrete class.
- RecapReader.RecapNote replaces RecapWorkflow.Note. Storage returns data and
  RecapWorkflow wraps the selected note in NoteFound. Java consumers of the old
  nested Reader, Note and SearchFailure types must migrate. NoteMatch stays with
  NoteSearch. The sealed request/result variants stay with their workflow.
- Records carry values. SearchResults and MarkdownNote snapshot their lists.
  Classes own orchestration, terminal I/O and storage. The static-only Application
  entry point has a private constructor.
- Omitting the mode defaults to NON_AI. An empty parse result means invalid
  arguments. An empty lookup means no note. An empty recap means an existing
  note lacks that section. Keep those meanings distinct. Avoid optional
  parameters and nullable sentinels. Use var where the initializer is clear.
- Null is invalid even at the two defensive validation sites. The user
  chose explicit JetBrains annotations over JSpecify package defaults.

**Accepted** — JetBrains Annotations 26.1.0, compile-only. The version is
centralized in gradle.properties. Parameters, results, record components and
collection/array contracts use @NotNull. There is no nullable contract today.
Defensive checks remain. No IDE changes or build-time nullness checker.

## Collection nullness

The user asked whether the inner @NotNull on NoteSearch.find was necessary.
Retained both annotations under the explicit annotation convention. The outer
one covers the list and the inner one covers each match. Removing the latter
would leave element nullness unspecified. The same distinction applies to
arrays and their components. No default annotation policy was introduced.

Verified separate return, type argument and parameter annotations with javap
on both find declarations. Temporary checks confirmed non-null matches,
empty search results, rejection of a null topic and rejection of a null list
entry by SearchResults. The latter comes from List.copyOf, independently of
annotation metadata.

## Java callers

Compared both collection annotation forms with the configured dependency.
Only the explicit element annotation emitted a return type argument annotation.
Retained the explicit contracts.

The proposed Application.createSampleWorkflow() shares fixture
wiring. SearchNotes rejects null and blank topics at construction via
NoteSearch.validateTopic. SelectNote rejects a null reference. Previously a
direct caller could construct both malformed requests. The workflow checks
required dependencies, request and mode. No abstract base class was needed.
Interpretation and execution remain independent. AI integration is deferred.

A temporary Java caller with stdin disconnected verified repeatable search,
selection, missing reference, literal CLI syntax as search text, invalid inputs
and unsupported modes. Offline Gradle, in-memory checks and all 29 CLI
comparisons passed after the change. See the [Java example](../../README.md#call-the-sample-workflow-from-java).

## Naming review

The user wants names that make sense when imported without their enclosing
type. Request and Result became RecapRequest and RecapResult. Commands use
verbs (SearchNotes, SelectNote). SearchResults can be empty. NoteFound reports
successful lookup even when the note lacks a recap. NoteNotFound specifically
means the reference did not resolve. Mode became ExecutionMode. Update Java
imports, constructors and switch cases together. CLI syntax is unchanged.

## Where behavior can vary

The user asked which abstractions the three modes justify. **Proposed locally** —
keep the mode separate from the request. ExecutionMode lists recognized names.
RecapWorkflow.supports(mode) replaces Mode.supported() and reflects the
immutable mapping from modes to their actual implementations. One private
functional interface is enough to handle checked note access failures. Only
NON_AI has an implementation. Unknown or unavailable modes never fall back.
The CLI checks before prompting and direct callers get UnsupportedMode.

| Change under consideration | Smallest place to change | When to introduce another abstraction |
|---|---|---|
| Understand a different phrasing of a topic | Produce a SearchNotes request upstream of execution | A second interpreter needs to share request validation |
| Change which real notes match or their order | NoteSearch.find returns ordered, source-backed matches | A second retrieval algorithm can implement NoteSearch. Extract ranking separately if reused across sources |
| Read a selected note | RecapReader.read resolves the original reference within the same source | A new storage adapter needs its own resolution rules |
| Coordinate multiple searches or choose the next action | RecapWorkflow execution for that mode | A concrete second workflow may justify a separate class. Revisit result types if it needs clarification or partial results |
| Change terminal output | Typed formatters and RecapCliMessages for text, RecapOutput for streams | A second delivery channel has different presentation needs |

**Deferred** — one search class per mode, a shared execution engine, AI
providers and agent tools. A different interpreter could still use the same
search. A generated explanation cannot stand in for a retrieved match or
authored text. Future modes require an explicit scope and permission review.
No new mode behavior is approved by this refactor.

## Repository-wide dependencies

The user requested shared library management across the repository. The proposed
implementation defines Maven Central and artifact coordinates in settings. The programmatic Gradle catalog reads the
existing registry so no second version file needs synchronization. The consuming
project keeps the scope declaration. A separate Java package or runtime module
would add a dependency for a build concern. A shared convention plugin can be
considered if multiple projects later repeat the same scope or plugin setup.

The offline build used the checked-in annotation version despite a conflicting
command-line property. A disposable second project compiled using the shared
alias. Negative checks rejected a project-local repository and malformed
version. The updater status report includes settings.gradle. Bash syntax passed.
No wrapper regeneration or persistent test subproject was needed.

## Method responsibilities

The user requested single responsibility at method level. Reviewed all eleven
Java sources. The local changes separate input retries (readRequest) from
workflow result handling (runConversation), and explicit reference parsing
from numbered selection. A fresh RecapInput owns the displayed choices
for each conversation and clears them on Other. The workflow delegates selected-note lookup.
Markdown storage separates topic normalization and reference resolution from
file reading. Section boundaries and blank-line trimming have separate methods.
Short cohesive methods stay together.

Seven extra comparisons covered Other with blank, invalid or direct references,
numbers, repeated Other and EOF, plus a blank retry with choices. An in-memory
check reused a CLI instance across two runs to verify choices reset.

## Duplication review

The user requested copy-paste detection and focused reuse of formatting logic.
PMD CPD was unavailable. A temporary token scan and manual review covered
15 Java sources and the Gradle scripts. RecapCliMessages owns formatModes
and RecapOutput owns printPrompt. RecapInput.readLine handles stripping and EOF. These helpers
have one owner each. A general utility package would obscure that ownership.
Settings and build scripts share the root registry reader in gradle/versions.gradle.

After formatter extraction, four short exact matches at the 15-token threshold were
signatures or catch clauses for distinct operations. No matches at 25 tokens
with string literals normalized. This was a local heuristic, not a CI check.
The 29 comparisons, in-memory checks, offline build, dependency reports and
disposable subproject checks passed again.

## Static and instance methods

The user asked about helper classes, duplication and Tell, Don't Ask.
The local proposal keeps decisions near the state or policy they depend on.
RecapInput previously received a list on each static parse call. It now owns
the scanner and displayed choices for a run. Workflow callers ask supports(mode)
instead of inspecting the handler set. The workflow also checks at execution.
The formatters read records so Java callers remain independent of
terminal presentation.

Keep argument-only helpers such as formatModes and trimBlankLines private
and static. Keep topic validation next to the search contract. The static
RecapCli.run entry point wires system streams to an instance. File I/O stays
inside the replaceable Markdown adapter. Its private readNote helper depends
only on the supplied file and the filesystem. No shared utility class or
abstract base is justified by the remaining duplication.

Rechecked mode availability, choice reset on repeated runs, direct Java
calls, all 29 CLI comparisons, the offline build and the local token scan.

## Formatting ownership

**Superseded proposal** — the user requested separate formatting classes
and a distinction between common and specific behavior. The single formatter
initially included all CLI wording. Search rows and recaps can change independently,
so they initially shared a package-private `TextFormatter<T>` contract with one format
method. SearchResultsTextFormatter preserves choice order. RecapTextFormatter
preserves authored text. RecapOutput accepts each independently, picks the
stream and handles line termination and prompt flushing.

RecapCliMessages owns usage, prompts and diagnostics. No shared base class or
global formatter registry. Source extraction, file references and internal
exception diagnostics retain their own rules outside presentation. Direct Java
callers can consume structured results without choosing a formatter.

Temporary checks replaced each formatter independently and verified the other
output stayed intact. The full CLI comparisons include Unicode, literal percent
sequences, nested headings and whitespace. The formatter types add no public API or dependency.

## Checks and handoff

Gradle resolved org.jetbrains:annotations:26.1.0 on compileClasspath.
runtimeClasspath reported no dependencies. Offline Gradle classes/run passed
before and after on Temurin 25.0.5.
javac -Xlint:all reported no warnings. All 30 temporary comparisons matched
stdout, stderr and exit status across selections, retries, direct references,
EOF, modes, missing directory, symlink exclusion, nested and empty sections,
and malformed UTF-8. Sample files unchanged. No JUnit suite or IDE verification.

Temporary in-memory checks covered mutable search results, injected terminal
streams, unsupported modes before input or storage access, unexpected backend
argument errors and technical error rendering. Both unavailable modes rejected
both request types without storage access. The CLI left input untouched for
each. The available set rejected mutation. NON_AI queries called only search
and selections called only the reader. Review scope remains the sample
CLI. The simple Markdown rules and filename replacement limitation in the
[recap record](2026-12-14-recap.md) still apply.

## 2026-12-16 · Formatter review and publication

**Superseded** — retain the functional interface. A lambda can replace search
rendering and a method reference can replace recap rendering independently.
A multi-method interface would require a replacement to supply both operations.
Revisit that choice when the whole presentation has to change together.
Keep related prompts and errors as named methods on the concrete message class.

Preserved the original LF between the recap heading and authored text.
Compared 23 CLI cases under both LF and simulated CRLF with the merged
baseline. All 46 matched stdout, stderr and exit status on both the refactor
and the direct Java variant. Independent formatter substitution, direct Java
calls without stdin, offline Gradle and warning-enabled compilation passed.

The review separates dependency setup, Java restructuring and direct Java
entry with stricter validation. See the [checkpoint](../../RESUME.md) for
publication status and [iteration](../iterations/iteration-001.md) for scope.


## 2026-12-16 · Named formatter methods

**Accepted** — make output semantics visible in code completion and at both
CLI call sites. `SearchResultsFormatter.formatNumberedChoices` documents
ordering and empty results. `RecapFormatter.formatRecapWithSource` documents
how missing material is shown. RecapOutput handles streams and final newlines.

The earlier substitution check proved a renderer could be replaced, but its
replacement discarded the selection numbers. No production caller needed
the generic interface or formatter injection. Removed both. Revisit a
dedicated interface if multiple renderers need to honor the same named
operation. A combined interface would suit switching the entire presentation.

PR #7 commit `b16d470` was synced into draft #8 with approval. Both passed
the 46 comparisons, lint compilation and temporary in-memory checks covering
an unsorted pair of choices, selecting the second reference, empty results,
authored spacing and missing content. No PR was merged.

## 2026-12-16 · Follow-up review before fixes

Reviewed all 14 Java files, including the local CLI edits. JDK 25 lint,
in-memory assertions and 46 CLI comparisons passed. Three additional probes
reproduced the same problems on the current tree and baseline 446fab0.

1. A displayed reference for a filename starting with a space resolved a
   different file without that space. The parser strips significant characters.
2. With ar-EG, copying the displayed second number started a topic search.
   The formatter uses localized digits while selection expects ASCII.
3. An input stream throwing IOException produced exit status zero. Scanner
   exposed the failure through ioException while hasNextLine returned false.

**Proposed** — put reversible reference rendering and parsing together,
use locale-independent choice numbers and distinguish input failures from
EOF. Decide compatibility for whitespace in existing references first.
Keep these behavior changes separate from structural work.

Keep RecapCliMessages as one concrete wording class. Consider separate topic
and choice prompt names, and move command syntax and the input problem type
out of the stateful reader to remove the dependency cycle. Keep stream and
flush policy in RecapOutput. No second message implementation is needed.

## 2026-12-16 · CLI responsibilities, fixes and final review

**Accepted direction** — group related methods while keeping command
syntax, conversation state, wording, result formatting and stream handling
independent. Prefer specific names and consistent CLI style. The user
authorized the three fixes separately from structural work and inclusion of
the existing brace, annotation and instance-method edits.

- **#9** keeps six CLI classes. RecapCommandSyntax owns command parsing,
  reference spelling and input problems. The reader owns choices and retries.
  No formatter or message class depends on the reader. RecapResultFormatter
  groups two named operations that render workflow data. This supersedes
  the separate single-operation classes in #7. The CLI style commit preserves
  braces on new lines for classes and methods, separate return annotations
  and the instance method for rendering one choice.
- **#10** preserves characters after `ref:` and rejects blank identifiers.
  This changes padded input. Ordinary topics and choice numbers still trim
  whitespace. Numbers render in ASCII. Failed input, including a partial
  command, exits with status 1 and a diagnostic. Clean EOF succeeds.
  The [standalone checks](https://github.com/saharshpoddarorg/personal-digital-platform/blob/6a10942/scripts/RecapCliChecks.java) originally ran separately
  from Gradle tests. The leading-space fixture pair also passed on disk.
- **#11** separates prompting from validation retries and names exit statuses.
  MarkdownNoteRepository replaces MarkdownNoteSearch. Migrate imports and
  constructors and recompile. NoteSearch and RecapReader stay independent.
  Only NON_AI runs. No new interface or shared utility was needed.

The final JDK 25 offline build and sample run, lint compilation, direct caller
without stdin, in-memory checks and standalone checks passed. All 23 original
cases matched with LF and simulated CRLF. A local token scan normalized strings
and excluded imports and comments across 14 production sources and one check.
No repeated 25-token blocks appeared. At 16 tokens the five matches were
signatures, exception translation and paired fixtures. PMD CPD was unavailable.
JUnit and IDE verification remain deferred. See [review order](../../RESUME.md).

## 2026-12-16 · JUnit migration

**Accepted** — the request for JUnit supersedes the deferral above. PR #12
replaces the main-method runner with two Jupiter classes in the standard
test source set. The shared catalog imports the 6.1.3 BOM for tests only.
Maven Central and the JUnit documentation listed 6.1.3 as the latest
stable release at verification. The newer 6.2.0-M1 was a milestone.

Gradle discovered three input termination cases and five selection cases.
All eight passed with no skips in both the test task and an offline build.
Dependency inspection confirmed matching Jupiter and launcher versions
and no production runtime dependencies. No IDE or production changes
are included in this migration.
