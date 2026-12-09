package Wellness;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private final Scanner scanner = new Scanner(System.in);
    private final JournalStorage storage = new JournalStorage();

    private JournalManager manager;

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        System.out.println("Mental Wellness Check-in Journal");
        System.out.println("This journal is for self-reflection. It does not diagnose.");

        openProfile();

        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Choose an option: ");

            try {
                switch (choice) {
                    case "1":
                        addEntry();
                        break;
                    case "2":
                        showEntries(manager.getAllEntries());
                        break;
                    case "3":
                        searchEntries();
                        break;
                    case "4":
                        filterByMood();
                        break;
                    case "5":
                        showWeeklyPattern();
                        break;
                    case "6":
                        showSummary();
                        break;
                    case "7":
                        showSortedByRating();
                        break;
                    case "8":
                        deleteEntry();
                        break;
                    case "9":
                        changeProfile();
                        break;
                    case "0":
                        running = false;
                        System.out.println("Goodbye.");
                        break;
                    default:
                        System.out.println("Please choose a listed menu number.");
                }
            } catch (IOException exception) {
                System.out.println("Could not save or load the journal: "
                        + exception.getMessage());
            } catch (IllegalArgumentException exception) {
                System.out.println("Input error: " + exception.getMessage());
            }
        }

        scanner.close();
    }

    private void openProfile() {
        while (manager == null) {
            String name = readLine("Enter your profile name: ");

            try {
                if (storage.exists(name)) {
                    manager = storage.load(name);
                    System.out.println("Welcome back, "
                            + manager.getProfile().getName() + ".");
                } else {
                    manager = new JournalManager(new Userprofile(name));
                    storage.save(manager);
                    System.out.println("Profile created for "
                            + manager.getProfile().getName() + ".");
                }
            } catch (IllegalArgumentException | IOException exception) {
                System.out.println("Could not open the profile: "
                        + exception.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("Profile: " + manager.getProfile().getName());
        System.out.println("1. Add a check-in");
        System.out.println("2. View all check-ins");
        System.out.println("3. Search notes or mood names");
        System.out.println("4. Filter by mood");
        System.out.println("5. View weekly pattern");
        System.out.println("6. View and save private summary");
        System.out.println("7. Sort by rating");
        System.out.println("8. Delete a check-in");
        System.out.println("9. Switch profile");
        System.out.println("0. Exit");
    }

    private void addEntry() throws IOException {
        LocalDate date = readDate("Date (YYYY-MM-DD, blank for today): ", true);
        int rating = readRating();

        printMoods();
        Mood mood = Mood.fromInput(readLine("Choose a mood by number or name: "));
        String note = readLine("Optional note (max 500 characters): ");

        JournalEntry entry = manager.addEntry(date, rating, mood, note);
        storage.save(manager);

        System.out.println("Check-in saved: " + entry);
    }

    private int readRating() {
        while (true) {
            String input = readLine("Rating from 1 to 5: ");

            try {
                int rating = Integer.parseInt(input);
                if (rating >= 1 && rating <= 5) {
                    return rating;
                }
            } catch (NumberFormatException ignored) {
                // Show the same helpful prompt for non-number input.
            }

            System.out.println("Enter a whole number from 1 to 5.");
        }
    }

    private void printMoods() {
        System.out.println("Moods:");
        Mood[] moods = Mood.values();

        for (int i = 0; i < moods.length; i++) {
            System.out.printf("%d. %s%n", i + 1, moods[i].getLabel());
        }
    }

    private void searchEntries() {
        String keyword = readLine("Search for a word or mood: ");
        showEntries(manager.search(keyword));
    }

    private void filterByMood() {
        printMoods();
        Mood mood = Mood.fromInput(readLine("Choose a mood by number or name: "));
        showEntries(manager.filterByMood(mood));
    }

    private void showWeeklyPattern() {
        LocalDate date = readDate(
                "Enter any date in the week (blank for today): ", true);
        System.out.print(manager.weeklyPatternText(date));
    }

    private void showSummary() throws IOException {
        String summary = new SummaryGenerator(manager).generate();
        System.out.print(summary);

        String answer = readLine("Save this summary to a text file? (y/n): ");
        if (answer.equalsIgnoreCase("y")) {
            System.out.println("Saved to: "
                    + storage.saveSummary(manager.getProfile(), summary));
        }
    }

    private void showSortedByRating() {
        List<JournalEntry> sorted =
                manager.getSorted(EntryComparators.BY_RATING_DESC);
        showEntries(sorted);
    }

    private void deleteEntry() throws IOException {
        showEntries(manager.getAllEntries());

        String input = readLine("Enter the ID to delete, or blank to cancel: ");
        if (input.isBlank()) {
            System.out.println("Delete cancelled.");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(input);
        } catch (NumberFormatException exception) {
            System.out.println("Enter a valid entry ID.");
            return;
        }

        if (manager.deleteEntry(id)) {
            storage.save(manager);
            System.out.println("Entry deleted.");
        } else {
            System.out.println("No entry has that ID.");
        }
    }

    private void changeProfile() throws IOException {
        storage.save(manager);
        manager = null;
        openProfile();
    }

    private void showEntries(List<JournalEntry> entries) {
        if (entries.isEmpty()) {
            System.out.println("No matching check-ins found.");
            return;
        }

        for (JournalEntry entry : entries) {
            System.out.println(entry);
        }
    }

    private LocalDate readDate(String prompt, boolean blankMeansToday) {
        while (true) {
            String input = readLine(prompt);

            if (input.isBlank() && blankMeansToday) {
                return LocalDate.now();
            }

            try {
                LocalDate date = LocalDate.parse(input);
                if (date.isAfter(LocalDate.now())) {
                    System.out.println("Date cannot be in the future.");
                } else {
                    return date;
                }
            } catch (DateTimeParseException exception) {
                System.out.println("Use the date format YYYY-MM-DD.");
            }
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}