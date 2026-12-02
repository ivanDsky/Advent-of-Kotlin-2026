package day01

import utils.*

fun main() {
    fun List<String>.solution(isMostCommon: Boolean): Long {
        val ids = this.toIntList()
        val count = ids.groupingBy { it }.eachCount()
        val best = count.toList().sortedBy { it.second * (if (isMostCommon) -1 else 1) }
        return best[0].first * best[1].first * best[2].first.toLong()
    }

    fun part1(input: List<String>): Long {
        return input.solution(true)
    }

    fun part2(input: List<String>): Long {
        return input.solution(false)
    }

    checkExamples("Day01", ::part1, ::part2)

    val input = readInput("Day01")
    part1(input).println()
    part2(input).println()
}
