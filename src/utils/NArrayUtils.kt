package utils

import utils.Vec2.Companion.e
import utils.Vec2.Companion.n
import utils.Vec2.Companion.ne
import utils.Vec2.Companion.nw
import utils.Vec2.Companion.s
import utils.Vec2.Companion.se
import utils.Vec2.Companion.sw
import utils.Vec2.Companion.w
import kotlin.math.abs
import kotlin.math.sqrt

data class Vec2(val x: Long, val y: Long) : Comparable<Vec2> {
    constructor(x: Int, y: Int): this(x.toLong(), y.toLong())

    operator fun plus(other: Vec2) = Vec2(x + other.x, y + other.y)
    operator fun minus(other: Vec2) = Vec2(x - other.x, y - other.y)
    operator fun unaryMinus() = Vec2(-x, -y)
    operator fun times(other: Long) = Vec2(x * other, y * other)
    operator fun div(other: Long) = Vec2(x / other, y / other)
    override fun toString(): String = "($x, $y)"
    override fun compareTo(other: Vec2): Int = x.compareTo(other.x).let { if (it == 0) y.compareTo(other.y) else it }

    companion object {
        val zero = Vec2(0, 0)
        val one = Vec2(1, 1)
        val n = Vec2(0, -1)
        val s = Vec2(0, 1)
        val w = Vec2(-1, 0)
        val e = Vec2(1, 0)
        val ne = n + e
        val nw = n + w
        val se = s + e
        val sw = s + w
    }
}

val DIRS4 = listOf(w, e, s, n)
val DIRSD = listOf(nw, ne, sw, se)
val DIRS8 = listOf(Vec2(-1, -1), Vec2(-1, 0),Vec2(-1, 1), Vec2(0, 1), Vec2(1, 1), Vec2(1, 0), Vec2(1, -1), Vec2(0, -1))

fun Vec2.dot(other: Vec2): Long = x * other.x + y * other.y
fun Vec2.length() = sqrt((x * x + y * y).toDouble())
fun Vec2.manh() = abs(x) + abs(y)
fun Vec2.rotate90(): Vec2 = Vec2(-y, x)

val Vec2.i: Int get() = x.toInt()
val Vec2.j: Int get() = y.toInt()

operator fun<T> List<List<T>>.get(vec2: Vec2) = this[vec2.i][vec2.j]
operator fun List<CharSequence>.get(vec2: Vec2) = this[vec2.i][vec2.j]
operator fun<T> List<MutableList<T>>.set(vec2: Vec2, value: T) { this[vec2.i][vec2.j] = value }
infix fun<T> Vec2.inBounds(list: List<List<T>>) = i in list.indices && j in list[0].indices
infix fun<T> Vec2.notInBounds(list: List<List<T>>) = !inBounds(list)

data class Vec3(val x: Long, val y: Long, var z: Long): Comparable<Vec3> {
    constructor(x: Int, y: Int, z: Int): this(x.toLong(), y.toLong(), z.toLong())
    operator fun plus(other: Vec3) = Vec3(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vec3) = Vec3(x - other.x, y - other.y, z - other.z)
    operator fun times(other: Long) = Vec3(x * other, y * other, z * other)
    override fun toString(): String = "($x, $y, $z)"
    override fun compareTo(other: Vec3): Int {
        if (x.compareTo(other.x) != 0) return x.compareTo(other.x)
        if (y.compareTo(other.y) != 0) return y.compareTo(other.y)
        return z.compareTo(other.z)
    }
}
val Vec3.i: Int get() = x.toInt()
val Vec3.j: Int get() = y.toInt()
val Vec3.k: Int get() = z.toInt()
val Vec3.xy: Vec2 get() = Vec2(x, y)

operator fun<T> List<List<List<T>>>.get(vec3: Vec3) = this[vec3.i][vec3.j][vec3.k]
operator fun<T> List<List<MutableList<T>>>.set(vec3: Vec3, value: T) { this[vec3.i][vec3.j][vec3.k] = value }

fun Vec2.neighbors4(): List<Vec2> = DIRS4.map { this + it }
fun Vec2.neighbors8(): List<Vec2> = DIRS8.map { this + it }

@JvmName("inBoundsText")
infix fun Vec2.inBounds(grid: List<CharSequence>) = i in grid.indices && j in grid[i].indices
@JvmName("notInBoundsText")
infix fun Vec2.notInBounds(grid: List<CharSequence>) = !inBounds(grid)

/** Every (row, col) position of a text grid. */
fun List<CharSequence>.positions(): Sequence<Vec2> = sequence {
    for (i in indices) for (j in this@positions[i].indices) yield(Vec2(i, j))
}

@JvmName("positions1")
fun<T> List<List<T>>.positions(): Sequence<Vec2> = sequence {
    for (i in indices) for (j in this@positions[i].indices) yield(Vec2(i, j))
}

fun List<CharSequence>.findAll(c: Char): List<Vec2> = positions().filter { this[it] == c }.toList()
fun List<CharSequence>.find(c: Char): Vec2 = positions().first { this[it] == c }

fun List<String>.toMutableGrid(): MutableList<MutableList<Char>> = map { it.toMutableList() }.toMutableList()
