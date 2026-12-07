package utils

/**
 * Every word of [length] over this alphabet, repeats allowed, in lexicographic order of the alphabet:
 * `listOf(0, 1).variants(2)` → [0, 0], [0, 1], [1, 0], [1, 1]. Lazy: size^length results.
 */
fun <T> List<T>.variants(length: Int): Sequence<List<T>> = sequence {
    require(length >= 0) { "length must be >= 0, got $length" }
    if (isEmpty() && length > 0) return@sequence
    val digits = IntArray(length)
    while (true) {
        yield(digits.map { this@variants[it] })
        var i = length - 1
        while (i >= 0 && digits[i] == lastIndex) digits[i--] = 0
        if (i < 0) return@sequence
        digits[i]++
    }
}

/** `"ab".variants(2)` → "aa", "ab", "ba", "bb". */
fun String.variants(length: Int): Sequence<String> = toList().variants(length).map { it.joinToString("") }

/**
 * Every ordering of the elements, in lexicographic order of their positions: `listOf(1, 2, 3).permutations()` →
 * [1, 2, 3], [1, 3, 2], [2, 1, 3], ... Equal elements are not merged, so n! results. Lazy.
 */
fun <T> List<T>.permutations(): Sequence<List<T>> = sequence {
    val order = IntArray(size) { it }
    while (true) {
        yield(order.map { this@permutations[it] })
        var i = size - 2
        while (i >= 0 && order[i] > order[i + 1]) i--
        if (i < 0) return@sequence
        var j = size - 1
        while (order[j] < order[i]) j--
        order[i] = order[j].also { order[j] = order[i] }
        order.reverse(i + 1, size)
    }
}

/** `"abc".permutations()` → "abc", "acb", "bac", "bca", "cab", "cba". */
fun String.permutations(): Sequence<String> = toList().permutations().map { it.joinToString("") }
