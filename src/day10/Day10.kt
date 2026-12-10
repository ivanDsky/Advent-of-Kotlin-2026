package day10

import utils.*
import java.util.PriorityQueue

typealias Grid = MutableList<MutableList<Char>>

fun main() {
    fun Grid.solve(): Long {
        val startPos = positions().filter { this[it] == '@' }
        val endPos = positions().filter { this[it] == 'S' }
        val pos = startPos.zip(endPos) { a, b -> a to b }
        return pos.sumOf { (a, b) ->
            val dist = bfs(a) { p ->
                DIRS4.mapNotNull { if(this[p + it] != '#') p + it else null }
            }
            dist[b]!!.toLong()
        }
    }

    fun part1(input: List<String>): Long {
        val grids: MutableList<Grid> = mutableListOf(mutableListOf())
        input.forEach {
            if (it.isBlank()) grids += mutableListOf<MutableList<Char>>()
            else grids.last() += it.toMutableList()
        }

        return grids.foldRight(1L) { it, acc -> acc * it.solve() }
    }

    val dist: MutableMap<List<Vec2>, Long> = mutableMapOf()

    fun List<Vec2>.move(grid: Grid, dir: Vec2): List<Vec2> {
        val ret = mutableListOf<Vec2>()
        for(i in indices) {
            val npos = this[i] + dir
            ret += if (grid[npos] != '#') {
                npos
            } else {
                this[i]
            }
        }
        return ret
    }

    fun List<Vec2>.startDist(other: List<Vec2>): Long =
        zip(other).maxOf { (a, b) -> (a - b).manh() }

    fun Grid.solve2(): Long {
        val startPos = positions().filter { this[it] == '@' }.toList()
        val endPos = positions().filter { this[it] == 'S' }.toList()
        dist.clear()
        dist[startPos] = 0
        val queue = PriorityQueue<Pair<Long, List<Vec2>>>(compareBy { it.first })
        queue += startPos.startDist(endPos) to startPos
        while (queue.isNotEmpty()) {
            val pos = queue.poll().second
            val depth = dist.getValue(pos)
            if (pos == endPos) return depth
            for (dir in DIRS4) {
                val npos = pos.move(this, dir)
                if (depth + 1 >= (dist[npos] ?: Long.MAX_VALUE)) continue
                dist[npos] = depth + 1
                queue += depth + 1 + npos.startDist(endPos) to npos
            }
        }
        return -1L
    }

    fun part2(input: List<String>): Long {
        val grids: MutableList<Grid> = mutableListOf(mutableListOf())
        input.forEach {
            if (it.isBlank()) grids += mutableListOf<MutableList<Char>>()
            else grids.last() += it.toMutableList()
        }

        return grids.foldRight(1L) { it, acc -> acc * it.solve2() }
    }

    checkExamples("Day10", ::part1, ::part2)

    val input = readInput("Day10")
    part1(input).println()
    part2(input).println()
}
