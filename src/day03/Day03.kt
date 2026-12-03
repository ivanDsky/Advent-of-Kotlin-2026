package day03

import utils.*

fun main() {
    fun part1(input: List<String>): Long {
        val pos = input.flatMapIndexed { x, string ->
            string.mapIndexedNotNull { y, ch -> if (ch == '#') Vec2(x,y) else null }
        }.toSet()
        var ans = 0L
        for (p1 in pos)
            for (p2 in pos) {
                if (!(p1.x == p2.x && p1.y < p2.y)) continue
                val p3 = (p2 + (p2 - p1).rotate90())
                if (p3 !in pos) continue
                val p4 = (p3 + (p3 - p2).rotate90())
                if (p4 !in pos) continue
                ans++
            }
        return ans
    }

    fun part2(input: List<String>): Long {
        val pos = input.flatMapIndexed { x, string ->
            string.mapIndexedNotNull { y, ch -> if (ch == '#') Vec2(x,y) else null }
        }.toSet()
        var ans = 0L
        for (p1 in pos)
            for (p2 in pos) {
                if (!(p1.x <= p2.x && p1.y < p2.y)) continue
                val p3 = (p2 + (p2 - p1).rotate90())
                if (p3 !in pos) continue
                val p4 = (p3 + (p3 - p2).rotate90())
                if (p4 !in pos) continue
                ans++
            }
        return ans
    }

    checkExamples("Day03", ::part1, ::part2)

    val input = readInput("Day03")
    part1(input).println()
    part2(input).println()
}
