package day02

import utils.*

fun main() {
    fun Char.next() = when (this) {
        'r' -> 'o'
        'o' -> 'y'
        'y' -> 'g'
        'g' -> 'b'
        'b' -> 'v'
        'v' -> 'r'
        else -> throw IllegalArgumentException("Illegal character $this")
    }
    fun Char.dist(char: Char): Int {
        var cnt = 1
        var current = this.next()
        while (current != char) { cnt++; current = current.next() }
        return cnt
    }

    fun part1(input: List<String>): Long {
        val inp = 'r' + input.first()
        var sum = 0L
        for (i in 0 until inp.lastIndex) {
            sum += inp[i].dist(inp[i + 1])
        }
        return sum
    }

    fun Char.rotation(): String = when (this) {
        'r' -> "oygbvr"
        'o' -> "ygbvro"
        'y' -> "gbvroy"
        'g' -> "bvroyg"
        'b' -> "vroygb"
        'v' -> "roygbv"
        else -> throw IllegalArgumentException("Illegal character $this")
    }.reversed()

    fun Char.furthest(map: Map<Char, Int>): Char? {
        for (c in rotation()) {
            if (map.getOrDefault(c, 0) > 0) return c
        }
        return null
    }

    fun part2(input: List<String>): Long {
        val inp = input.first()
        val cnt = inp.groupingBy { it }.eachCount().toMutableMap()
        println(cnt)
        var sum = 0L
        var current = 'r'
        while (true) {
            val furthest = current.furthest(cnt) ?: break
            sum += current.dist(furthest)
            current = furthest
            cnt[current] = cnt[current]!! - 1
        }
        return sum
    }

    val input = readInput("Day02")
    part1(input).println()
    part2(input).println()

    val testInput = readInput("Day02_test")
    checkExample("Day02_test", 1, part1(testInput))
    checkExample("Day02_test", 2, part2(listOf("roygbvroygbvroygbv")))
}
