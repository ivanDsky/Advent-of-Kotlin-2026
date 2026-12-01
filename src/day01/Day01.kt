package day01

import utils.*

fun main() {
    fun List<String>.solution(isMostCommon: Boolean): Long {
        val ids = this.toIntList()
        val count = mutableMapOf<Int, Int>()
        ids.forEach { id -> count[id] = count.getOrDefault(id, 0) + 1 }
        val best = count.toList().sortedBy { it.second * (if (isMostCommon) -1 else 1) }
        return best[0].first * best[1].first * best[2].first.toLong()
    }

    fun part1(input: List<String>): Long {
        return input.solution(true)
    }

    fun part2(input: List<String>): Long {
        return input.solution(false)
    }

    val testInput = readInput("Day01_test")
    checkExample("Day01_test", 1, part1(testInput))
    checkExample("Day01_test", 2, part2(testInput))

    val input = readInput("Day01")
    part1(input).println()
    part2(input).println()
}
