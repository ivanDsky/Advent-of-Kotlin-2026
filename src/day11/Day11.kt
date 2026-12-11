package day11

import utils.*

data class Condition(val other: Long, val isGreat: Boolean)
data class Instruction(val a: Long, val isPlus: Boolean, val cond: Condition? = null)

fun main() {
    fun String.parseCond(): Condition? {
        if (this.isEmpty()) return null
        val s = this.removePrefix("acc ")
        val (typ, other) = s.split(" ")
        return Condition(other.toLong(), typ == ">")
    }

    fun String.parse(): Instruction {
        val ns = this.removePrefix("acc = ")
        val (s,cond) = if (" if " in ns) ns.split(" if ") else listOf(ns, "")
        val pcond = cond.parseCond()
        if (" + " in s) {
            val (a, b) = s.split(" + ")
            return Instruction(b.toLong(), true, pcond)
        }
        if (" - " in s) {
            val (a, b) = s.split(" - ")
            return Instruction(a.toLong(), false, pcond)
        }
        error("Unknown condition: $this")
    }

    fun Condition.isValid(acc: Long) : Boolean {
        if (this.isGreat && acc > this.other) return true
        if (!this.isGreat && acc < this.other) return true
        return false
    }

    fun Instruction.exec(acc: Long): Long {
        if (cond != null && !cond.isValid(acc)) return acc
        return if (isPlus) acc + a
        else a - acc
    }

    fun List<Instruction>.exec(acc: Long): Long = this.fold(acc) { b, ins -> ins.exec(b) }

    fun part1(input: List<String>): Long {
        val insList = input.map { it.parse() }
        return insList.exec(2026)
    }

    fun Instruction.revExec(res: Long): Long {
        return if(isPlus) res - a else a - res
    }

    fun LongRange.split(condition: Condition): Pair<LongRange?, LongRange?> {
        // if acc > other
        if (condition.isGreat) {
            if (start > condition.other) return this to null
            if (last <= condition.other) return null to this
            return (condition.other + 1)..last to start..condition.other
        } else {
        // if acc < other
            if (last < condition.other) return this to null
            if (start >= condition.other) return null to this
            return start..(condition.other - 1) to condition.other..last
        }
    }

    fun Instruction.revExec(range: LongRange): LongRange {
        return if (isPlus) (range.first - a)..(range.last - a)
        else (a - range.last)..(a - range.first)
    }

    val memo = mutableMapOf<Vec2, Long>()
    var depth = 0L
    fun List<Instruction>.cnt(res: Long): Long {
        if (this.isEmpty()) return 1
        if (Vec2(res, size.toLong()) in memo) return memo[Vec2(res, size.toLong())]!!
        depth++
        val rem = this.dropLast(1)
        val ins = this.last()
        if (ins.cond == null) return rem.cnt(ins.revExec(res)).also { --depth }

        var ans = 0L
        val acc = ins.revExec(res)
        if (acc > ins.cond.other && ins.cond.isGreat) ans += rem.cnt(acc)
        if (acc < ins.cond.other && !ins.cond.isGreat) ans += rem.cnt(acc)
        if (res <= ins.cond.other && ins.cond.isGreat) ans += rem.cnt(res)
        if (res >= ins.cond.other && !ins.cond.isGreat) ans += rem.cnt(res)

        memo[Vec2(res, size.toLong())] = ans

        return ans.also { --depth; println(depth) }
    }

    fun part2Check(input: List<String>): Long {
        val insList = input.map { it.parse() }
        memo.clear()
        return insList.cnt(2026)
    }

    fun LongRange.shift(ins: Instruction): LongRange {
        return if (ins.isPlus) (start + ins.a)..(last + ins.a)
        else (ins.a - last)..(ins.a - start)
    }

    fun List<Pair<LongRange, Long>>.merge(): List<Pair<LongRange, Long>> {
        val segm = sortedMapOf<Long, Long>()
        for ((range, cnt) in this) {
            segm[range.first] = segm.getOrDefault(range.first, 0) + cnt
            segm[range.last + 1] = segm.getOrDefault(range.last + 1, 0) - cnt
        }
        var cur = 0L
        return segm.entries.zipWithNext { (start, cnt), (end, _) -> cur += cnt; start..<end to cur }
    }

    fun part2(input: List<String>): Long {
        val insList = input.map { it.parse() }
        var ranges: List<Pair<LongRange, Long>> = listOf(Long.MIN_VALUE/8..Long.MAX_VALUE/8 to 1L)
        for (ins in insList) {
            val unsRanges = mutableListOf<Pair<LongRange, Long>>()
            for ((range, cnt) in ranges) {
                if (ins.cond == null) {
                    unsRanges += range.shift(ins) to cnt
                } else {
                    val (inC, outC) = range.split(ins.cond)
                    if (inC != null) unsRanges += inC.shift(ins) to cnt
                    if (outC != null) unsRanges += outC to cnt
                }
            }
            ranges = unsRanges.merge()
        }

        return ranges.firstOrNull { 2026 in it.first }?.second ?: 0L
    }


    checkExamples("Day11", ::part1, ::part2)


    val input = readInput("Day11")
    part1(input).println()
    part2(input).println()
}
