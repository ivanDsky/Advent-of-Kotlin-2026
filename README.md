# Advent-of-Kotlin-2026

Advent of Code 2026 solutions in Kotlin.

## Daily workflow

```sh
./aoc            # today's day: waits for unlock, creates src/dayXX/ with template, input, examples, answers
./aoc 5          # a specific day (add --no-wait to skip waiting / --year 2025 for older puzzles)
./aoc run 5      # run Day05 (same as ./gradlew -q run -Pday=05)
./aoc leaderboard     # private leaderboard for every day and part, with your positions (alias: lb)
./aoc leaderboard 3   # only day 3; --top 20 for more rows, --year 2025 for older events
```

All three files below are created up front, empty if a download fails. Re-running `./aoc` fills any
empty file, keeps your code, input and tests, and only adds missing examples and answers. Downloads retry with backoff (1s → 30s, up to
10 minutes) on 404 right after unlock, 429, 5xx and network errors. Run it again after solving
part 1 to add part 2's examples and expected answers.

Try it on last year's puzzles: `./aoc 3 --year 2025`. That writes `src/day03/`, so delete that
folder before the real Day 3.

Each day lives in its own folder and package, so top-level names never clash between days.
Files per day (all `*.txt` are gitignored, as AoC asks not to publish inputs):

| File | Content |
|---|---|
| `src/dayXX/DayXX.kt` | solution (`package dayXX`), from the template |
| `src/dayXX/DayXX.txt` | your puzzle input (needs the session cookie) |
| `src/dayXX/DayXX_test.txt` | all examples with their expected answers, guessed from the puzzle text |

Each example sits under a separator line with its answers:

```
=== test part1=11
roygbv

=== test part1=35 part2=103
vvvvvv
```

In the template,
`checkExamples("DayXX", ::part1, ::part2)` first runs every example and prints ✓ or ✗ (a mismatch
never throws), then the real answers are printed:

- A part runs only on examples with an answer for it. If no example has one, it runs on all of them
  and prints the values.
- To add an example, add a `=== test` line and the input below it. A file without any `=== test` line
  is one example without answers.
- If a part takes extra parameters, pass a lambda: `checkExamples("Day08", { part1(it, 10) }, ::part2)`.

Which blocks are examples is a guess: illustrations can slip in and examples can be missed, so
glance at the file. When part 2 reuses several earlier examples, the script can't match the answers and
leaves them for you to add.

Utils live in `src/utils/` (`package utils`, imported with `import utils.*`): input parsing,
Vec2/Vec3 grids and directions, ranges, union-find, BFS/Dijkstra, `parallelMap`, `variants(length)` and `permutations()`.

## Leaderboard

Put `<leaderboard id> <your user id>` in `.aoc-leaderboard` (gitignored) or export `AOC_LEADERBOARD`.
The leaderboard id is the number in its URL; your user id is shown as `(anonymous user #…)` in AoC's
settings. Your rows are marked with `>`. It needs the session cookie, and the download is cached for
15 minutes in `.aoc-cache/`, as AoC asks. Times are counted from the puzzle's unlock.

## Session cookie

Copy the `session` cookie from adventofcode.com (browser dev tools → Cookies) into `.aoc-session`
(gitignored) or export `AOC_SESSION`. Set `AOC_USER_AGENT` to identify yourself to AoC if you like.
