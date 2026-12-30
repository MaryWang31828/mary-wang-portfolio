# My Wellness Companion

[Portfolio](../README.md) · [Source](WellnessTracker.java) · [Example input](week.in)

A Java console application for recording habits over consecutive seven-entry weeks. Each check-in logs exercise minutes, sleep hours, a meal goal and an optional weight. The program calculates completion rates, current streaks and weekly summaries.

## What happens on day eight?

In the fictional example below, an exercise day counts at 30 minutes or more.

| Week | Day 1 | Day 2 | Day 3 | Day 4 | Day 5 | Day 6 | Day 7 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 1 · minutes | 35 | 15 | 40 | 20 | 45 | 30 | 35 |
| 2 · minutes | 30 | | | | | | |

The first week includes **220 minutes** of exercise and **5/7** completed exercise days. The final three days form a streak. Starting week two clears the daily records and carries forward the streak. The next 30-minute entry extends it to **four days**. A 29-minute entry would reset it to zero.

## Design

- [Habit.java](Habit.java) computes rates using recorded days as the denominator. Its recursive streak count stops at a missed day or returns the previous week’s carried value.
- [ExerciseHabit.java](ExerciseHabit.java) overrides the completion rule to compare minutes with a goal. It preserves the streak before clearing the minutes array.
- [WellnessTracker.java](WellnessTracker.java) validates input, generates reports and restores progress from local files.

## Run

From the repository root with a JDK installed (tested with OpenJDK 21), run these commands in a terminal.

    cd wellness
    javac -d build *.java
    java -Duser.language=en -Duser.country=US -cp build FinalProject.WellnessTracker

Choose 1 to check in, 2 for a report, 3 for streaks, 4 for weight change, 5 for previous weeks, 6 to advance after seven entries and 7 to save and exit.

## Test

From the repository root on macOS or Linux, run `sh wellness/check.sh`. The [test script](check.sh) compiles in a temporary folder and checks empty state, invalid input, weekly rollover, report totals, saved history, cross-week streaks and recovery after restarting. It leaves existing check-ins untouched.

## Scope

This CS 170 course project uses sequential entries rather than calendar dates. The personal thresholds are examples. It does not make clinical predictions. The app stores local, unencrypted text files (wellness.txt and history.txt). Use fictional data for demos and keep these files off GitHub.

The three source files are preserved from Mary Wang’s coursework. Development involved AI assistance. The automated test and web illustration were added for the portfolio.
