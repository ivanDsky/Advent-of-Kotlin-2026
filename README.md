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

Try it on last year's puzzles: `./aoc 3 --year 2025`. That writes `src/Day03*`, so delete those
files before the real Day 3.

Files per day (all `*.txt` are gitignored, as AoC asks not to publish inputs):

| File | Content |
|---|---|
| `src/DayXX.kt` | solution, `package dayXX` so top-level names never clash between days |
| `src/DayXX.txt` | your puzzle input (needs the session cookie) |
| `src/DayXX_test.txt` | first example block from the puzzle text |
| `src/DayXX_test2.txt` | empty; paste part 2's example here when it differs from part 1's |
| `src/DayXX_test_answers.txt` | `part1=…` / `part2=…`, guessed from the puzzle text; edit if wrong |

## Solution shape

```kotlin
package day07

import utils.*

fun main() = day("Day07") {
    val grid = input              // shared parsing / simulation runs once per input
    part1 { ... }                 // each part is lazy: only run when wanted
    part2 { ... }
}
```

`day()` prints the real answers first (with timings), then runs the examples and marks each
part ✓ / ✗ against the answers file. `DayXX_test.txt` checks part 1 (and part 2 unless
`DayXX_test2.txt` has content, which then checks part 2). `isExample` is there for puzzles whose
parameters differ between example and real input. `TODO()` parts print "not implemented"; a crash
in one part doesn't stop the other.

Utils live in `src/utils/` (`package utils`): input parsing, Vec2/Vec3 grids and directions,
ranges, union-find, BFS/Dijkstra, `parallelMap`.

## Session cookie

Copy the `session` cookie from adventofcode.com (browser dev tools → Cookies) into `.aoc-session`
(gitignored) or export `AOC_SESSION`. Set `AOC_USER_AGENT` to identify yourself to AoC if you like.
