package FinalProject;
/*
 * CS170 Final Project - My Wellness Companion
 * ExerciseHabit.java: An exercise habit measured in minutes.
 */
public class ExerciseHabit extends Habit {
    private int[] minutes;
    private int goalMinutes;

    // Construct an exercise habit with a daily minute goal.
    public ExerciseHabit(String name, int goalMinutes) {
        super(name);
        this.goalMinutes = goalMinutes;
        minutes = new int[7];
    }

    // Save the exercise time for one day.
    public void recordMinutes(int day, int value) {

        minutes[day] = value;
    }

    // An exercise day is complete when the personal minute goal is met.
    @Override
    public boolean isCompleted(int day) {

        return minutes[day] >= goalMinutes;
    }

    // Add up exercise minutes for the days recorded so far.
    public int getTotalMinutes(int daysRecorded) {
        int total = 0;
        for (int i = 0; i < daysRecorded; i++) {
            total += minutes[i];
        }
        return total;
    }
    // Return the exercise minutes saved for one day.
    public int getMinutes(int day) {

        return minutes[day];
    }
    // Return the personal daily exercise goal.
    public int getGoalMinutes() {

        return goalMinutes;
    }
    // Carry over the streak before clearing exercise records.
    @Override
    public void startNextWeek() {
        super.startNextWeek();
        for (int i = 0; i < minutes.length; i++) {
            minutes[i] = 0;
        }
    }
}
