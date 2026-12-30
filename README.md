![Mary Wang · Applied Mathematics and Statistics · Emory University](header.svg)

I study Applied Mathematics and Statistics at Emory University. As an R tutor, I help students trace errors in code and explain what a result means. I’m particularly interested in biomedical data analysis and how repeated observations shape the conclusions we draw.

[**Explore the interactive portfolio ↗**](https://marywang31828.github.io/mary-wang-portfolio/)

## Selected work

| Project | Question | Tools |
| --- | --- | --- |
| [Spotify · Tempo and danceability](spotify/) | Does counting a track once per playlist change which tempo group scores highest? | R · data cleaning · linear models |
| [My Wellness Companion](wellness/) | How should a tracker preserve a streak when the week ends or the program restarts? | Java · inheritance · file I/O |

### 01 / Measuring danceability

A song can appear on several playlists. In a team project, we studied Spotify audio features. This portfolio version checks whether giving each track equal weight changes the result. The **90–120 BPM** group still has the highest median danceability, moving from **0.716** across playlist entries to **0.713** across distinct tracks.

![Median danceability with interquartile ranges for playlist entries and unique tracks](spotify/tempo.png)

[Read the analysis](spotify/README.md) · [Original Quarto notebook (draft)](spotify/spotify-project.qmd) · [Portfolio R script](spotify/analysis.R) · [Inspect results](spotify/tempo.csv)

### 02 / Tracking a habit across weeks

My Java console application records exercise, sleep and meals, then summarizes the days entered. A week can reset without breaking a streak. In the [sample run](wellness/week.in), the last three days of week one meet the exercise target. Another qualifying day in week two takes the streak to **four**, even after restarting.

[Design and setup](wellness/README.md) · [Java source](wellness/WellnessTracker.java) · [Tests](wellness/check.sh)

---

Both projects use public or fictional examples. The Spotify report was a collaboration with Ava Racanelli and Ivey Wang. The project notes describe the later portfolio adaptations.
