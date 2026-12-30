# Spotify · Tempo and danceability

[Portfolio](../README.md) · [Complete team notebook · Quarto](spotify-project.qmd) · [Portfolio R script](analysis.R) · [Tempo summaries](tempo.csv)

**Does the pattern change if a track appears on several playlists?** The middle tempo group has the highest median danceability in both comparisons. The difference between weighting schemes is small relative to the spread within each group.

![Danceability by tempo and observation unit](tempo.png)

| Tempo | Playlist entries | Median | Distinct tracks | Median |
| --- | ---: | ---: | ---: | ---: |
| Below 90 BPM | 3,305 | 0.630 | 2,924 | 0.630 |
| 90–120 BPM | 10,582 | 0.716 | 8,946 | 0.713 |
| Above 120 BPM | 15,508 | 0.648 | 13,368 | 0.646 |

## Data decisions

The [TidyTuesday Spotify snapshot](https://github.com/rfordatascience/tidytuesday/tree/main/data/2020/2020-01-21) contains 32,833 playlist entries and 28,356 track IDs. We retained durations of 90–300 seconds inclusive, tempos strictly between 40 and 220 BPM, and nonmissing track, artist and album names. A release year is sufficient to assign a decade.

The filtered sample has **29,395 entries**. Keeping the first retained appearance of each track ID leaves **25,238 tracks**. Different releases of the same recording can have different IDs. Playlist selection and duration filters limit generalization. These comparisons cannot establish a causal effect of changing tempo.

## Three questions from the course project

1. **Popularity and instrumentalness.** Among 2010s releases, median popularity was 49 in the low-instrumentalness group and 38 in both other groups. [Decade summaries](popularity.csv)
2. **Tempo and danceability.** Among playlist entries, the fitted slope per 10 BPM was +0.047 below 90 BPM, −0.007 in the middle group and −0.021 above 120 BPM. Each line was fitted separately. [Tempo summaries](tempo.csv)
3. **Track duration.** Titles flagged by terms such as “remix” or “edit” had a median duration of 214.96 seconds, compared with 210.04 seconds for unflagged titles. Keywords can misclassify tracks. The analysis does not pair remixes with originals. [Duration summaries](duration.csv)

## Team report in Quarto

The [complete notebook](spotify-project.qmd) combines the team's original R code with the findings from its April 2026 PDF. This portfolio edition includes the 15 data dictionary entries from the report, clearer plot labels, descriptive statistics and notes on interpretation. No Excel workbook is needed.

To render the report, install Quarto and R. Run this once in R to install the packages.

```r
install.packages(c("knitr", "rmarkdown", "dplyr", "tidyr", "stringr",
                   "ggplot2", "skimr", "readr", "tibble"))
```

From the `spotify` directory, run `quarto render spotify-project.qmd --to html`. For a PDF, install a LaTeX distribution such as TinyTeX and run `quarto render spotify-project.qmd --to pdf`. The notebook uses a local `spotify_songs.csv` if available and downloads the TidyTuesday data otherwise.

## Reproduce the portfolio analysis

From the repository root using R 4.5 or a compatible installation with PNG support, run the following commands. No extra packages are required.

    cd spotify
    Rscript analysis.R

The script downloads public metadata and writes a PNG and three CSV files in the current directory. To work offline, supply a local copy with `Rscript analysis.R /path/to/spotify_songs.csv`. Input checks flag changes to the expected sample sizes.

## Credits

*Understanding Components of Music in spotify_songs* was a 2026 team project by Ava Racanelli, Ivey Wang and Mary Wang using tidyverse and ggplot2. This portfolio edition reconstructs the analysis in base R. The sensitivity check, chart and summary tables are additions prepared with AI assistance.
