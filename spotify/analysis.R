# Reproducible portfolio adaptation of a team project by Ava Racanelli,
# Ivey Wang and Mary Wang. Run from spotify/ with Rscript analysis.R.
# An optional argument points to a local copy of the TidyTuesday CSV.
args <- commandArgs(trailingOnly = TRUE)
source_url <- paste0("https://raw.githubusercontent.com/rfordatascience/",
                     "tidytuesday/main/data/2020/2020-01-21/spotify_songs.csv")
path <- if (length(args)) args[1] else tempfile(fileext = ".csv")
if (!length(args)) {
  if (nzchar(Sys.which("curl"))) {
    status <- system2("curl", c("-fsSL", "--retry", "2", "-o", shQuote(path), source_url))
    if (status != 0) stop("Download failed. Pass a local CSV path to analysis.R.")
  } else {
    download.file(source_url, path, mode = "wb", quiet = TRUE)
  }
}
x <- read.csv(path, stringsAsFactors = FALSE, fileEncoding = "UTF-8",
              na.strings = c("NA", ""), comment.char = "")
if (!length(args)) unlink(path)
stopifnot(nrow(x) == 32833, ncol(x) == 23, length(unique(x$track_id)) == 28356)

# Keep playlist appearances as the original unit of analysis.
x$seconds <- x$duration_ms / 1000
x$decade <- floor(as.integer(substr(x$track_album_release_date, 1, 4)) / 10) * 10
required <- c("track_name", "track_artist", "track_album_name", "tempo")
d <- subset(x, complete.cases(x[required]) & seconds >= 90 & seconds <= 300 &
              tempo > 40 & tempo < 220)
stopifnot(nrow(d) == 29395, length(unique(d$track_id)) == 25238)
d$instrument <- cut(d$instrumentalness, breaks = c(0, .1, .5, Inf),
                    right = FALSE, labels = c("Vocal", "Mixed", "Instrumental"))
# Title keywords are only a proxy for version type.
d$version <- ifelse(grepl("remix|edit|version|ver\\.|mix|remaster",
                         d$track_name, ignore.case = TRUE), "Flagged", "Unflagged")
d$band <- factor(ifelse(d$tempo < 90, "Slow", ifelse(d$tempo <= 120,
                 "Medium", "Fast")), levels = c("Slow", "Medium", "Fast"))

save_table <- function(tab, name) {
  write.csv(tab, paste0(name, ".csv"), row.names = FALSE)
}
describe <- function(v) c(n = length(v), q1 = unname(quantile(v, .25)),
                          median = median(v), q3 = unname(quantile(v, .75)))
summarize_by <- function(v, groups) {
  res <- aggregate(v, by = groups, FUN = describe)
  data.frame(res[names(groups)], res$x)
}

# 1. Compare popularity within release decades.
save_table(summarize_by(d$track_popularity,
                        list(decade = d$decade, group = d$instrument)), "popularity")
# 2. Compare danceability distributions and fit one straight line per band.
# The one-row-per-track sensitivity check is a portfolio extension.
by_tempo <- function(dat, unit) {
  do.call(rbind, lapply(levels(dat$band), function(b) {
    s <- dat[dat$band == b, ]
    slope <- unname(coef(lm(danceability ~ tempo, data = s))[2])
    data.frame(unit = unit, band = b, t(describe(s$danceability)),
               slope_per_10_bpm = round(10 * slope, 5))
  }))
}
tempo <- rbind(by_tempo(d, "Playlist entries"),
               by_tempo(d[!duplicated(d$track_id), ], "Unique tracks"))
save_table(tempo, "tempo")
print(tempo)
# 3. Compare durations for flagged and unflagged titles.
save_table(summarize_by(d$seconds, list(version = d$version)), "duration")
# Plot median and middle half of observed scores, not uncertainty intervals.
png("tempo.png", width = 1560, height = 740, res = 160, bg = "#F6F6EF")
par(mar = c(4, 7.4, 3.6, 3.4), family = "sans", fg = "#142D37",
    col.axis = "#304D58", col.main = "#142D37", las = 1)
plot(NA, xlim = c(.38, .90), ylim = c(.35, 3.65), axes = FALSE,
     xlab = "", ylab = "", xaxs = "i")
title("Danceability by tempo", adj = 0, line = 1.6, cex.main = 1.3)
abline(v = seq(.4, .9, .1), col = "#D5DFDB")
axis(1, at = seq(.4, .9, .1), tick = FALSE)
axis(2, at = 3:1, labels = c("< 90 BPM", "90–120 BPM", "> 120 BPM"), tick = FALSE)
for (i in 1:2) {
  a <- tempo[seq(1,3) + (i-1)*3, ]
  y <- 3:1 + c(.13, -.13)[i]
  ink <- c("#00736E", "#A34A21")[i]
  segments(a$q1, y, a$q3, y, col = ink, lwd = 5)
  points(a$median, y, pch = 21, bg = ink, col = "white", cex = 1.6)
  text(a$q3 + .014, y, labels = sprintf("%.3f", a$median), adj = 0,
       cex = .84, col = ink)
}
legend("topleft", legend = unique(tempo$unit), pch = 16, horiz = TRUE,
       col = c("#00736E", "#A34A21"), bty = "n", cex = .85, inset = c(0, -.04))
mtext("Dots show medians. Lines span the 25th to 75th percentiles.", side = 1,
      line = 2.4, cex = .85, adj = 0, col = "#304D58")
invisible(dev.off())
