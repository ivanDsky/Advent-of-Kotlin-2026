package utils

private val rangeRegex = Regex("(-?\\d+)-(-?\\d+)")

/** Parses "a-b" into a..b. */
fun String.toLongRange(): LongRange {
    val (a, b) = rangeRegex.find(this)?.destructured ?: error("Not a range: $this")
    return a.toLong()..b.toLong()
}

/** Every "a-b" in the string, e.g. "1-3,5-9". */
fun String.toLongRanges(): List<LongRange> =
    rangeRegex.findAll(this).map { it.groupValues[1].toLong()..it.groupValues[2].toLong() }.toList()

val LongRange.size: Long get() = if (isEmpty()) 0 else last - first + 1

/** Sorted, with overlapping and touching ranges merged. */
fun Iterable<LongRange>.merged(): List<LongRange> {
    val result = mutableListOf<LongRange>()
    for (r in filterNot { it.isEmpty() }.sortedBy { it.first }) {
        val last = result.lastOrNull()
        if (last != null && r.first <= last.last + 1) {
            result[result.lastIndex] = last.first..maxOf(last.last, r.last)
        } else {
            result += r
        }
    }
    return result
}
