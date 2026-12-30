#!/bin/sh
# Run in isolation so example check-ins never touch a user's real files.
set -eu
cd "$(dirname "$0")"
root=$(pwd)
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
javac -d "$tmp/classes" *.java
cd "$tmp"
run() { java -Duser.language=en -Duser.country=US -cp classes FinalProject.WellnessTracker; }
check() { grep -Fq "$1" "$2" || { echo "Check failed: $1" >&2; exit 1; }; }
printf '2 6 7\n' | run > empty.log
check 'No data yet for Week 1.' empty.log
check 'Complete all 7 days' empty.log
run < "$root/week.in" > sample.log
check 'Exercise: 5/7 days (71.4%)' sample.log
check 'Total exercise: 220 minutes' sample.log
check 'Average sleep: 7.1 hours' sample.log
check 'Exercise: 3 days' sample.log
check 'Exercise: 4 days' sample.log
check 'Week 1 | Exercise: 5/7' history.txt
printf '3 4 7\n' | run > resume.log
check 'Loaded Week 2 (1/7 days)' resume.log
check 'Exercise: 4 days' resume.log
check 'No weight recorded.' resume.log
printf '1 -1 29 7 Y N 3 7\n' | run > invalid.log
check 'Invalid input.' invalid.log
check 'Exercise: 0 days' invalid.log
echo 'PASS: empty week, rollover guard, weekly summary, archive, streaks, restart and input validation.'
