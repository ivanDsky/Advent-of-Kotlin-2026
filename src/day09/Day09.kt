package day09

import utils.*

data class State(val pos: Vec2, val variants: String) : Comparable<State> {
    override fun compareTo(other: State): Int {
        if(variants.length.compareTo(other.variants.length) == 0) return pos.compareTo(other.pos)
        return variants.length.compareTo(other.variants.length)
    }
}

fun main() {
    fun List<List<Char>>.neighbours(pos: Vec2): List<Char> {
        return DIRS4.map {
            val npos = pos + it
            if (npos notInBounds this) '#' else this[npos]
        }
    }

    //listOf(Vec2(-1, 0), Vec2(0, 1), Vec2(1, 0), Vec2(0, -1))
    //lf, dn, rg, up
    val connect = mapOf(
        '#' to listOf(
            "000",
            "000",
            "000"
        ),
        '|' to listOf(
            "010",
            "010",
            "010"
        ),
        '-' to listOf(
            "000",
            "111",
            "000"
        ),
        'F' to listOf(
            "000",
            "011",
            "010"
        ),
        '7' to listOf(
            "000",
            "110",
            "010"
        ),
        'L' to listOf(
            "010",
            "011",
            "000"
        ),
        'J' to listOf(
            "010",
            "110",
            "000"
        )
    )

    val cen = Vec2(1,1)

    fun Char.canConnect(other: Char, dir: Vec2): Boolean {
        if (other == '.') return true
        val curr = connect[this] ?: error("can't connect $this to $other")
        val ot = connect[other] ?: error("can't connect $this to $other")
        return curr[cen + dir] == ot[cen - dir]
    }

    fun List<Char>.tryOn(char: Char): Boolean = zip(DIRS4).all { (c, dir) -> char.canConnect(c, dir) }

    fun Char.cost() = when(this) {
        '|' -> 2
        '-' -> 3
        'F' -> 5
        '7' -> 7
        'L' -> 11
        'J' -> 13
        else -> -1
    }.toLong()

    fun cost(grid: List<List<Char>>): Long {
        var ans = 0L
        for (i in grid.indices) {
            for (j in grid[0].indices) {
                if (grid[i][j].cost() > 0) {
                    ans += (1 + j * 1000 + i) * grid[i][j].cost()
                }
            }
        }
        return ans
    }

    fun Char.findDir(prevDir: Vec2? = null): Vec2 {
        val shape = connect[this] ?: error("can't connect $this to $this")
        return DIRS4.first { shape[cen + it] == '1' && -it != prevDir}
    }

    fun List<List<Char>>.requiredLoopSize() = sumOf { row -> row.count { it != '#' } }

    fun List<List<Char>>.closesSmallLoop(pos: Vec2, char: Char): Boolean {
        var cur = pos
        var dir = char.findDir()
        var len = 0
        while (true) {
            cur += dir
            len++
            if (cur == pos) return len < requiredLoopSize()
            if (cur notInBounds this || this[cur] == '.' || this[cur] == '#') return false
            dir = this[cur].findDir(dir)
        }
    }

    fun List<List<Char>>.getState(pos: Vec2): State {
        val n = this.neighbours(pos)
        val good = "|-FJL7".filter { n.tryOn(it) && !closesSmallLoop(pos, it) }
        return State(pos, good)
    }

    fun solve(grid: MutableList<MutableList<Char>>) {
        val queue = sortedSetOf<State>()
        grid.positions().filter { grid[it] == '.' }.forEach { p ->
            queue += grid.getState(p)
        }
        while (queue.firstOrNull()?.variants?.length == 1) {
            val (p, v) = queue.first()
            queue -= State(p, v)
            val fresh = grid.getState(p)
            if (fresh.variants != v) { queue += fresh; continue }
            grid[p] = v[0]
            for(dir in DIRS4) {
                val npos = p + dir
                if (npos notInBounds grid || grid[npos] != '.') continue
                grid[p] = '.'
                queue -= grid.getState(npos)
                grid[p] = v[0]
                queue += grid.getState(npos)
            }
        }
    }

    val up = Vec2(-1, 0)
    val left = Vec2(0, -1)
    val down = Vec2(1, 0)
    val right = Vec2(0, 1)

    fun Char.dir(dir: Vec2): Vec2 = when (this) {
        '|' -> if (dir == up) up else down
        '-' -> if (dir == left) left else right
        'F' -> if (dir == up) right else down
        '7' -> if (dir == up) left else down
        'L' -> if (dir == down) right else up
        'J' -> if (dir == down) left else up
        else -> error("can't connect $this to $dir")
    }

    fun List<List<Char>>.isOneLoop(): Boolean {
        var cur = Vec2(0, 0)
        var dir = down
        var cnt = 0
        do {
            cnt++
            cur += dir
            if (cur notInBounds this) return false
            if (this[cur] == '.') return true
            if (this[cur] == '#') return false
            dir = this[cur].dir(dir)
        } while (cur != Vec2(0, 0))
        val reqsize = this.sumOf { it.count { char -> char != '#' } }
        return cnt == reqsize
    }

    var depth = 0
    fun solveR(grid: MutableList<MutableList<Char>>): Boolean {
//        if (grid.all { it.all { char -> char != '.' } }) {
//            grid.forEach { it.joinToString("").println() }
//            println()
//        }
        if (!grid.isOneLoop()) return false
        val queue = sortedSetOf<State>()
        grid.positions().filter { grid[it] == '.' }.forEach { p ->
            queue += grid.getState(p)
        }
        solve(grid)
        if (queue.isEmpty()) {
            return grid.isOneLoop()
        }
        val f = queue.first()
        if (f.variants == "") return false
        for (v in f.variants.toList()) {
            grid[f.pos] = v
            depth++
            if (solveR(grid)) return true
            depth--
            grid[f.pos] = '.'
        }
        for ((pos, _) in queue) {
            grid[pos] = '.'
        }
        return false
    }

    fun part1(input: List<String>): Long {
        val grid = input.toMutableGrid()
        solve(grid)

        return cost(grid)
    }

    fun part2(input: List<String>): Long {
        val grid = input.toMutableGrid()
        solveR(grid)

        return cost(grid)
    }

    checkExamples("Day09", ::part1, ::part2)

    val input = readInput("Day09")
    part1(input).println()
    part2(input).println()
}
