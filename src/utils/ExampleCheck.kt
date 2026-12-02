package utils

/** One example from the puzzle text with its expected answers by part. */
class Example(val input: List<String>, val answers: Map<Int, String>)

private val testHeader = Regex("=== test((?:\\s+part\\d+=\\S*)*)\\s*")
private val expectedAnswer = Regex("part(\\d+)=(\\S+)")

/**
 * Reads the examples of "Day05" from src/day05/Day05_test.txt, each under a line like `=== test part1=11 part2=33`.
 * Without such a line the whole file is one example. The `aoc` script fills the file; edit it when a guess is wrong.
 */
fun readExamples(day: String): List<Example> {
    val tests = mutableListOf(emptyMap<Int, String>() to mutableListOf<String>())
    for (line in readInput("${day}_test")) {
        val header = testHeader.matchEntire(line)
        if (header == null) {
            tests.last().second += line
        } else {
            val answers = expectedAnswer.findAll(header.value).associate { it.groupValues[1].toInt() to it.groupValues[2] }
            tests += answers to mutableListOf()
        }
    }
    return tests
        .map { (answers, lines) -> Example(lines.joinToString("\n").trim().lines(), answers) }
        .filter { it.input != listOf("") }
}

/**
 * Runs each part on every example that has an expected answer for it and prints ✓ or ✗; a mismatch never throws.
 * A part with no expected answers at all runs on every example and just prints the values.
 */
fun checkExamples(day: String, vararg parts: (List<String>) -> Any?) {
    val examples = readExamples(day).withIndex()
    parts.forEachIndexed { i, solve ->
        val part = i + 1
        val withAnswer = examples.filter { part in it.value.answers }
        for ((index, example) in withAnswer.ifEmpty { examples }) {
            val actual = solve(example.input)
            val verdict = when (val expected = example.answers[part]) {
                null -> "(no expected answer yet)"
                actual.toString() -> "✓"
                else -> "✗ (expected $expected)"
            }
            println("Part $part test ${index + 1}: $actual $verdict")
        }
    }
}
