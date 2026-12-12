package day12

import utils.*
import utils.get
import kotlin.collections.filter

data class Room(val label: Char, val grid: List<String>, val lastGrid: List<String>)

fun List<String>.readRoom(idx: Int, sz: Int): Room {
    val title = this[idx + 0]
    val grid = this.subList(idx + 2, idx + 2 + sz)
    val lastGrid = this.subList(idx + 3 + sz, idx + 3 + 2*sz)
    return Room(title[6], grid, lastGrid)
}

fun Vec2.toGridPos(sz: Int): Vec2 = when (this) {
    Vec2.w -> Vec2(0, sz/2)
    Vec2.e -> Vec2(sz-1, sz/2)
    Vec2.n -> Vec2(sz/2, 0)
    Vec2.s -> Vec2(sz/2, sz-1)
    else -> error("Invalid grid position")
}

fun List<String>.bfs(start: Vec2) = bfs(start) { pos ->
    DIRS4.map { pos + it }.filter { it inBounds this && this[it] == '.' }
}

data class Cell(val cost: Map<Pair<Vec2, Vec2>, Long>)

fun Room.toCell(): Cell {
    val cst = mutableMapOf<Pair<Vec2, Vec2>, Long>()
    for (fromD in DIRS4) {
        val f = fromD.toGridPos(lastGrid.size)
        val dst = lastGrid.bfs(f)
        for (toD in DIRS4) {
            val t = toD.toGridPos(lastGrid.size)
            if (f == t) continue
            val c = dst[t] ?: continue
            cst[fromD to toD] = c + 1L
        }
    }
    return Cell(cst)
}

fun List<List<Cell>>.toCell(): Cell {
    val cst = mutableMapOf<Pair<Vec2, Vec2>, Long>()
    for (fromD in DIRS4) {
        val f = fromD.toGridPos(size)
        val dst = dijkstra(f to fromD) { (pos, dir) ->
            if (pos notInBounds this) return@dijkstra emptyList()
            DIRS4.mapNotNull { ndir ->
                this[pos].cost[dir to ndir]?.let { (pos + ndir to -ndir) to it }
            }
        }
        for (toD in DIRS4) {
            val t = toD.toGridPos(size)
            if (f == t) continue
            val c = dst[(t + toD) to -toD] ?: continue
            cst[fromD to toD] = c
        }
    }
    return Cell(cst)
}

val rooms = mutableMapOf<Char, Room>()
val memo = mutableMapOf<Pair<Char, Int>, Cell>()
fun Room.solve(depth: Int): Cell {
    if (depth == 0) return toCell()
    if (label to depth in memo) return memo[label to depth]!!
    val g = rooms[label]!!.grid
    val cells = g.map { row -> row.map { rooms[it]!!.solve(depth - 1) } }
    val ans = cells.toCell()
    memo[label to depth] = ans
    return ans
}

fun main() {
    fun part1(input: List<String>): Long {
        memo.clear()
        val sz = input.drop(2).indexOfFirst { it == "" }
        var idx = 0
        while (idx < input.size) {
            val r = input.readRoom(idx,sz)
            rooms[r.label] = r
            idx += 2 * sz + 5
        }
        return rooms['T']!!.solve(9).cost[Vec2.n to Vec2.s]!! - 1
    }

    checkExamples("Day12", ::part1)

    val input = readInput("Day12")
    part1(input).println()
}
