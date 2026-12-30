/*
 * CS170 Final Project - My Wellness Companion (Track 1)
 * wellness.txt = current week; history.txt = completed week summaries.
 * Days are entered in order (Day 1 to Day 7), not by calendar date.
 */
package FinalProject;

import java.util.Scanner;
import java.io.File;
import java.io.PrintWriter;
import java.io.FileWriter;
import java.io.IOException;

public class WellnessTracker {
    private int currentWeek = 1;
    private int daysRecorded = 0;
    private double[] sleepHours = new double[7];
    private double[] weights = new double[7];
    private boolean[] weightRecorded = new boolean[7];
    private double firstWeight = -1.0;
    private double latestWeight = -1.0;
    private int weightCount = 0;
    private ExerciseHabit exercise = new ExerciseHabit("Exercise", 30);
    private Habit sleep = new Habit("Sleep Routine");
    private Habit meals = new Habit("Healthy Meals");
    private Habit[] habits = {exercise, sleep, meals};
    // GENERAL: Start the program, restore saved data, and show the menu.
    public static void main(String[] args) {
        WellnessTracker tracker = new WellnessTracker();
        tracker.loadData();
        tracker.run();
    }
    // GENERAL (Tasks 1-7): Run the menu; Task 7 saves the data and exits.
    public void run() {
        Scanner input = new Scanner(System.in);
        boolean running = true;
        while (running) {
            showMenu();
            int choice = readInt(input, "Choose 1-7: ", 1, 7);
            if (choice == 1) {
                recordDay(input);
            } else if (choice == 2) {
                showWeeklyReport();
            } else if (choice == 3) {
                showStreaks();
            } else if (choice == 4) {
                showWeightTrend();
            } else if (choice == 5) {
                viewHistory();
            } else if (choice == 6) {
                startNextWeek();
            } else {
                // TASK 7 - Save and Exit: Save the latest data, then stop.
                saveData();
                running = false;
            }
        }
        input.close();
    }
    // GENERAL (Tasks 1-7): Display the seven available menu tasks.
    public void showMenu() {
        System.out.println("\n===== MY WELLNESS COMPANION =====");
        System.out.println("Week " + currentWeek + " | Days recorded: " + daysRecorded + "/7");
        System.out.println("1. Daily Check-in");
        System.out.println("2. Weekly Progress Report");
        System.out.println("3. Habit Streaks");
        System.out.println("4. Weight Trend");
        System.out.println("5. Previous Weeks");
        System.out.println("6. Start Next Week (after Day 7)");
        System.out.println("7. Save and Exit");
    }
    // GENERAL INPUT HELPER (Tasks 1-7): Read an integer in range; retry invalid input.
    public int readInt(Scanner input, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (input.hasNextInt()) {
                int value = input.nextInt();
                if (value >= min && value <= max) {
                    return value;
                }
            } else {
                input.next(); // Discard a non-integer token.
            }
            System.out.println("Invalid input. Enter a number from " + min + " to " + max + ".");
        }
    }
    // GENERAL INPUT HELPER (Task 1): Read a decimal in range; retry invalid input.
    public double readDouble(Scanner input, String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            if (input.hasNextDouble()) {
                double value = input.nextDouble();
                if (value >= min && value <= max) {
                    return value;
                }
            } else {
                input.next(); // Discard a non-number token.
            }
            System.out.println("Invalid input. Enter a value from " + min + " to " + max + ".");
        }
    }
    // GENERAL INPUT HELPER (Task 1): Read a Y/N answer; Y means true.
    public boolean readYesNo(Scanner input, String prompt) {
        while (true) {
            System.out.print(prompt);
            String answer = input.next();
            if (answer.equalsIgnoreCase("Y")) {
                return true;
            }
            if (answer.equalsIgnoreCase("N")) {
                return false;
            }
            System.out.println("Please enter Y or N.");
        }
    }
    // TASK 1 - Daily Check-in: Record today's habits and optional weight; save the data.
    public void recordDay(Scanner input) {
        if (daysRecorded == 7) {
            System.out.println("This week is full. Choose 6 to start next week.");
            return;
        }
        int day = daysRecorded;
        System.out.println("\n--- Week " + currentWeek + ", Day " + (day + 1) + " ---");
        int minutes = readInt(input, "Exercise minutes (0-1440): ", 0, 1440);
        double hours = readDouble(input, "Sleep hours (0-24): ", 0.0, 24.0);
        boolean healthyMeals = readYesNo(input, "Healthy meal habit completed? (Y/N): ");
        boolean addWeight = readYesNo(input, "Record weight today? (Y/N): ");
        double newWeight = -1.0;
        if (addWeight) {
            newWeight = readDouble(input, "Weight in kg (1-500): ", 1.0, 500.0);
        }
        exercise.recordMinutes(day, minutes);
        sleepHours[day] = hours;
        sleep.markDay(day, hours >= 7.0); // Example personal sleep target.
        meals.markDay(day, healthyMeals);
        if (addWeight) {
            weights[day] = newWeight;
            weightRecorded[day] = true;
            if (weightCount == 0) {
                firstWeight = newWeight;
            }
            latestWeight = newWeight;
            weightCount++;
        }
        daysRecorded++;
        System.out.println("Check-in saved in memory for Day " + daysRecorded + ".");
        System.out.println("Exercise completed: " + exercise.isCompleted(day));
        System.out.println("Sleep completed: " + sleep.isCompleted(day));
        System.out.println("Healthy meals completed: " + meals.isCompleted(day));
        saveData();
    }
    // TASK 2 - Weekly Progress Report: Show completion rates, exercise, sleep, and feedback.
    public void showWeeklyReport() {
        if (daysRecorded == 0) {
            System.out.println("No data yet for Week " + currentWeek + ".");
            return;
        }
        System.out.println("\n--- WEEK " + currentWeek + " REPORT ---");
        int best = 0;
        int focus = 0;
        for (int i = 0; i < habits.length; i++) {
            Habit h = habits[i];
            System.out.printf("%s: %d/%d days (%.1f%%)%n", h.getName(),
                    h.getCompletedDays(daysRecorded), daysRecorded,
                    h.getCompletionRate(daysRecorded));
            if (h.getCompletionRate(daysRecorded) > habits[best].getCompletionRate(daysRecorded)) {
                best = i;
            }
            if (h.getCompletionRate(daysRecorded) < habits[focus].getCompletionRate(daysRecorded)) {
                focus = i;
            }
        }
        double totalSleep = 0.0;
        for (int i = 0; i < daysRecorded; i++) {
            totalSleep += sleepHours[i];
        }
        System.out.println("Total exercise: " + exercise.getTotalMinutes(daysRecorded) + " minutes");
        System.out.printf("Average sleep: %.1f hours%n", totalSleep / daysRecorded);
        if (habits[best].getCompletionRate(daysRecorded) ==
                habits[focus].getCompletionRate(daysRecorded)) {
            System.out.println("All three habits have the same completion rate.");
        } else {
            System.out.println("Most consistent: " + habits[best].getName());
            System.out.println("Habit to focus on: " + habits[focus].getName());
        }
    }
    // TASK 3 - Habit Streaks: Display current streaks, including days from previous weeks.
    public void showStreaks() {
        System.out.println("\n--- HABIT STREAKS ---");
        System.out.println("(Based on the latest recorded day; records are entered in order.)");
        for (int i = 0; i < habits.length; i++) {
            System.out.println(habits[i].getName() + ": " +
                    habits[i].getCurrentStreak(daysRecorded) + " days");
        }
    }
    // TASK 4 - Weight Trend: Compare the first and latest optional weight records.
    public void showWeightTrend() {
        System.out.println("\n--- WEIGHT TREND ---");
        if (weightCount == 0) {
            System.out.println("No weight recorded. This feature is optional.");
        } else if (weightCount == 1) {
            System.out.printf("One reading: %.1f kg. Add another to see a change.%n", latestWeight);
        } else {
            System.out.printf("First: %.1f kg | Latest: %.1f kg%n", firstWeight, latestWeight);
            System.out.printf("Change: %+.1f kg%n", latestWeight - firstWeight);
            System.out.println("Short-term measurements can fluctuate.");
        }
    }
    // TASK 6 (supports Task 5): Append a week to history.txt; return whether it was saved.
    public boolean archiveWeek() {
        try {
            PrintWriter out = new PrintWriter(new FileWriter("history.txt", true));
            out.print("Week " + currentWeek);
            for (int i = 0; i < habits.length; i++) {
                out.print(" | " + habits[i].getName() + ": " +
                        habits[i].getCompletedDays(7) + "/7");
            }
            double totalSleep = 0.0;
            for (int i = 0; i < 7; i++) {
                totalSleep += sleepHours[i];
            }
            out.printf(" | Exercise minutes: %d | Avg sleep: %.1f hours%n",
                    exercise.getTotalMinutes(7), totalSleep / 7);
            out.close();
            // Stop week rollover if PrintWriter reports a writing error.
            if (out.checkError()) {
                System.out.println("Could not save weekly history.");
                return false;
            }
            return true;
        } catch (IOException e) {
            System.out.println("Could not save weekly history: " + e.getMessage());
            return false;
        }
    }
    // TASK 6 - Start Next Week: Archive 7 days, carry over streaks, and reset the week.
    public void startNextWeek() {
        if (daysRecorded < 7) {
            System.out.println("Complete all 7 days before starting another week.");
            return;
        }
        if (!archiveWeek()) {
            return; // Keep current week if the archive fails.
        }
        exercise.startNextWeek();
        sleep.startNextWeek();
        meals.startNextWeek();
        sleepHours = new double[7];
        weights = new double[7];
        weightRecorded = new boolean[7];
        currentWeek++;
        daysRecorded = 0;
        System.out.println("Welcome to Week " + currentWeek + "!");
        saveData();
    }
    // TASK 5 - Previous Weeks: Use Scanner to print saved summaries from history.txt.
    public void viewHistory() {
        File file = new File("history.txt");
        if (!file.exists()) {
            System.out.println("No previous weeks saved yet.");
            return;
        }
        try {
            Scanner reader = new Scanner(file);
            System.out.println("\n--- PREVIOUS WEEKS ---");
            while (reader.hasNextLine()) {
                System.out.println(reader.nextLine());
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Could not read history: " + e.getMessage());
        }
    }
    // GENERAL FILE OUTPUT (Tasks 1, 6, 7): Save current week and streaks to wellness.txt.
    public void saveData() {
        try {
            PrintWriter out = new PrintWriter("wellness.txt");
            out.println(currentWeek + " " + daysRecorded + " " + exercise.getGoalMinutes()
                    + " " + exercise.getCarryOverStreak() + " " + sleep.getCarryOverStreak()
                    + " " + meals.getCarryOverStreak() + " " + weightCount
                    + " " + firstWeight + " " + latestWeight);
            for (int i = 0; i < daysRecorded; i++) {
                out.println(exercise.getMinutes(i) + " " + sleepHours[i] + " "
                        + (meals.isCompleted(i) ? 1 : 0) + " "
                        + (weightRecorded[i] ? weights[i] : -1.0));
            }
            out.close(); // Finish writing the text file.
            System.out.println("Progress saved to wellness.txt.");
        } catch (IOException e) {
            System.out.println("Could not save progress: " + e.getMessage());
        }
    }
    public void loadData() {
        File file = new File("wellness.txt");
        if (!file.exists()) {
            System.out.println("No save found. Starting Week 1.");
            return;
        }
        try {
            Scanner reader = new Scanner(file);
            int week = reader.nextInt();
            int days = reader.nextInt();
            int goal = reader.nextInt();
            int exerciseCarry = reader.nextInt();
            int sleepCarry = reader.nextInt();
            int mealsCarry = reader.nextInt();
            int oldWeightCount = reader.nextInt();
            double oldFirstWeight = reader.nextDouble();
            double oldLatestWeight = reader.nextDouble();
            if (week < 1 || days < 0 || days > 7 || goal < 1 ||
                    exerciseCarry < 0 || sleepCarry < 0 || mealsCarry < 0 ||
                    oldWeightCount < 0) {
                reader.close();
                System.out.println("Save file has invalid values. Starting fresh.");
                return;
            }
            ExerciseHabit newExercise = new ExerciseHabit("Exercise", goal);
            Habit newSleep = new Habit("Sleep Routine");
            Habit newMeals = new Habit("Healthy Meals");
            newExercise.setCarryOverStreak(exerciseCarry);
            newSleep.setCarryOverStreak(sleepCarry);
            newMeals.setCarryOverStreak(mealsCarry);
            double[] newHours = new double[7];
            double[] newWeights = new double[7];
            boolean[] newWeightRecorded = new boolean[7];
            for (int i = 0; i < days; i++) {
                int exerciseMinutes = reader.nextInt();
                double hours = reader.nextDouble();
                int mealDone = reader.nextInt();
                double weight = reader.nextDouble();
                if (exerciseMinutes < 0 || exerciseMinutes > 1440 ||
                        !(hours >= 0.0 && hours <= 24.0) ||
                        (mealDone != 0 && mealDone != 1) ||
                        !(weight == -1.0 || (weight >= 1.0 && weight <= 500.0))) {
                    reader.close();
                    System.out.println("Save file has invalid records. Starting fresh.");
                    return;
                }
                newExercise.recordMinutes(i, exerciseMinutes);
                newHours[i] = hours;
                newSleep.markDay(i, hours >= 7.0);
                newMeals.markDay(i, mealDone == 1);
                if (weight != -1.0) {
                    newWeights[i] = weight;
                    newWeightRecorded[i] = true;
                }
            }
            reader.close();
            currentWeek = week;
            daysRecorded = days;
            exercise = newExercise;
            sleep = newSleep;
            meals = newMeals;
            habits = new Habit[]{exercise, sleep, meals};
            sleepHours = newHours;
            weights = newWeights;
            weightRecorded = newWeightRecorded;
            weightCount = oldWeightCount;
            firstWeight = oldFirstWeight;
            latestWeight = oldLatestWeight;
            System.out.println("Loaded Week " + currentWeek + " (" + daysRecorded + "/7 days).");
        } catch (Exception e) {
            // A missing number or damaged save file should not crash the program.
            System.out.println("Save file could not be read. Starting fresh.");
        }
    }
}
