package day10

import utils.*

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

    lateinit var bfsApprox: List<Map<Vec2, Int>>
    fun List<Vec2>.approx(): Long = this.indices.maxOf { i ->
        bfsApprox[i][this[i]]!!.toLong()
    }

    fun Grid.solve2(): Long {
        val startPos = positions().filter { this[it] == '@' }.toList()
        val endPos = positions().filter { this[it] == 'S' }.toList()

        bfsApprox = endPos.map { pos -> bfs(pos) { p ->
            DIRS4.mapNotNull { if(this[p + it] != '#') p + it else null }
        } }

        val res = dijkstra<List<Vec2>>(startPos, target = endPos) { pos ->
            DIRS4.map { dir ->
                val npos = pos.move(this, dir)
                npos to 1 + npos.approx() - pos.approx()
            }
        }

        return res[endPos]!! + startPos.approx()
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
