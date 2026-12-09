package Wellness;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class JournalStorage {
    private final Path directory;

    public JournalStorage(Path directory) {
        if (directory == null) {
            throw new IllegalArgumentException("Storage directory is required.");
        }
        this.directory = directory;
    }

    public JournalStorage() {
        this(Paths.get("wellness_data"));
    }

    private Path journalPath(Userprofile profile) {
        return directory.resolve(profile.toFileKey() + ".journal");
    }

    private Path summaryPath(Userprofile profile) {
        return directory.resolve(profile.toFileKey() + "_summary.txt");
    }

    public boolean exists(String profileName) {
        Userprofile profile = new Userprofile(profileName);
        return Files.exists(journalPath(profile));
    }

    public void save(JournalManager manager) throws IOException {
        Files.createDirectories(directory);

        List<String> lines = new ArrayList<>();
        lines.add(manager.getProfile().toFileLine());

        for (JournalEntry entry : manager.getAllEntries()) {
            lines.add(entry.toFileLine());
        }

        Files.write(
                journalPath(manager.getProfile()),
                lines,
                StandardCharsets.UTF_8);
    }

    public JournalManager load(String profileName) throws IOException {
        Userprofile requestedProfile = new Userprofile(profileName);
        Path path = journalPath(requestedProfile);

        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        if (lines.isEmpty()) {
            throw new IOException("Journal file is empty.");
        }

        try {
            Userprofile profile = Userprofile.fromFileLine(lines.get(0));
            JournalManager manager = new JournalManager(profile);

            for (int i = 1; i < lines.size(); i++) {
                if (!lines.get(i).isBlank()) {
                    manager.restoreEntry(JournalEntry.fromFileLine(lines.get(i)));
                }
            }

            return manager;
        } catch (RuntimeException exception) {
            throw new IOException("Journal file contains invalid data.", exception);
        }
    }

    public Path saveSummary(Userprofile profile, String text) throws IOException {
        Files.createDirectories(directory);
        Path path = summaryPath(profile);
        Files.writeString(path, text, StandardCharsets.UTF_8);
        return path;
    }
}