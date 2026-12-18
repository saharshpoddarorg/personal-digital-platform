# Sample fixtures

These deliberately small, assistant-written notes are test fixtures, not canonical
vault knowledge or reviewed learning material. The CLI reads only `samples/notes`.

For this experiment, the first `# ` heading supplies the search title. Search is a
case-insensitive substring match on that title, with a filename fallback if absent.
Files are listed in path order; subdirectories are not searched. Only regular files are considered and symlinks are skipped.
The first exact `## Recap` section ends at the next level-one or level-two
heading or EOF. Blank outer lines are trimmed. Missing or empty sections yield
a source pointer. This convention assumes simple fixtures without fenced heading
examples. It does not define a vault format.

For the [guided revision trial](../README.md#guided-revision-and-nested-detours),
pair exact headings `## Question 1` and `## Answer 1`, numbered 1 to 3.
Use the first matching section of each number. Present complete nonblank
pairs in numerical order. An absent pair leaves the recap usable. The two
Strategy fixtures demonstrate nested checks. The memory-model note has none.
