package Wellness;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.stream.Collectors;

public class JournalManager {
    private final Userprofile profile;
    private final List<JournalEntry> entries = new ArrayList<>();
    private int nextId = 1;

    public JournalManager(Userprofile profile) {
        if (profile == null) {
            throw new IllegalArgumentException("Profile is required.");
        }
        this.profile = profile;
    }

    public Userprofile getProfile() {
        return profile;
    }

    public JournalEntry addEntry(LocalDate date, int rating, Mood mood, String note) {
        JournalEntry entry = new JournalEntry(nextId++, date, rating, mood, note);
        entries.add(entry);
        return entry;
    }

    void restoreEntry(JournalEntry entry) {
        if (entry == null) {
            throw new IllegalArgumentException("Entry is required.");
        }
        entries.add(entry);
        nextId = Math.max(nextId, entry.getId() + 1);
    }

    public boolean deleteEntry(int id) {
        return entries.removeIf(entry -> entry.getId() == id);
    }

    public int size() {
        return entries.size();
    }

    public List<JournalEntry> getAllEntries() {
        return entries.stream()
                .sorted(EntryComparators.BY_DATE_ASC)
                .collect(Collectors.toList());
    }

    public List<JournalEntry> getSorted(Comparator<JournalEntry> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("Sort order is required.");
        }

        List<JournalEntry> copy = new ArrayList<>(entries);
        copy.sort(comparator);
        return copy;
    }

    public List<JournalEntry> filterByMood(Mood mood) {
        if (mood == null) {
            return Collections.emptyList();
        }

        return entries.stream()
                .filter(entry -> entry.getMood() == mood)
                .sorted(EntryComparators.BY_DATE_DESC)
                .collect(Collectors.toList());
    }

    public List<JournalEntry> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return Collections.emptyList();
        }

        String searchTerm = keyword.trim().toLowerCase(Locale.ROOT);

        return entries.stream()
                .filter(entry ->
                        entry.getNote().toLowerCase(Locale.ROOT).contains(searchTerm)
                        || entry.getMood().getLabel()
                                .toLowerCase(Locale.ROOT).contains(searchTerm))
                .sorted(EntryComparators.BY_DATE_DESC)
                .collect(Collectors.toList());
    }

    public List<JournalEntry> between(LocalDate from, LocalDate to) {
        if (from == null || to == null || from.isAfter(to)) {
            throw new IllegalArgumentException("Enter a valid date range.");
        }

        return entries.stream()
                .filter(entry -> !entry.getDate().isBefore(from)
                        && !entry.getDate().isAfter(to))
                .sorted(EntryComparators.BY_DATE_ASC)
                .collect(Collectors.toList());
    }

    public OptionalDouble averageRating() {
        return entries.stream()
                .mapToInt(JournalEntry::getRating)
                .average();
    }

    public Map<Mood, Long> moodFrequency() {
        return entries.stream()
                .collect(Collectors.groupingBy(
                        JournalEntry::getMood,
                        () -> new EnumMap<>(Mood.class),
                        Collectors.counting()));
    }

    public Optional<Map.Entry<Mood, Long>> mostFrequentMood() {
        return moodFrequency().entrySet().stream()
                .max(Map.Entry.<Mood, Long>comparingByValue()
                        .thenComparing(Map.Entry.comparingByKey()));
    }

    public static LocalDate weekStart(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date is required.");
        }
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    public Map<DayOfWeek, Double> weeklyAverages(LocalDate anyDayInWeek) {
        LocalDate start = weekStart(anyDayInWeek);
        LocalDate end = start.plusDays(6);

        Map<DayOfWeek, Double> averages = new EnumMap<>(DayOfWeek.class);

        between(start, end).stream()
                .collect(Collectors.groupingBy(
                        entry -> entry.getDate().getDayOfWeek(),
                        Collectors.averagingInt(JournalEntry::getRating)))
                .forEach(averages::put);

        return averages;
    }

    public String weeklyPatternText(LocalDate anyDayInWeek) {
        LocalDate start = weekStart(anyDayInWeek);
        Map<DayOfWeek, Double> averages = weeklyAverages(anyDayInWeek);
        StringBuilder output = new StringBuilder();

        output.append("Weekly mood pattern: ")
                .append(start)
                .append(" to ")
                .append(start.plusDays(6))
                .append(System.lineSeparator());

        for (DayOfWeek day : DayOfWeek.values()) {
            String dayName = day.getDisplayName(
                    java.time.format.TextStyle.SHORT, Locale.ENGLISH);
            Double average = averages.get(day);

            if (average == null) {
                output.append(String.format("  %-4s  (no check-in)%n", dayName));
            } else {
                int barLength = (int) Math.round(average);
                output.append(String.format(
                        "  %-4s  %-5s %.1f%n",
                        dayName, "#".repeat(barLength), average));
            }
        }

        if (averages.isEmpty()) {
            output.append("  No entries recorded this week.")
                    .append(System.lineSeparator());
        } else {
            double weekAverage = averages.values().stream()
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .orElse(0);

            Map.Entry<DayOfWeek, Double> highest = averages.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .orElseThrow();

            Map.Entry<DayOfWeek, Double> lowest = averages.entrySet().stream()
                    .min(Map.Entry.comparingByValue())
                    .orElseThrow();

            output.append(String.format("  Week average: %.1f / 5%n", weekAverage));
            output.append(String.format(
                    "  Highest day : %s (%.1f)%n",
                    highest.getKey(), highest.getValue()));
            output.append(String.format(
                    "  Lowest day  : %s (%.1f)%n",
                    lowest.getKey(), lowest.getValue()));
        }

        return output.toString();
    }
}