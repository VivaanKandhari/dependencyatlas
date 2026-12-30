package com.vivaankandhari.dependencyatlas

data class Task(val id: String, val label: String, val minutes: Int, val requires: List<String>)
data class Schedule(
    val finish: Map<String, Int>, val critical: List<String>,
    val start: Map<String, Int> = emptyMap(), val latestStart: Map<String, Int> = emptyMap(),
    val slack: Map<String, Int> = emptyMap(), val makespan: Int = 0
)
data class GraphAnalysis(val schedule: Schedule?, val cycles: List<List<String>>, val errors: List<String>)

val tasks = listOf(
    Task("spec", "Define inputs", 10, emptyList()),
    Task("schema", "Validate schema", 15, listOf("spec")),
    Task("model", "Train model", 30, listOf("schema")),
    Task("ui", "Build interface", 20, listOf("spec")),
    Task("integration", "Integrate", 15, listOf("model", "ui")),
    Task("test", "Verify workflow", 20, listOf("integration")),
)

/** Computes an illustrative critical path. Rejects cycles, missing IDs and invalid durations. */
fun analyzeGraph(graph: List<Task>): GraphAnalysis {
    val errors = mutableListOf<String>()
    if (graph.map { it.id }.toSet().size != graph.size) errors.add("Duplicate task ID")
    val byId = graph.associateBy { it.id }
    graph.forEach { t ->
        if (t.minutes <= 0) errors.add("${t.id}: nonpositive duration")
        t.requires.filterNot(byId::containsKey).forEach { errors.add("${t.id}: missing dependency $it") }
    }
    if (errors.isNotEmpty()) return GraphAnalysis(null, emptyList(), errors)
    // Tarjan SCCs identify whole feedback components, rather than one DFS back edge.
    var next = 0
    val index = mutableMapOf<String, Int>(); val low = mutableMapOf<String, Int>()
    val stack = mutableListOf<String>(); val active = mutableSetOf<String>()
    val cycles = mutableListOf<List<String>>()
    fun connect(id: String) {
        index[id] = next; low[id] = next; next++
        stack.add(id); active.add(id)
        for (d in byId.getValue(id).requires) {
            if (d !in index) { connect(d); low[id] = minOf(low.getValue(id), low.getValue(d)) }
            else if (d in active) low[id] = minOf(low.getValue(id), index.getValue(d))
        }
        if (low[id] == index[id]) {
            val component = mutableListOf<String>()
            var popped: String
            do { popped = stack.removeAt(stack.lastIndex); active.remove(popped); component.add(popped) } while (popped != id)
            if (component.size > 1 || id in byId.getValue(id).requires) cycles.add(component.sorted())
        }
    }
    graph.forEach { if (it.id !in index) connect(it.id) }
    if (cycles.isNotEmpty()) return GraphAnalysis(null, cycles, emptyList())
    return try { GraphAnalysis(scheduleDag(graph), emptyList(), emptyList()) }
    catch (overflow: ArithmeticException) { GraphAnalysis(null, emptyList(), listOf("Duration overflow")) }
}

fun schedule(graph: List<Task>): Schedule {
    val result = analyzeGraph(graph)
    require(result.cycles.isEmpty() && result.errors.isEmpty()) { "Invalid graph: ${result.errors}; cycles=${result.cycles}" }
    return result.schedule!!
}

private fun scheduleDag(graph: List<Task>): Schedule {
    require(graph.map { it.id }.toSet().size == graph.size) { "Duplicate task ID" }
    val byId = graph.associateBy { it.id }
    require(graph.all { it.minutes > 0 && it.requires.all(byId::containsKey) }) { "Invalid dependency or duration" }
    val finish = mutableMapOf<String, Int>()
    val previous = mutableMapOf<String, String?>()
    val visiting = mutableSetOf<String>()
    fun visit(id: String): Int {
        finish[id]?.let { return it }
        require(visiting.add(id)) { "Dependency cycle" }
        val task = byId.getValue(id)
        task.requires.forEach { visit(it) }
        val parent = task.requires.maxByOrNull { finish.getValue(it) }
        val end = Math.addExact(parent?.let { finish.getValue(it) } ?: 0, task.minutes)
        previous[id] = parent
        finish[id] = end
        visiting.remove(id)
        return end
    }
    graph.forEach { visit(it.id) }
    var cursor = finish.maxByOrNull { it.value }?.key
    val path = mutableListOf<String>()
    while (cursor != null) { path.add(cursor); cursor = previous[cursor] }
    val makespan = finish.values.maxOrNull() ?: 0
    val start = graph.associate { it.id to Math.subtractExact(finish.getValue(it.id), it.minutes) }
    val successors = graph.associate { t -> t.id to graph.filter { t.id in it.requires }.map { it.id } }
    val latest = mutableMapOf<String, Int>()
    fun backward(id: String): Int {
        latest[id]?.let { return it }
        val children = successors.getValue(id)
        val end = children.minOfOrNull { backward(it) } ?: makespan
        return Math.subtractExact(end, byId.getValue(id).minutes).also { latest[id] = it }
    }
    graph.forEach { backward(it.id) }
    val slack = graph.associate { it.id to Math.subtractExact(latest.getValue(it.id), start.getValue(it.id)) }
    return Schedule(finish, path.reversed(), start, latest, slack, makespan)
}
