package utils

import kotlin.io.path.exists
import kotlin.io.path.readLines

/**
 * Reads expected example answers from `<name>_answers.txt` in the day's folder (lines like `part1=42`).
 * The `aoc` script fills this file from the puzzle page; edit it by hand when its guess is wrong.
 */
fun readExpectedAnswers(name: String): Map<Int, String> {
    val path = inputPath("${name}_answers")
    if (!path.exists()) return emptyMap()
    return path.readLines()
        .map { it.trim() }
        .filter { it.startsWith("part") && '=' in it }
        .associate { line ->
            val (key, value) = line.split('=', limit = 2)
            key.removePrefix("part").trim().toInt() to value.trim()
        }
}

/**
 * Compares [actual] against the expected example answer for [part].
 * Prints the result when no expected answer is known yet; throws on a mismatch.
 */
fun <T> checkExample(name: String, part: Int, actual: T): T {
    when (val expected = readExpectedAnswers(name)[part]) {
        null -> println("Part $part example: $actual (no expected answer yet)")
        actual.toString() -> println("Part $part example: $actual ✓")
        else -> error("Part $part example: expected $expected, got $actual")
    }
    return actual
}
