package day02

import utils.*

fun main() {
    val pattern = "roygbv"
    fun Char.dist(to: Char): Int =
        ((pattern.indexOf(to) - pattern.indexOf(this) + pattern.length) % pattern.length)
            .let { if (it <= 0) pattern.length else it }

    fun part1(input: List<String>): Long {
        val inp = 'r' + input.first()
        return inp.zipWithNext { a, b -> a.dist(b) }.sum().toLong()
    }

    fun part2(input: List<String>): Long {
        val inp = input.first()
        val cnt = inp.groupingBy { it }.eachCount().toMutableMap()
        var sum = 0L
        var current = 'r'
        while (cnt.isNotEmpty()) {
            val furthest = cnt.keys.maxBy { current.dist(it) }
            sum += current.dist(furthest)
            current = furthest
            cnt[current] = cnt[current]!! - 1
            if (cnt[current]!! <= 0) { cnt -= current }
        }
        return sum
    }

    checkExamples("Day02", ::part1, ::part2)

    val input = readInput("Day02")
    part1(input).println()
    part2(input).println()
}
