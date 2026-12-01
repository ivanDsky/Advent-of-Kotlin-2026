# Advent-of-Kotlin-2026

Advent of Code 2026 solutions in Kotlin.

## Daily workflow

```sh
./aoc            # today's day: waits for unlock, creates src/DayXX.kt, input, example, expected answers
./aoc 5          # a specific day (add --no-wait to skip waiting / --year 2025 for older puzzles)
./aoc run 5      # run Day05 (same as ./gradlew -q run -Pday=05)
```

All four files below are created up front, empty if a download fails. Re-running `./aoc` fills any
empty file and never overwrites a non-empty one. Downloads retry with backoff (1s → 30s, up to
10 minutes) on 404 right after unlock, 429, 5xx and network errors. Run it again after solving
part 1 to add part 2's expected example answer.

Try it on last year's puzzles: `./aoc 3 --year 2025`. That writes `src/day03/`, so delete that
folder before the real Day 3.

Each day lives in its own folder and package, so top-level names never clash between days.
Files per day (all `*.txt` are gitignored, as AoC asks not to publish inputs):

| File | Content |
|---|---|
| `src/dayXX/DayXX.kt` | solution (`package dayXX`), from the template |
| `src/dayXX/DayXX.txt` | your puzzle input (needs the session cookie) |
| `src/dayXX/DayXX_test.txt` | first example block from the puzzle text |
| `src/dayXX/DayXX_test_answers.txt` | `part1=…` / `part2=…`, guessed from the puzzle text; edit if wrong |

`readInput("Day05_test")` reads `src/day05/Day05_test.txt`. The template prints the real answers
first, then runs `checkExample("DayXX_test", part, result)`, which prints ✓ on a match, the raw
value when no answer is known, and throws on a mismatch.

Utils live in `src/utils/` (`package utils`, imported with `import utils.*`): input parsing,
Vec2/Vec3 grids and directions, ranges, union-find, BFS/Dijkstra, `parallelMap`.

## Session cookie

Copy the `session` cookie from adventofcode.com (browser dev tools → Cookies) into `.aoc-session`
(gitignored) or export `AOC_SESSION`. Set `AOC_USER_AGENT` to identify yourself to AoC if you like.
