package Wellness;

import java.util.Comparator;

public final class EntryComparators {
    private EntryComparators() {
    }

    public static final Comparator<JournalEntry> BY_DATE_ASC =
            Comparator.comparing(JournalEntry::getDate)
                    .thenComparingInt(JournalEntry::getId);

    public static final Comparator<JournalEntry> BY_DATE_DESC =
            Comparator.comparing(JournalEntry::getDate)
                    .reversed()
                    .thenComparing(Comparator.comparingInt(JournalEntry::getId).reversed());

    public static final Comparator<JournalEntry> BY_RATING_DESC =
            Comparator.comparingInt(JournalEntry::getRating)
                    .reversed()
                    .thenComparing(BY_DATE_DESC);

    public static final Comparator<JournalEntry> BY_MOOD_THEN_DATE =
            Comparator.comparing((JournalEntry entry) -> entry.getMood().getLabel())
                    .thenComparing(BY_DATE_DESC);
}
