package com.vivaankandhari.dependencyatlas

data class Task(val id: String, val label: String, val minutes: Int, val requires: List<String>)
data class Schedule(val finish: Map<String, Int>, val critical: List<String>)

val tasks = listOf(
    Task("spec", "Define inputs", 10, emptyList()),
    Task("schema", "Validate schema", 15, listOf("spec")),
    Task("model", "Train model", 30, listOf("schema")),
    Task("ui", "Build interface", 20, listOf("spec")),
    Task("integration", "Integrate", 15, listOf("model", "ui")),
    Task("test", "Verify workflow", 20, listOf("integration")),
)

/** Computes an illustrative critical path. Rejects cycles, missing IDs and invalid durations. */
fun schedule(graph: List<Task>): Schedule {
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
    return Schedule(finish, path.reversed())
}
