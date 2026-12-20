# Java coding conventions

These conventions apply to production and test code in this repository.
See the [package guide](../README.md#code-organization) for responsibilities.

## Access and encapsulation

For new production code, write access explicitly. Use `private` for
implementation details used only within the declaring type. Use `public`
for types, constructors, methods and constants used by other classes,
including callers in the same package. Avoid package-private and
`protected` declarations. Check production and test callers first.

For example, `CheckpointReader.read` is public because the serializer
calls it. Its `readSession` helper is private. Keep enum constructors
explicitly private. Interface members and generated record members follow
Java's implicit visibility rules. JUnit tests follow the test conventions below.

Keep fields private by default. Share immutable constants publicly when
several collaborators need the same spelling. Prefer final fields for references
that never change and final classes when subclassing has no intended role.

Use one top-level production type per file. Choose names that remain clear
without an enclosing class. For example, `CommandLoopOutcome` describes
why the CLI stopped and `SessionOutcome` records how a session closed.
Moving a public type changes its Java and binary name. Update imports,
examples and callers together. Keep JUnit `@Nested` groups when they share
the enclosing fixture and lifecycle.

## Choosing names at the call site

Read a name alongside the value it returns. For example,
`serializer.deserialize(payload)` yields a `SavedStudy`. Then
`restorer.restore(savedStudy)` checks the live source and rebuilds sessions.
A formatter produces display text. A file store handles disk access.

Use one constant when construction and display must stay consistent.
For example, `SampleStudy` owns the save directory name and
`USER_HOME_PROPERTY`. The constant names the JVM key used for lookup
and diagnostics. Resolve the path at runtime so the value stays current. `RecapCliMessages` combines the name with its
private `HOME_DIRECTORY_PREFIX` for help and cleanup warnings. Keep
display strings out of filesystem operations.

Name related grammar tokens together, such as the numbered heading
prefixes in `MarkdownNote`. Leave ordinary sentence fragments inline.
Identical text can have independent owners. Changing the session
formatter's English labels must never change the stored checkpoint tags.

Name constants after the choice they control. `CheckpointLayout.SESSION_STATUS`
tells the reader to expect a status before each session. Keep the exact
[checkpoint identifiers](../README.md#how-a-checkpoint-identifies-its-layout)
visible together and independent of Java enum spelling. If a new layout
is needed, test a fixed payload and both directions of compatibility.

## Single responsibility

**Class level.** Group decisions that change together. Ask where a contributor
would go to change one rule. Startup flags belong in `RecapOptions`, interactive
syntax in `RecapCommandSyntax`, and checkpoint recovery in `StudyCheckpoints`.
A change to refresh failure handling should leave ordinary lookup exit codes
alone. Search and lookup share one Markdown source policy, so they can stay
on the same repository.

**Method level.** Give a method one outcome a caller can describe. A coordinator
can call several steps at the same level. Extract a helper when a step has its
own decision or failure policy. For example, `RecapInput.readCommand` retries
invalid input and `readOnce` interprets a single prompt exchange. In exploration,
`ExplorationSession.refresh` decides eligibility and adds a visit only for a
changed view. `StudyTransitionPresenter` maps refresh outcomes to terminal
output. `ExplorationCommands` handles a failed read and retains the current
session binding.

**Review check.** Follow one example through the code. Keep a single owner for
each decision and test through the entry point callers use. Keep small related
operations together when splitting them would only add forwarding methods.
Method count and line count alone are poor reasons to add a class.

## Choosing a Java type

| Type | Use it when | Example |
|---|---|---|
| Final class | A component coordinates work, holds dependencies or changes over time | `RecapCommandLoop` runs one conversation. `ExplorationSessions` manages the active exploration. |
| Record | Named components define a value and its equality | `SearchResults` snapshots the match list. `Visit` keeps the kind, subject and originating request. |
| Interface | Callers need a contract independent of its implementation | `NoteSearch` and `RecapReader` isolate the workflow from storage. |
| Sealed interface | A closed set of variants carries different data | `SearchView` and `NoteView` each pair a typed request with its matching result. |
| Enum | The alternatives are fixed and need no per-invocation data | `ExplorationAction` names fixed exploration commands, `VisitKind` identifies history entries and `CommandLoopOutcome` reports why the conversation ended. |

Records are shallowly immutable. Copy mutable inputs at the boundary when callers
must retain a stable snapshot. Use exhaustive switches on closed sets so that
new variants prompt a review. Give an unexpected combination an explicit failure
when validating data from two independent types. Keep helpers
near their callers and introduce an interface only for a concrete contract.

## Static and instance methods

Ask what supplies the behavior and the data.

- Use an instance method when the operation reads or changes object state,
  uses injected collaborators or implements an instance contract. For example,
  `listMarkdownEntries()` needs the configured directory. `RecapWorkflow.prepare`
  uses the injected search and reader. Keep presentation operations on their respective
  message and formatter objects.
- Prefer `private static` for a helper that needs no receiver. For example,
  `referenceFor(Path)` derives a reference from its argument. If it later needs
  a repository-specific naming policy, make it an instance method at that point.
- Static methods also suit entry points, named factories and self-contained
  parsing or validation. Keep them close to the type that owns the rules.
- Static methods can still perform I/O. `readMarkdownNote(Path)` reads the
  filesystem. Keep that operation behind the replaceable Markdown adapter.
  Avoid global mutable dependencies and passing an entire object to a static
  helper just to reach its fields.

## Where helpers belong

Use the JDK directly when it already expresses the operation. For example,
`String.isBlank()` needs no wrapper or extra dependency. Name a private
helper when several steps express one rule. Keep its constants with it.

- In `RecapCommandParser`, `parseSwitchSession` checks the argument and
  converts it to an integer. `ExplorationSessions.switchTo` knows which sessions
  exist. Keep those checks separate.
- Name patterns for their role. A displayed choice accepts `+1`, while
  `/switch +1` is invalid. A shared `isNumeric` would hide that difference.
  Strip navigation text once and pass the original line to reference parsing.
- Extract a focused class when multiple callers need the same rule or a
  responsibility can evolve independently. For example, a Markdown reader
  could own decoding if additional consumers need that policy. Today the
  repository owns file access and `MarkdownNote` interprets the content.
- Prefer a name that explains the responsibility, such as `RecapCommandSyntax`.
  Avoid catch-all containers such as `RegexUtils`, `StringUtils` and
  `MarkdownFileUtils`. Similar syntax alone does not imply shared behavior.

## Package boundaries

Group types by the behavior that changes together. Trace one request
across the [package map](../README.md#code-organization) before moving a type.
`cli.input` parses the command, `cli` drives the conversation and
`cli.output` presents the result. Native CLI numbering belongs to the
command language. Keep sample configuration under `sample`.

A Java caller can execute study activities without the terminal. Keep
the retained model in `study.model` and live navigation in `study.session`.
Use `study.checkpoint.codec` for saved data, layouts, tags and bounded
encoding. Use `study.checkpoint` for source verification and recovery.
Filesystem operations belong under `storage`. Avoid dependency cycles.
Mirror the owning package for tests and keep transcript tests in `cli`.
Place tests in the smallest project with all required dependencies. For
example, `StudyWorkflowEngineTest` uses real storage, so it lives in app
under the engine's package. Keep the study test classpath free of app.
Java subpackages do not inherit package access. Keep each sealed interface and its direct variants in the same
package and list the variants in its `permits` clause. For example,
`cli.command` owns `LookupCommand`, `study.activity` owns `LookupActivity`,
and `study.transition` owns `LookupTransition`.

## Constants and contracts

- Keep a rule with its owner. `StudyFileStore` defines the save name limit
  and exposes it for help text. `RecapCommandSyntax` owns confirmation tokens.
  `CheckpointEntry` owns the retention reminder threshold.
- Separate rules can share a number. The Markdown heading limit and exercise
  length evolve independently. Keep fixed checkpoint expectations independent
  from the serializer constants so an accidental format change fails a test.

- Name stable rules with `static final` and uppercase words separated by
  underscores. Use `FileType.MARKDOWN.filename(id)` for a new copy and
  `FileType.STUDY.baseName(filename)` for candidate names. Keep existing note
  references opaque. Avoid a constants-only interface.
- Keep slash-prefixed CLI tokens in `RecapCommandSyntax`, composed from its
  `COMMAND_PREFIX` and a command name. This keeps complete tokens as compile-time
  constants for parser switch labels and display text. Do not apply the command
  prefix to argument keywords or other token types such as `ref:`.
- Keep token-to-action lookups with their action enums. Map only enum values
  that correspond directly to command tokens; argument-derived outcomes have
  no direct token.
- Share a grammar token such as `REFERENCE_PREFIX` between parsing and display.
  Keep one-off wording in the class that presents it.
- Put method-level `@NotNull` on a line above the declaration. Annotate
  parameters and type arguments where the contract requires them.
  `List<@NotNull NoteMatch>` describes elements, while the return annotation
  describes the list. The Gradle build uses JetBrains
  annotations as `compileOnly`. They add no runtime checks.
- Treat `@NotNull` as a caller obligation. For recap requests and results,
  draft origins and closure outcomes, rely on that declaration alone.
  Avoid explicit `Objects.requireNonNull` checks and tests that pass null
  to these parameters to assert a runtime exception. Invalid null inputs
  can be stored or reach an early return. Validate untrusted external
  input before calling these APIs.
- Keep domain validation. `TextChecks.requireNonBlank` rejects empty and
  whitespace-only text with `IllegalArgumentException` and preserves all
  spaces in accepted text. Search topics and note references use this rule.
  Keep tests for valid absence, including empty optionals and a missing
  home property, and for unsupported modes and session transitions.

## Layout and tests

Use four spaces per indentation level. Open type and method bodies on the next
line. Leave a blank line after the top-level opening brace. Keep control-flow
opening braces on the statement line and start `else`, `catch` and `finally`
on separate lines. Keep formatting-only changes in their own commit.

Keep a readable method chain on one line when it fits through column
121, including indentation and punctuation. For longer expressions,
keep the receiver with its first call and start each subsequent call
on a new line with a leading dot. Indent continuations eight spaces.
Name intermediate values if nested arguments obscure the flow.

```java
return prepareForStudy(request, mode).result();
```

Use package-private JUnit Jupiter test classes and test methods. Keep fixture
fields and helpers private. Declare specific checked exceptions when practical.
Choose the separator by output format. Use LineEndings.SYSTEM.join or
newJoiner for native lines. Normalize embedded recap text at the display
boundary. MarkdownNote uses LineEndings.LF.join to keep data stable across
hosts. PrintStream terminates the final line. Use the JDK separator as an
independent test expectation. Exercise helpers through observable behavior. Run [the Gradle suite](../README.md#check-cli-selection-and-input-failures)
and check the affected CLI flow before publishing.

## Generic type parameters

Use descriptive type parameter names such as `STATE`, `INPUT` and `OUTPUT`
for new generic contracts. Use Java wildcards (`?`, `? extends …`, `? super …`)
where the type is intentionally unnamed.
