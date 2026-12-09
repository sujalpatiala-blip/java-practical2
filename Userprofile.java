package Wellness;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.regex.Pattern;

public final class Userprofile {
    private static final String SEPARATOR = "|";

    private final String name;
    private final LocalDate createdOn;

    public Userprofile(String name) {
        this(name, LocalDate.now());
    }

    public Userprofile(String name, LocalDate createdOn) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Profile name cannot be blank.");
        }
        if (createdOn == null) {
            throw new IllegalArgumentException("Profile creation date is required.");
        }

        String cleanedName = name.trim();
        if (cleanedName.length() > 80) {
            throw new IllegalArgumentException("Profile name is too long.");
        }

        this.name = cleanedName;
        this.createdOn = createdOn;
    }

    public String getName() {
        return name;
    }

    public LocalDate getCreatedOn() {
        return createdOn;
    }

    public String toFileLine() {
        return String.join(SEPARATOR,
                "PROFILE",
                createdOn.toString(),
                URLEncoder.encode(name, StandardCharsets.UTF_8));
    }

    public static Userprofile fromFileLine(String line) {
        String[] parts = line.split("\\|", -1);

        if (parts.length != 3 || !"PROFILE".equals(parts[0])) {
            throw new IllegalArgumentException("Invalid profile record in file.");
        }

        String name = URLDecoder.decode(parts[2], StandardCharsets.UTF_8);
        return new Userprofile(name, LocalDate.parse(parts[1]));
    }

    public String toFileKey() {
        String key = name.toLowerCase()
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");

        return key.isBlank() ? "journal" : key;
    }
}