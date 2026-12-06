package day06

import utils.*

fun main() {
    val N = 10000
    fun part1(input: List<String>): Long {
        val g = MutableList(N) { mutableSetOf<Int>() }
        input.forEach { line ->
            val (xx, yy) = line.split("-")
            val x = xx.toInt()
            val y = yy.split(",").map { it.toInt() }
            g[x].addAll(y)
            for (i in y) {
                g[i] += x
            }
        }

        var best = 0
        var start = 0
        var bestPath = mutableListOf<Map<Int,Int>>()

        for (x in g.indices) {
            val path = bfs(x, g::get)
            val mx = path.maxBy { it.value }
            if (mx.value > best) {
                start = x
                best = mx.value
                bestPath.clear()
                bestPath += path
            } else if(mx.value == best) {
                bestPath += path
            }
        }
        val centerPaths = bestPath.map { it.toList().filter { (_, v) -> v == best / 2} }
        val cnt = mutableMapOf<Int,Int>()
        for (path in centerPaths) {
            for ((x,y) in path) {
                cnt[x] = cnt.getOrDefault(x,0)+1
            }
        }

        return cnt.maxBy { it.value }.key.toLong()
    }

    val inf = Vec2(100, 100)
    val (w, e, s, n) = DIRS4
    val esn = listOf(
        listOf(e, s, n),
        listOf(e, n, s),
        listOf(s, e, n),
        listOf(s, n, e),
        listOf(n, s, e),
        listOf(n, e, s),
    )
    val wesn = List(24) {
        val ins = it / 6
        val id = it % 6
        esn[id].subList(0, ins) + w +
                if(ins < 3) esn[id].subList(ins, esn[id].size) else emptyList()
    }

    val start = Vec2(47, 30)
    fun solve(g: List<Set<Int>>, dir: List<Vec2>): Map<Vec2, Int> {
        val ret = mutableMapOf<Vec2, Int>()
        val found = mutableMapOf<Int, Vec2>()
        ret[start] = 1
        found[1] = start
        val n = g[1].toList()
        for (i in n.indices) {
            ret[start + dir[i]] = n[i]
            found[n[i]] = start + dir[i]
        }
        for(dist in 2..100) {
            repeat(2) {
                for (addX in 0L..dist) {
                    val addY = dist - addX
                    for ((x, y) in DIRSD) {
                        val pos = start + Vec2(x * addX, y * addY)
                        if (pos in ret) continue
                        val neighbours = DIRS4.mapNotNull { ret[pos + it] }.map { g[it] }
                        if (neighbours.isEmpty()) continue
                        val common =
                            neighbours.foldRight(neighbours.first()) { ints, acc -> ints intersect acc } - found.keys
/*                            if (common.size == 2) {
                            val (a, b) = common.toList()
                            if (DIRS8.mapNotNull { ret[pos + it] }.contains(a)) ret[pos] = b
                            if (DIRS8.mapNotNull { ret[pos + it] }.contains(b)) ret[pos] = a
                        }*/
                        if (common.size == 1 && common.first() !in found) {
                            val cur = common.first()
                            val n = g[cur].filter { it in found }.all { (found[it]!! - pos).length() == 1.0 }
                            if(!n) continue
                            ret[pos] = cur
                            found[cur] = pos
                        }
                    }
                }
            }
        }
        return ret
    }

    fun part2(input: List<String>): Long {
        val g = MutableList(N) { mutableSetOf<Int>() }
        input.forEach { line ->
            val (xx, yy) = line.split("-")
            val x = xx.toInt()
            val y = yy.split(",").map { it.toInt() }
            g[x].addAll(y)
            for (i in y) {
                g[i] += x
            }
        }
        for (dir in wesn) {
            val ans = solve(g, dir)
            if (ans[Vec2(47, 30)] == 1 && ans[Vec2(29, 59)] == 2  && ans[Vec2(56,35)] == 3)
                println(ans.filterValues { it == 2026 })
        }
        return 0
    }

    checkExamples("Day06", ::part1, ::part2)

    val input = readInput("Day06")
    part1(input).println()
    part2(input).println()
}
