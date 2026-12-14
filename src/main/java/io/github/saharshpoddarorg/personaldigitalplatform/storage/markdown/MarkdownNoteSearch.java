package io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MarkdownNoteSearch implements NoteSearch {
    private final Path directory;

    public MarkdownNoteSearch(Path directory) {
        this.directory = directory;
    }

    @Override
    public List<Match> find(String topic) throws SearchFailure {
        if (topic == null || topic.isBlank()) {
            throw new IllegalArgumentException("Enter a non-blank topic.");
        }
        String query = topic.strip().toLowerCase(Locale.ROOT);

        var matches = new ArrayList<Match>();
        try (var entries = Files.list(directory)) {
            for (Path file : entries.sorted().toList()) {
                if (!Files.isRegularFile(file) || !file.toString().endsWith(".md")) {
                    continue;
                }
                // Fixture convention only: first level-one heading is the title.
                String title = Files.readAllLines(file).stream()
                        .filter(line -> line.startsWith("# "))
                        .map(line -> line.substring(2).strip())
                        .findFirst()
                        .orElse(file.getFileName().toString());
                if (title.toLowerCase(Locale.ROOT).contains(query)) {
                    // Local fixture reference, not a durable note identity.
                    var reference = new NoteReference(file.getFileName().toString());
                    matches.add(new Match(reference, title, file.toString()));
                }
            }
        } catch (IOException | SecurityException e) {
            throw new SearchFailure("Could not search sample notes in " + directory, e);
        }
        return List.copyOf(matches);
    }
}
