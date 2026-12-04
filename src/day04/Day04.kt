package day04

import utils.*

fun main() {
    fun String.solve(): Int {
        for (l in 1..length) {
            var good = true
            for (i in 0 until l) {
                var ch = '?'
                for (j in i until length step l) {
                    if (this[j] == '?' || this[j] == ch) continue
                    if (ch == '?') { ch = this[j]; continue }
                    good = false
                    break
                }
            }
            if (good) return l
        }
        return -1
    }

    fun part1(input: List<String>): Long {
        return input.sumOf { it.solve() }.toLong()
    }

    fun part2(input: List<String>): Long {
        val inp = input.joinToString("")
        return inp.solve().toLong()
    }

    checkExamples("Day04", ::part1, ::part2)

    val input = readInput("Day04")
    part1(input).println()
    part2(input).println()
}
