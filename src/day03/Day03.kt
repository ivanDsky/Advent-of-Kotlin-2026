package day03

import utils.*

fun main() {
    fun part1(input: List<String>): Long {
        val pos = input.flatMapIndexed { x, string ->
            string.mapIndexedNotNull { y, ch -> if (ch == '#') Vec2(x,y) else null }
        }.toSet()
        val ans = mutableSetOf<List<Vec2>>()
        for (p1 in pos)
            for (p2 in pos) {
                if (!(p1.x == p2.x && p1.y < p2.y)) continue
                val p3 = (p2 + (p2 - p1).rotate90())
                if (p3 !in pos) continue
                val p4 = (p3 + (p3 - p2).rotate90())
                if (p4 !in pos) continue
                ans += listOf(p1, p2, p3, p4).sorted()
            }
        return ans.size.toLong()
    }

    fun part2(input: List<String>): Long {
        val pos = input.flatMapIndexed { x, string ->
            string.mapIndexedNotNull { y, ch -> if (ch == '#') Vec2(x,y) else null }
        }.toSet()
        val ans = mutableSetOf<List<Vec2>>()
        for (p1 in pos)
            for (p2 in pos) {
                if (p1 == p2) continue
                val p3 = (p2 + (p2 - p1).rotate90())
                if (p3 !in pos) continue
                val p4 = (p3 + (p3 - p2).rotate90())
                if (p4 !in pos) continue
                ans += listOf(p1, p2, p3, p4).sorted()
            }
        return ans.size.toLong()
    }

    checkExamples("Day03", ::part1, ::part2)

    val input = readInput("Day03")
    part1(input).println()
    part2(input).println()
}
