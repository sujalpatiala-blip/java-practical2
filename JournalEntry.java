package Wellness;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Objects;

public final class JournalEntry implements Comparable<JournalEntry> {
    private static final String SEPARATOR = "|";
    private static final int MAX_NOTE_LENGTH = 500;

    private final int id;
    private final LocalDate date;
    private final int rating;
    private final Mood mood;
    private final String note;

    public JournalEntry(int id, LocalDate date, int rating, Mood mood, String note) {
        if (id < 1) {
            throw new IllegalArgumentException("Entry ID must be positive.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Date is required.");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date cannot be in the future.");
        }
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be from 1 to 5.");
        }
        if (mood == null) {
            throw new IllegalArgumentException("Mood is required.");
        }

        String cleanedNote = note == null ? "" : note.trim();
        if (cleanedNote.length() > MAX_NOTE_LENGTH) {
            throw new IllegalArgumentException(
                    "Note cannot be longer than " + MAX_NOTE_LENGTH + " characters.");
        }

        this.id = id;
        this.date = date;
        this.rating = rating;
        this.mood = mood;
        this.note = cleanedNote;
    }

    public int getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public int getRating() {
        return rating;
    }

    public Mood getMood() {
        return mood;
    }

    public String getNote() {
        return note;
    }

    public boolean hasNote() {
        return !note.isBlank();
    }

    public String toFileLine() {
        String encodedNote = URLEncoder.encode(note, StandardCharsets.UTF_8);
        return String.join(SEPARATOR,
                Integer.toString(id),
                date.toString(),
                Integer.toString(rating),
                mood.name(),
                encodedNote);
    }

    public static JournalEntry fromFileLine(String line) {
        String[] parts = line.split("\\|", -1);

        if (parts.length != 5) {
            throw new IllegalArgumentException("Invalid journal entry in file.");
        }

        String decodedNote = URLDecoder.decode(parts[4], StandardCharsets.UTF_8);

        return new JournalEntry(
                Integer.parseInt(parts[0]),
                LocalDate.parse(parts[1]),
                Integer.parseInt(parts[2]),
                Mood.valueOf(parts[3]),
                decodedNote);
    }

    @Override
    public int compareTo(JournalEntry other) {
        int dateOrder = this.date.compareTo(other.date);
        return dateOrder != 0 ? dateOrder : Integer.compare(this.id, other.id);
    }

    @Override
    public String toString() {
        String noteText = hasNote() ? note : "(no note)";
        return String.format(
                "#%-4d %s | Rating: %d/5 | %-9s | %s",
                id, date, rating, mood.getLabel(), noteText);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof JournalEntry)) {
            return false;
        }
        JournalEntry other = (JournalEntry) object;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}