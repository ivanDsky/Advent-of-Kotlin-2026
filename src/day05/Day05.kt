package day05

import utils.*
import java.util.ArrayDeque

fun main() {
    fun String.applyOp(op: String): String {
        when {
            op.toLongOrNull() != null -> return this + op
            op.first() == '*' -> return (this.toLong() * op.drop(1).toLong()).toString()
            op.first() == '/' -> return (this.toLong() / op.drop(1).toLong()).toString()
            op.contains("->") -> {
                val (a,b) = op.split("->")
                return this.replace(a,b)
            }
            op == "oct" -> return this.toLong().toString(8)
            op == "bksp" -> return this.dropLast(1).let { it.ifEmpty { "0" } }
            else -> error("Invalid op $op")
        }
    }

    fun List<String>.allComb(depth: Int): List<List<String>> {
        if (depth == 1) return this.map { listOf(it) }
        val res = mutableListOf<List<String>>()
        val prev = allComb(depth - 1)
        for (line in this) {
            for (c in prev) {
                res += (c + line)
            }
        }
        return res
    }

    fun part1(input: List<String>): Long {
        val buttons = input.first().split(" ").map { it.dropLast(1).drop(1) }
        return buttons.allComb(3).map {
            var curr = "0"
            for (op in it) {
                curr = curr.applyOp(op)
            }
            curr.toLong()
        }.distinct().sum()
    }

    fun part2(input: List<String>): Long {
        val buttons = input.first().split(" ").map { it.dropLast(1).drop(1) }
        val ans = bfs(0) { curr ->
            val neighbours = mutableSetOf<Int>()
            for (button in buttons) {
                val next = curr.toString().applyOp(button).toInt()
                if (next in 0..9999) neighbours += next
            }
            neighbours

        }
        return ans.keys.sum().toLong()
    }

    checkExamples("Day05", ::part1, ::part2)

    val input = readInput("Day05")
    part1(input).println()
    part2(input).println()
}
