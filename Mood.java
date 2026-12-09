
package Wellness;

public enum Mood {
    HAPPY("Happy"),
    CALM("Calm"),
    GRATEFUL("Grateful"),
    ENERGETIC("Energetic"),
    NEUTRAL("Neutral"),
    TIRED("Tired"),
    ANXIOUS("Anxious"),
    STRESSED("Stressed"),
    SAD("Sad"),
    ANGRY("Angry");

    private final String label;

    Mood(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static Mood fromInput(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("Please enter a mood.");
        }

        String value = input.trim();

        try {
            int number = Integer.parseInt(value);
            Mood[] moods = values();

            if (number >= 1 && number <= moods.length) {
                return moods[number - 1];
            }

            throw new IllegalArgumentException(
                    "Mood number must be between 1 and " + moods.length + ".");
        } catch (NumberFormatException ignored) {
            // Treat the input as a mood name below.
        }

        for (Mood mood : values()) {
            if (mood.label.equalsIgnoreCase(value)
                    || mood.name().equalsIgnoreCase(value)) {
                return mood;
            }
        }

        throw new IllegalArgumentException(
                "Unknown mood. Enter a mood number or one of the listed names.");
    }
}