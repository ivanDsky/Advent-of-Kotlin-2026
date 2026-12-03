package day03

import utils.*

fun main() {
    fun part1(input: List<String>): Long {
        val pos = input.flatMapIndexed { x, string -> string.mapIndexed { y, ch -> if (ch == '#') Vec2(x,y) else null } }
            .filterNotNull()
            .sortedBy { it.y }
            .sortedBy { it.x }
        var sum = 0L
        for (p1 in pos)
            for (p2 in pos)
                if (p1.x == p2.x && p1.y < p2.y)
                for (p3 in pos)
                    if (p1.y == p3.y && p1.x < p3.x && (p2.y - p1.y == p3.x - p2.x))
                    for (p4 in pos) {
                        if (p2.y == p4.y && p3.x == p4.x)
                            sum++
                    }
        return sum
    }

    fun part2(input: List<String>): Long {
        val pos = input.flatMapIndexed { x, string -> string.mapIndexed { y, ch -> if (ch == '#') Vec2(x,y) else null } }
            .filterNotNull()
            .sortedBy { it.y }
            .sortedBy { it.x }
        val ans = mutableSetOf<List<Vec2>>()
        for (p1 in pos)
            for (p2 in pos) {
                if (p1 == p2) continue
                val p3 = (p2 + Vec2((p2 - p1).y, -(p2 - p1).x))
                if (!pos.contains(p3)) continue
                val p4 = (p3 + Vec2((p3 - p2).y, -(p3 - p2).x))
                if (!pos.contains(p4)) continue
                ans+= listOf(p1, p2, p3, p4).sortedBy { it.x }.sortedBy { it.y }
            }
        return ans.size.toLong()
    }

    checkExamples("Day03", ::part1, ::part2)

    val input = readInput("Day03")
    part1(input).println()
    part2(input).println()
}
