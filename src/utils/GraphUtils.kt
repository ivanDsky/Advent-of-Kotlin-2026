package utils

import java.util.ArrayDeque
import java.util.PriorityQueue

/** Union-find over 0 until n with path compression and union by size. */
class DisjointSets(n: Int) {
    private val parent = IntArray(n) { it }
    private val sizes = IntArray(n) { 1 }

    var groups = n
        private set

    fun find(x: Int): Int {
        var root = x
        while (parent[root] != root) root = parent[root]
        var cur = x
        while (parent[cur] != root) cur = parent[cur].also { parent[cur] = root }
        return root
    }

    /** Returns false when a and b were already together. */
    fun union(a: Int, b: Int): Boolean {
        var ra = find(a)
        var rb = find(b)
        if (ra == rb) return false
        if (sizes[ra] < sizes[rb]) ra = rb.also { rb = ra }
        parent[rb] = ra
        sizes[ra] += sizes[rb]
        groups--
        return true
    }

    fun sizeOf(x: Int): Int = sizes[find(x)]

    fun groupSizes(): List<Int> = parent.indices.filter { find(it) == it }.map { sizes[it] }
}

/** Unweighted shortest distances from the start nodes. */
fun <T> bfs(starts: Iterable<T>, neighbors: (T) -> Iterable<T>): Map<T, Int> {
    val dist = HashMap<T, Int>()
    val queue = ArrayDeque<T>()
    for (s in starts) if (dist.putIfAbsent(s, 0) == null) queue.add(s)
    while (queue.isNotEmpty()) {
        val cur = queue.removeFirst()
        val d = dist.getValue(cur) + 1
        for (next in neighbors(cur)) {
            if (next !in dist) {
                dist[next] = d
                queue.add(next)
            }
        }
    }
    return dist
}

fun <T> bfs(start: T, neighbors: (T) -> Iterable<T>): Map<T, Int> = bfs(listOf(start), neighbors)

/**
 * Weighted shortest distances; neighbors yields (node, edge cost) pairs with cost >= 0.
 * With a [target], stops once it is reached: its distance is exact, others may not be final.
 */
fun <T> dijkstra(starts: Iterable<T>, target: T? = null, neighbors: (T) -> Iterable<Pair<T, Long>>): Map<T, Long> {
    val dist = HashMap<T, Long>()
    val queue = PriorityQueue<Pair<T, Long>>(compareBy { it.second })
    for (s in starts) {
        dist[s] = 0L
        queue.add(s to 0L)
    }
    while (queue.isNotEmpty()) {
        val (cur, d) = queue.poll()
        if (d > dist.getValue(cur)) continue
        if (cur == target) break // its distance is final once it's taken out of the queue
        for ((next, cost) in neighbors(cur)) {
            val nd = d + cost
            if (nd < (dist[next] ?: Long.MAX_VALUE)) {
                dist[next] = nd
                queue.add(next to nd)
            }
        }
    }
    return dist
}

fun <T> dijkstra(start: T, target: T? = null, neighbors: (T) -> Iterable<Pair<T, Long>>): Map<T, Long> =
    dijkstra(listOf(start), target, neighbors)

/** Parses "key: a b c" lines into an adjacency map. */
fun List<String>.toAdjacency(): Map<String, List<String>> = associate { line ->
    val (key, rest) = line.split(':', limit = 2)
    key.trim() to rest.words()
}
