package day08

import utils.*
import kotlin.math.sqrt

fun main() {
    fun extend(a: String, st: Int, len: Int): String = a.substring(st, st + len).reversed()

    fun part1(input: List<String>): String {
        var seed = input[0].removePrefix("Seed: ")
        var passstart = input[1].removePrefix("Password start: ").toInt()
        var passlength = input[2].removePrefix("Password length: ").toInt()

        var pos = 0
        var size = 1
        while (seed.length < passstart + passlength) {
            seed += extend(seed, pos, size)
            pos++
            size++
        }

        println(seed)

        return seed.substring(passstart - 1, passstart + passlength - 1)
    }

    // 1 + 2 + 3 + .. n = n * (n + 1) / 2
    // C*2 = x^2 + x
    // x^2 + x - 2c = 0
    // x = +-sqrt(1+8c)/2

    // 1 3 6 10 15

    fun Long.getVal(): Long {
        val x = sqrt(2*this.toDouble()).toLong()
        for (i in 0..1) {
            val nx = x + i
            if (nx * (nx + 1) > 2*this) return nx
        }
        error("Should not happen")
    }

    fun String.atPos(pos: Long): Char {
        if (pos in this.indices) return this[pos.toInt()]
        val nPos = pos - this.length
        val x = nPos.getVal()
        val y = nPos - ((x - 1) * x / 2)
        val z = x - y - 1
        return this.atPos(x - 1 + z)
    }

    fun solve(seed: String, start: Long, len: Int) = (0..<len)
        .map { seed.atPos(start + it - 1) }
        .joinToString("")

    fun part2(input: List<String>): String {
        val seed = input[0].removePrefix("Seed: ")
        val passstart = input[1].removePrefix("Password start: ").toLong()
        val passlength = input[2].removePrefix("Password length: ").toInt()

        return solve(seed, passstart + 100_000_000_000_000, passlength)
    }

    fun p1Fast(input: List<String>): String {
        val seed = input[0].removePrefix("Seed: ")
        val passstart = input[1].removePrefix("Password start: ").toLong()
        val passlength = input[2].removePrefix("Password length: ").toInt()

        return solve(seed, passstart, passlength)
    }

    checkExamples("Day08", ::p1Fast, ::part2)

    val input = readInput("Day08")
    p1Fast(input).println()
    part2(input).println()
}
