package FinalProject;

/*
 * CS170 Final Project - My Wellness Companion
 * Habit.java: Superclass for tracking a daily wellness habit.
 */

public class Habit {
    private String name;
    private boolean[] completed;
    private int carryOverStreak;

    // Create a habit with seven days of records.
    public Habit(String name) {
        this.name = name;
        completed = new boolean[7];
        carryOverStreak = 0;
    }

    // Set the completion status for one day (day is an index from 0 to 6).
    public void markDay(int day, boolean done) {
        completed[day] = done;
    }

    // Return whether the habit was completed on the given day.
    public boolean isCompleted(int day) {

        return completed[day];
    }
    // Count completed days among the days recorded this week.
    public int getCompletedDays(int daysRecorded) {
        int count = 0;
        for (int i = 0; i < daysRecorded; i++) {
            if (isCompleted(i)) {
                count++;
            }
        }
        return count;
    }
    // Return this week's completion percentage, or 0 if no days were recorded.
    public double getCompletionRate(int daysRecorded) {
        if (daysRecorded == 0) {
            return 0.0;
        }
        return getCompletedDays(daysRecorded) * 100.0 / daysRecorded;
    }
    // Recursively count consecutive completed days ending at index day.
    public int countStreak(int day) {
        if (day < 0) {
            return carryOverStreak;  // Continue last week's streak.
        }
        if (!isCompleted(day)) {
            return 0;  // A missed day ends the streak.
        }
        return 1 + countStreak(day - 1);
    }
    // Return the streak through the latest day that has been recorded.
    public int getCurrentStreak(int daysRecorded) {

        return countStreak(daysRecorded - 1);
    }
    // Carry the ending streak into next week, then clear this week's marks.
    public void startNextWeek() {
        carryOverStreak = countStreak(6);
        for (int i = 0; i < completed.length; i++) {
            completed[i] = false;
        }
    }
    // Restore the streak saved in a text file.
    public void setCarryOverStreak(int streak) {

        carryOverStreak = streak;
    }
    // Return the stored previous-week streak.
    public int getCarryOverStreak() {
        return carryOverStreak;
    }
    // Return this habit's name.
    public String getName() {
        return name;
    }
}
