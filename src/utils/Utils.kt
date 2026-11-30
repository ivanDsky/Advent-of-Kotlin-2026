package utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import java.math.BigInteger
import java.security.MessageDigest
import kotlin.io.path.Path
import kotlin.io.path.readText

/**
 * Reads the given input txt file as string.
 */
fun readRawInput(name: String) = Path("src/$name.txt").readText().trim()

/**
 * Reads lines from the given input txt file.
 */
fun readInput(name: String) = Path("src/$name.txt").readText().trim().lines()

/**
 * Converts string to md5 hash.
 */
fun String.md5() = BigInteger(1, MessageDigest.getInstance("MD5").digest(toByteArray()))
    .toString(16)
    .padStart(32, '0')

private val numberRegex = Regex("-?\\d+")
fun String.toIntList(): List<Int> = numberRegex.findAll(this).map { it.value.toInt() }.toList()
fun String.toLongList(): List<Long> = numberRegex.findAll(this).map { it.value.toLong() }.toList()

private val whitespace = Regex("\\s+")

/** Splits on runs of whitespace, ignoring leading/trailing blanks. */
fun String.words(): List<String> = trim().split(whitespace).filter { it.isNotEmpty() }

/** Groups lines into blocks separated by blank lines. */
fun List<String>.splitOnBlank(): List<List<String>> =
    fold(mutableListOf(mutableListOf<String>())) { acc, line ->
        if (line.isBlank()) acc.add(mutableListOf()) else acc.last().add(line)
        acc
    }.filter { it.isNotEmpty() }

/** Columns of a text grid, short lines padded with spaces. */
fun List<String>.columns(): List<String> {
    val width = maxOfOrNull { it.length } ?: 0
    return (0 until width).map { j -> String(CharArray(size) { i -> this[i].getOrElse(j) { ' ' } }) }
}

@JvmName("productOfLongs")
fun Iterable<Long>.product(): Long = fold(1L) { acc, x -> acc * x }

@JvmName("productOfInts")
fun Iterable<Int>.product(): Long = fold(1L) { acc, x -> acc * x }

/** Maps every element concurrently on all cores; for slow independent per-line work. */
fun <T, R> Iterable<T>.parallelMap(transform: suspend (T) -> R): List<R> =
    runBlocking(Dispatchers.Default) { map { async { transform(it) } }.awaitAll() }

/**
 * The cleaner shorthand for printing output.
 */
fun Any?.println() = println(this)
