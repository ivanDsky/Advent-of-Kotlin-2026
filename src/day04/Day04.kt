package day04

import utils.*

fun main() {
    fun String.isUniqueCharacter(start: Int, step: Int): Boolean {
        val chars = (start..<length step step).map { this[it] }.toSet() - '?'
        return chars.size <= 1
    }

    fun String.solve(len: Int) = (0..<len).all { this.isUniqueCharacter(it, len) }

    fun String.solve() = (1..length).first { this.solve(it) }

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
