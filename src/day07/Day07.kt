package day07

import utils.*
sealed interface Instruction {
    val a: String
    data class At(override val a: String, val vec2: Vec2) : Instruction
    data class Between(override val a: String, val b: String, val c: String) : Instruction
    data class From(override val a: String,val vec2: Vec2, val b: String) : Instruction
}
fun main() {

    fun String.parseInput(): Instruction {
        when {
            this.contains("at") -> {
                val (a, vecS) = this.split(" is at ")
                val (x, y) = vecS.split(",").map { it.toInt() }
                return Instruction.At(a, Vec2(x, y))
            }
            this.contains("between") -> {
                val (a, bc) = this.split(" is between ")
                val (b, c) = bc.split(" and ")
                return Instruction.Between(a, b, c)
            }
            this.contains("from") -> {
                val (a, vecB) = this.split(" is ")
                val (vecS, b) = vecB.split(" from ")
                val (x, y) = vecS.split(",").map { it.toInt() }
                return Instruction.From(a, Vec2(x, y), b)
            }
        }
        error("Invalid input")
    }

    val mx = Vec2(Int.MAX_VALUE, Int.MAX_VALUE)

    val g: MutableMap<String, MutableList<Instruction>> = mutableMapOf()
    val pos: MutableMap<String, Vec2> = mutableMapOf()
    val inPath: MutableSet<String> = mutableSetOf()
    fun dfs(input: String): Vec2 {
        if (input in pos) return pos[input]!!
        if (input in inPath) return mx
        if(g[input] == null) return mx
        inPath += input
        for(ins in g[input]!!) {
            when(ins) {
                is Instruction.Between -> {
                    val posB = dfs(ins.b)
                    val posC = dfs(ins.c)
                    if (posB == mx || posC == mx) continue
                    val posBC = posB + posC
                    pos[input] = Vec2(posBC.x / 2, posBC.y / 2)
                }
                is Instruction.At -> {
                    pos[input] = ins.vec2
                }
                is Instruction.From -> {
                    val posB = dfs(ins.b)
                    if(posB == mx) continue
                    pos[input] = posB + ins.vec2
                }
            }
        }

        inPath -= input
        return pos[input] ?: mx
    }

//    fun part1(input: List<String>): String {
//        val mInput = input.map { it.parseInput() }
//        g = mInput.associateBy { it.a }
//        pos.clear()
//        inPath.clear()
////        mInput.forEach { println(it) }
//        val ps = dfs("SHOVEL")
//        return "${ps.x},${ps.y}"
//    }

//    fun part2(input: List<String>): String {
//        val mInput = input.map { it.parseInput() }
//        val mmInpt = mInput + mInput.filterIsInstance<Instruction.From>().map { Instruction.From(it.b, it.vec2 * -1, it.a) }
//        g.clear()
//        pos.clear()
//        inPath.clear()
//        mmInpt.forEach { ins ->
//            g.putIfAbsent(ins.a, mutableListOf())
//            g[ins.a]!! += ins
//        }
////        mInput.forEach { println(it) }
//        val ps = dfs("X")
//        println(pos)
//        return "${ps.x},${ps.y}"
//    }

//    fun part2(input: List<String>): String {
//        val mInput = input.map { it.parseInput() }.toMutableSet()
//        val at = mInput.filterIsInstance<Instruction.At>()
//        for (it in at) {
//            pos[it.a] = it.vec2
//            mInput -= it
//        }
//        while("X" !in pos) {
//            val ins = mInput.firstOrNull {
//                when(it) {
//                    is Instruction.At -> error("not possible")
//                    is Instruction.Between -> {
//                        val cnt =
//                            (if(it.a in pos) 1 else 0) +
//                            (if(it.b in pos) 1 else 0) +
//                            (if(it.c in pos) 1 else 0)
//                        cnt >= 2
//                    }
//                    is Instruction.From -> it.a in pos || it.b in pos
//                }
//            }
//            if(ins == null) { mInput.forEach { println(it) }; error("not possible")}
//            when(ins) {
//                is Instruction.Between -> {
//                    if (ins.a in pos && ins.b in pos) {
//                        val del = pos[ins.b]!! - pos[ins.a]!!
//                        pos[ins.c] = pos[ins.a]!! + del
//                    }
//                    if (ins.a in pos && ins.c in pos) {
//                        val del = pos[ins.c]!! - pos[ins.a]!!
//                        pos[ins.b] = pos[ins.a]!! + del
//                    }
//                    if (ins.b in pos && ins.c in pos) {
//                        pos[ins.a] = (pos[ins.b]!! + pos[ins.c]!!) / 2
//                    }
//                    mInput -= ins
//                }
//                is Instruction.From -> {
//                    if(ins.a in pos) {
//                        pos[ins.b] = pos[ins.a]!! + ins.vec2 * -1
//                        mInput -= ins
//                    }
//                    if(ins.b in pos) {
//                        pos[ins.a] = pos[ins.b]!! + ins.vec2
//                        mInput -= ins
//                    }
//                }
//                is Instruction.At -> {}
//            }
//        }
////        mInput.forEach { println(it) }
//        println(pos.size)
//        val ps = pos["X"]!!
//
//        return "${ps.x},${ps.y}"
//    }

    fun part1(input: List<String>): String {
        val mInput = input.map { it.parseInput() }
        val eq = LinearEquations<String, Vec2>(
            zero = Vec2(0, 0),
            plus = { a, b -> a + b },
            times = { a, b -> a * b },
            div = { a, b -> a / b },
        )
        for (ins in mInput) {
            when (ins) {
                is Instruction.Between -> eq.add(mapOf(ins.a to 2, ins.b to -1, ins.c to -1), Vec2(0, 0))
                is Instruction.At -> eq.add(mapOf(ins.a to 1), ins.vec2)
                is Instruction.From -> eq.add(mapOf(ins.a to 1, ins.b to -1), ins.vec2)
            }
        }
        val ans = eq.solve()["SHOVEL"]!!
        return "${ans.x},${ans.y}"
    }

    fun part2(input: List<String>): String {
        val mInput = input.map { it.parseInput() }
        val eq = LinearEquations<String, Vec2>(
            zero = Vec2(0, 0),
            plus = { a, b -> a + b },
            times = { a, b -> a * b },
            div = { a, b -> a / b },
        )
        for (ins in mInput) {
            when (ins) {
                is Instruction.Between -> eq.add(mapOf(ins.a to 2, ins.b to -1, ins.c to -1), Vec2(0, 0))
                is Instruction.At -> eq.add(mapOf(ins.a to 1), ins.vec2)
                is Instruction.From -> eq.add(mapOf(ins.a to 1, ins.b to -1), ins.vec2)
            }
        }
        val ans = eq.solve()["X"]!!
        return "${ans.x},${ans.y}"
    }

    checkExamples("Day07", ::part1)

    val input = readInput("Day07")
    part1(input).println()
    part2(input).println()
}
