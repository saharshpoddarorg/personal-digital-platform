package io.github.saharshpoddarorg.personaldigitalplatform.storage.markdown;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteReference;
import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteSearch;
import io.github.saharshpoddarorg.personaldigitalplatform.recap.RecapWorkflow;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class MarkdownNoteSearch implements NoteSearch, RecapWorkflow.Reader {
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
        for (Path file : files()) {
            String title = title(file, lines(file));
            if (title.toLowerCase(Locale.ROOT).contains(query)) {
                matches.add(new Match(reference(file), title, file.toString()));
            }
        }
        return List.copyOf(matches);
    }

    @Override
    public Optional<RecapWorkflow.Note> read(NoteReference reference) throws SearchFailure {
        // Compare against current entries. Never resolve user text as a path.
        for (Path file : files()) {
            if (reference(file).equals(reference)) {
                var lines = lines(file);
                return Optional.of(new RecapWorkflow.Note(title(file, lines), file.toString(), recap(lines)));
            }
        }
        return Optional.empty();
    }

    private List<Path> files() throws SearchFailure {
        try (var entries = Files.list(directory)) {
            return entries.filter(file -> file.toString().endsWith(".md"))
                    .filter(file -> Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS))
                    .sorted().toList();
        } catch (IOException | UncheckedIOException | SecurityException e) {
            throw new SearchFailure("Could not list sample notes in " + directory, e);
        }
    }

    private static List<String> lines(Path file) throws SearchFailure {
        try (var input = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS);
             var reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8.newDecoder()))) {
            return reader.lines().toList();
        } catch (IOException | UncheckedIOException | SecurityException e) {
            throw new SearchFailure("Could not read " + file, e);
        }
    }

    private static NoteReference reference(Path file) {
        return new NoteReference(file.getFileName().toString());
    }

    private static String title(Path file, List<String> lines) {
        return lines.stream().filter(line -> line.startsWith("# "))
                .map(line -> line.substring(2).strip()).findFirst()
                .orElse(file.getFileName().toString());
    }

    // Fixture convention only. Preserve nested headings and authored line breaks.
    private static Optional<String> recap(List<String> lines) {
        int heading = lines.indexOf("## Recap");
        if (heading < 0) {
            return Optional.empty();
        }
        int end = heading + 1;
        while (end < lines.size() && !lines.get(end).startsWith("# ") && !lines.get(end).startsWith("## ")) {
            end++;
        }
        int start = heading + 1;
        while (start < end && lines.get(start).isBlank()) {
            start++;
        }
        while (end > start && lines.get(end - 1).isBlank()) {
            end--;
        }
        return start == end ? Optional.empty() : Optional.of(String.join("\n", lines.subList(start, end)));
    }
}
