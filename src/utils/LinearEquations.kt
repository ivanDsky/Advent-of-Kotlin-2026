package utils

import kotlin.math.abs

/**
 * Equations `Σ coefficient·variable = value` with values of any type T (Long, Vec2, ...), given its arithmetic.
 * A variable can appear in any number of equations, in any direction, and equations may form loops.
 * [div] is only used where the result is checked to be exact. A variable whose value isn't a whole T (say the
 * midpoint of two odd coordinates) is left out of the result, but still helps find the others.
 */
class LinearEquations<K, T>(
    private val zero: T,
    private val plus: (T, T) -> T,
    private val times: (T, Long) -> T,
    private val div: (T, Long) -> T,
) {
    private val equations = mutableListOf<Pair<Map<K, Long>, T>>()

    /** Adds `Σ terms[k]·k = value`, e.g. 2·D = E + B is `add(mapOf("D" to 2, "E" to -1, "B" to -1), zero)`. */
    fun add(terms: Map<K, Long>, value: T) {
        equations += terms.filterValues { it != 0L } to value
    }

    /** Values of every variable the equations pin down. Throws when equations contradict each other. */
    fun solve(): Map<K, T> {
        val known = HashMap<K, T>()
        val byVar = HashMap<K, MutableList<Int>>()
        equations.forEachIndexed { i, (terms, _) -> terms.keys.forEach { byVar.getOrPut(it) { mutableListOf() } += i } }
        val unknownCount = IntArray(equations.size) { equations[it].first.size }
        val queue = ArrayDeque(equations.indices.filter { unknownCount[it] <= 1 })

        // Equations with a single unknown left: fast, and enough when there are no loops.
        while (queue.isNotEmpty()) {
            val (terms, value) = equations[queue.removeFirst()]
            var rest = value
            val unknown = terms.filterKeys { it !in known }.entries.singleOrNull()
            for ((name, c) in terms) if (name in known) rest = plus(rest, times(known.getValue(name), -c))
            if (unknown == null) {
                check(rest == zero) { "Contradiction in $terms = $value" }
                continue
            }
            val (name, c) = unknown
            val x = div(rest, c)
            if (times(x, c) != rest) continue // not a whole T; elimination can still use the equation
            known[name] = x
            for (j in byVar.getValue(name)) if (--unknownCount[j] <= 1) queue += j
        }
        eliminateLoops(known)
        return known
    }

    /** Gauss-Jordan without fractions on the equations that still have unknowns. */
    private fun eliminateLoops(known: MutableMap<K, T>) {
        val open = equations.filter { (terms, _) -> terms.keys.any { it !in known } }
        val vars = open.flatMap { it.first.keys }.filter { it !in known }.distinct()
        val col = vars.withIndex().associate { it.value to it.index }
        val rows = open.map { (terms, value) ->
            val coef = LongArray(vars.size)
            var rest = value
            for ((name, c) in terms) {
                val v = known[name]
                if (v == null) coef[col.getValue(name)] = c else rest = plus(rest, times(v, -c))
            }
            coef to rest
        }.toMutableList()

        var top = 0
        for (c in vars.indices) {
            val p = (top until rows.size).firstOrNull { rows[it].first[c] != 0L } ?: continue
            rows[top] = rows[p].also { rows[p] = rows[top] }
            val (pc, pv) = rows[top]
            for (r in rows.indices) {
                val (rc, rv) = rows[r]
                val f = rc[c]
                if (r == top || f == 0L) continue
                // row r = pivot·(row r) - f·(pivot row), which clears column c
                val coef = LongArray(vars.size) { j -> Math.subtractExact(Math.multiplyExact(pc[c], rc[j]), Math.multiplyExact(f, pc[j])) }
                rows[r] = reduced(coef, plus(times(rv, pc[c]), times(pv, -f)))
            }
            top++
        }
        for ((coef, value) in rows) {
            val nonZero = coef.indices.filter { coef[it] != 0L }
            if (nonZero.isEmpty()) check(value == zero) { "The equations contradict each other" }
            if (nonZero.size != 1) continue
            val c = coef[nonZero[0]]
            val x = div(value, c)
            if (times(x, c) == value) known[vars[nonZero[0]]] = x
        }
    }

    /** Divides a row by the gcd of its coefficients when the value divides exactly, so numbers stay small. */
    private fun reduced(coef: LongArray, value: T): Pair<LongArray, T> {
        val g = coef.fold(0L) { a, b -> gcd(a, abs(b)) }
        if (g <= 1) return coef to value
        val v = div(value, g)
        return if (times(v, g) == value) LongArray(coef.size) { coef[it] / g } to v else coef to value
    }

    private tailrec fun gcd(a: Long, b: Long): Long = if (b == 0L) a else gcd(b, a % b)
}
