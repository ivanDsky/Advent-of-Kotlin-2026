package utils

import kotlin.io.path.Path
import kotlin.io.path.exists
import kotlin.io.path.readLines
import kotlin.io.path.readText
import kotlin.time.Duration
import kotlin.time.measureTimedValue

/**
 * One run of a day's code on one input. Code outside part1/part2 (parsing, shared simulation) runs
 * every time; a part block runs only when that part is wanted for this input.
 */
class Solution internal constructor(
    /** Whole file, trailing newline trimmed. */
    val text: String,
    /** True on example inputs, for puzzles whose parameters differ (e.g. 10 steps vs 1000). */
    val isExample: Boolean,
    private val wanted: Set<Int>,
    private val report: (part: Int, result: Result<Any?>, time: Duration) -> Unit,
) {
    val input: List<String> = text.lines()

    fun part1(block: () -> Any?) = part(1, block)
    fun part2(block: () -> Any?) = part(2, block)

    private fun part(n: Int, block: () -> Any?) {
        if (n !in wanted) return
        val (result, time) = measureTimedValue { runCatching(block) }
        report(n, result, time)
    }
}

/**
 * Runs [block] on src/<name>.txt and prints both answers, then checks the examples:
 * src/<name>_test.txt for part 1 (and part 2 unless a part-2 example exists),
 * src/<name>_test2.txt for part 2, against src/<name>_test_answers.txt.
 */
fun day(name: String, block: Solution.() -> Unit) {
    val real = readNonBlank("src/$name.txt")
    if (real == null) {
        println("$name: src/$name.txt is empty, skipping the real input")
    } else {
        println("$name answers")
        runOn(real, setOf(1, 2), isExample = false, block) { part, result, time -> printAnswer(part, result, time) }
    }

    val expected = readExpectedAnswers("${name}_test")
    val example1 = readNonBlank("src/${name}_test.txt")
    val example2 = readNonBlank("src/${name}_test2.txt")
    val examples = listOfNotNull(
        example1?.let { Triple("${name}_test", it, if (example2 == null) setOf(1, 2) else setOf(1)) },
        example2?.let { Triple("${name}_test2", it, setOf(2)) },
    )
    if (examples.isEmpty()) println("No example input yet")
    for ((file, text, parts) in examples) {
        println("Example $file")
        runOn(text, parts, isExample = true, block) { part, result, time -> printCheck(part, result, time, expected[part]) }
    }
}

private fun runOn(
    text: String,
    wanted: Set<Int>,
    isExample: Boolean,
    block: Solution.() -> Unit,
    report: (Int, Result<Any?>, Duration) -> Unit,
) {
    runCatching { Solution(text, isExample, wanted, report).block() }.onFailure {
        println("  shared code failed:")
        it.printStackTrace(System.out)
    }
}

private fun printAnswer(part: Int, result: Result<Any?>, time: Duration) {
    result.fold(
        onSuccess = { println("  Part $part: $it   ($time)") },
        onFailure = { printFailure(part, it) },
    )
}

private fun printCheck(part: Int, result: Result<Any?>, time: Duration, expected: String?) {
    result.fold(
        onSuccess = { actual ->
            val verdict = when (expected) {
                null -> "(no expected answer)"
                actual.toString() -> "✓"
                else -> "✗ expected $expected"
            }
            println("  Part $part: $actual $verdict   ($time)")
        },
        onFailure = { printFailure(part, it) },
    )
}

private fun printFailure(part: Int, error: Throwable) {
    if (error is NotImplementedError) {
        println("  Part $part: not implemented")
    } else {
        println("  Part $part failed:")
        error.printStackTrace(System.out)
    }
}

private fun readNonBlank(path: String): String? {
    val p = Path(path)
    if (!p.exists()) return null
    return p.readText().trimEnd('\n', '\r').takeIf { it.isNotBlank() }
}

/** Lines like `part1=42` from src/<name>_answers.txt; the aoc script fills it from the puzzle page. */
fun readExpectedAnswers(name: String): Map<Int, String> {
    val path = Path("src/${name}_answers.txt")
    if (!path.exists()) return emptyMap()
    return path.readLines()
        .map { it.trim() }
        .filter { it.startsWith("part") && '=' in it }
        .associate { line ->
            val (key, value) = line.split('=', limit = 2)
            key.removePrefix("part").trim().toInt() to value.trim()
        }
}
