# Java coding conventions

These conventions apply to production and test code in this repository.
See the [package guide](../README.md#code-organization) for responsibilities.

## Access and encapsulation

Write access modifiers explicitly except for intentional package access and
implicitly public interface members.
Choose the narrowest access that lets the intended callers do their work.

| Access | Use | Project example |
|---|---|---|
| `private` | Fields, implementation details and construction controlled by the enclosing type | Only the parser creates `InvalidInput` |
| Package-private (omit the modifier) | Collaboration inside one package | `RecapInput` reads `InvalidInput.problem()` |
| `protected` | A deliberate extension point for subclasses | No current extension hook requires it |
| `public` | Supported external contracts and cross-package entry points | `RecapCli.run(workflow, args)` |

Omit redundant `public` on methods, constants and types declared inside an
interface. For example, `NoteSearch.find`, `NoteSearch.validateTopic` and
`NoteSearch.NoteMatch` are implicitly public. Keep `private` on private helpers.
Keep `public` on public top-level interfaces, public interfaces declared in
classes such as `RecapWorkflow.RecapRequest`, and implementing methods in classes.

Java has no package-private keyword. Subpackages are separate packages.

Keep fields private by default. Share immutable constants at package scope when
several collaborators need the same spelling. Prefer final fields for references
that never change and final classes when subclassing has no intended role.

## Single responsibility

**Class level.** Group decisions that change together. Ask where a contributor
would go to change one rule. Startup flags belong in `RecapOptions`, interactive
syntax in `RecapCommandSyntax`, and snapshot recovery in `RecapExploration`.
A change to refresh failure handling should leave ordinary lookup exit codes
alone. Search and lookup share one Markdown source policy, so they can stay
on the same repository.

**Method level.** Give a method one outcome a caller can describe. A coordinator
can call several steps at the same level. Extract a helper when a step has its
own decision or failure policy. For example, `RecapInput.readCommand` retries
invalid input and `readOnce` interprets a single prompt exchange. In exploration,
`refresh` handles eligibility and access failures, while `applyRefresh` decides
whether the returned result should add a visit.

**Review check.** Follow one example through the code. Keep a single owner for
each decision and test through the entry point callers use. Keep small related
operations together when splitting them would only add forwarding methods.
Method count and line count alone are poor reasons to add a class.

## Choosing a Java type

| Type | Use it when | Example |
|---|---|---|
| Final class | A component coordinates work, holds dependencies or changes over time | `RecapConversation` runs one conversation. `RecapSessions` manages the active exploration. |
| Record | Named components define a value and its equality | `SearchResults` snapshots the match list. `Visit` keeps only a kind and subject. |
| Interface | Callers need a contract independent of its implementation | `NoteSearch` and `RecapReader` isolate the workflow from storage. |
| Sealed interface | A closed set of variants carries different data | `RecapView.Search` and `RecapView.Note` each pair a typed request with its matching result. |
| Enum | The alternatives are fixed and need no per-invocation data | `ExplorationAction` names fixed exploration commands, `Visit.Kind` identifies history entries and `Outcome` reports why the conversation ended. |

Records are shallowly immutable. Copy mutable inputs at the boundary when callers
must retain a stable snapshot. Use exhaustive switches on closed sets so that
new variants prompt a review. Give an unexpected combination an explicit failure
when validating data from two independent types. Keep package-private helpers
near their callers and introduce an interface only for a concrete contract.

## Static and instance methods

Ask what supplies the behavior and the data.

- Use an instance method when the operation reads or changes object state,
  uses injected collaborators or implements an instance contract. For example,
  `listMarkdownEntries()` needs the configured directory. `RecapWorkflow.prepare`
  uses the workflow's handlers. Keep presentation operations on their respective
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

- In `RecapCommandSyntax`, `parseSwitchSession` checks the argument and
  converts it to an integer. `RecapSessions.activate` knows which sessions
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

## Constants and contracts

- Name stable rules with `static final` and uppercase words separated by
  underscores. Keep `MARKDOWN_SUFFIX` private to the repository. The CLI and
  search contracts treat references as opaque. Avoid a constants-only interface.
- Share a grammar token such as `REFERENCE_PREFIX` between parsing and display.
  Keep one-off wording in the class that presents it.
- Put method-level `@NotNull` on a line above the declaration. Annotate
  parameters and type arguments where the contract requires them.
  `List<@NotNull NoteMatch>` describes elements, while the return annotation
  describes the list. Annotations alone perform no runtime validation.
- Skip `Objects.requireNonNull` when the first operation already rejects null
  with the intended exception, as `value.isBlank()` does in `NoteReference`.
  Use an explicit check when storing a required reference without first
  dereferencing it or when the caller needs a specific diagnostic.

## Layout and tests

Use four spaces per indentation level. Open type and method bodies on the next
line. Leave a blank line after the top-level opening brace. Keep control-flow
opening braces on the statement line and start `else`, `catch` and `finally`
on separate lines. Keep formatting-only changes in their own commit.

Use package-private JUnit Jupiter test classes and test methods. Keep fixture
fields and helpers private. Declare specific checked exceptions when practical.
Choose the separator by output format. Use `String.join(LineEndings.SYSTEM, ...)`
or `new StringJoiner(LineEndings.SYSTEM)` for native lines. Use `LineEndings.LF`
when assembling authored Markdown blocks, regardless of the running OS. PrintStream handles the
final newline. Leave locale-independent identifiers, paths and Markdown parsing
with their owners. A general Environment class would mix unrelated policies.
Use the JDK separator directly as the independent expectation in transcript tests. Preserve intentional
LF separators inside authored text. Exercise helpers through observable behavior. Run [the Gradle suite](../README.md#check-cli-selection-and-input-failures)
and check the affected CLI flow before publishing.

## Generic type parameters

Use descriptive type parameter names such as `STATE`, `INPUT` and `OUTPUT`
for new generic contracts. Use Java wildcards (`?`, `? extends …`, `? super …`)
where the type is intentionally unnamed.
