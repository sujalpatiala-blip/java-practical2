package Wellness;

import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;

public class SummaryGenerator {
    public static final String DISCLAIMER =
            "This summary only counts what you recorded. It is not a medical or "
            + "psychological assessment and cannot diagnose anything. If you are "
            + "worried about how you feel, please talk to a trusted person or a "
            + "qualified professional.";

    private final JournalManager manager;

    public SummaryGenerator(JournalManager manager) {
        if (manager == null) {
            throw new IllegalArgumentException("Journal manager is required.");
        }
        this.manager = manager;
    }

    public String generate() {
        StringBuilder output = new StringBuilder();
        String divider = "=".repeat(52);

        output.append(divider).append(System.lineSeparator());
        output.append("PRIVATE MOOD SUMMARY - ")
                .append(manager.getProfile().getName())
                .append(System.lineSeparator());
        output.append("Generated on ")
                .append(LocalDate.now())
                .append(System.lineSeparator());
        output.append(divider).append(System.lineSeparator());

        int total = manager.size();

        if (total == 0) {
            output.append("No check-ins recorded yet.")
                    .append(System.lineSeparator())
                    .append(System.lineSeparator())
                    .append(DISCLAIMER)
                    .append(System.lineSeparator());
            return output.toString();
        }

        output.append("Total check-ins : ").append(total).append(System.lineSeparator());
        output.append(String.format(
                "Average rating  : %.2f / 5%n",
                manager.averageRating().orElse(0)));

        Map<Mood, Long> frequencies = manager.moodFrequency();

        output.append(System.lineSeparator())
                .append("Mood frequency:")
                .append(System.lineSeparator());

        frequencies.entrySet().stream()
                .sorted(Map.Entry.<Mood, Long>comparingByValue()
                        .reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .forEach(entry -> {
                    double percentage = entry.getValue() * 100.0 / total;
                    output.append(String.format(
                            "  %-10s %2d  (%5.1f%%)  %s%n",
                            entry.getKey().getLabel(),
                            entry.getValue(),
                            percentage,
                            "*".repeat(entry.getValue().intValue())));
                });

        manager.mostFrequentMood().ifPresent(top -> {
            long highestCount = top.getValue();

            String leaders = frequencies.entrySet().stream()
                    .filter(entry -> entry.getValue() == highestCount)
                    .map(entry -> entry.getKey().getLabel())
                    .collect(Collectors.joining(", "));

            output.append(System.lineSeparator());

            if (leaders.contains(",")) {
                output.append("Most frequent labels (tied): ").append(leaders);
            } else {
                output.append("Most frequent label: ").append(leaders);
            }

            output.append(" (")
                    .append(highestCount)
                    .append(highestCount == 1 ? " time)" : " times)")
                    .append(System.lineSeparator());
        });

        long notesCount = manager.getAllEntries().stream()
                .filter(JournalEntry::hasNote)
                .count();

        output.append("Entries with a note: ")
                .append(notesCount)
                .append(" of ")
                .append(total)
                .append(System.lineSeparator());

        LocalDate firstDate = manager.getAllEntries().get(0).getDate();
        LocalDate lastDate = manager.getAllEntries()
                .get(total - 1)
                .getDate();

        output.append("Period covered     : ")
                .append(firstDate)
                .append(" to ")
                .append(lastDate)
                .append(System.lineSeparator());

        String ratingCounts = manager.getAllEntries().stream()
                .collect(Collectors.groupingBy(
                        JournalEntry::getRating,
                        Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining(", "));

        output.append("Ratings given      : ")
                .append(ratingCounts)
                .append(System.lineSeparator());

        output.append(System.lineSeparator())
                .append(DISCLAIMER)
                .append(System.lineSeparator());

        return output.toString();
    }
}