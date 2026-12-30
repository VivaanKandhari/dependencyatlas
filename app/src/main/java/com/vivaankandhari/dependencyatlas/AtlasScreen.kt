package com.vivaankandhari.dependencyatlas

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.content.*
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.foundation.layout.requiredDepth

fun atlasApp(scope: SpatialAppScope) = with(scope) {
    DefaultWindowContainer { PicoTheme { AtlasScreen() } }
}

@Composable
fun AtlasScreen() {
    var selected by remember { mutableStateOf("spec") }
    var criticalOnly by remember { mutableStateOf(false) }
    var durations by remember { mutableStateOf(tasks.associate { it.id to it.minutes }) }
    var injectCycle by remember { mutableStateOf(false) }
    val graph = tasks.map { it.copy(minutes = durations.getValue(it.id), requires = if (injectCycle && it.id == "spec") listOf("test") else it.requires) }
    val analysis = remember(durations, injectCycle) { analyzeGraph(graph) }
    val result = analysis.schedule
    val task = graph.first { it.id == selected }
    val criticalAsset = if (result == null) "node-$selected.glb" else when {
        result.slack.values.all { it == 0 } -> "critical-all.glb"
        result.slack.getValue("ui") == 0 -> "critical-ui.glb"
        else -> "critical.glb"
    }
    Column(Modifier.fillMaxWidth().padding(28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("DependencyAtlas", style = PicoTheme.typography.displayLarge)
        Text("Inspect a dependency network in depth. Example durations are illustrative.")
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            key(selected, criticalOnly, criticalAsset) {
                SpatialModelView(
                    source = Source.assets(if (criticalOnly) criticalAsset else "node-$selected.glb"),
                    resizability = Resizability.FitInside,
                    modifier = Modifier.size(440.dp).requiredDepth(300.dp)
                        .semantics { contentDescription = "Dependency graph. Selected task: ${task.label}. Gold is selected; green is critical; grey links are dependencies." }
                ) { state ->
                    when (state) {
                        is ModelLoadingState.Loading -> Text("Loading local graph…")
                        is ModelLoadingState.Error -> Text("Graph asset unavailable. Native controls remain usable.")
                        is ModelLoadingState.Success -> Model(state.model)
                    }
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(task.label, style = PicoTheme.typography.headlineLarge)
                Text("Duration: ${task.minutes} minutes")
                Text("Earliest finish: ${result?.finish?.get(task.id) ?: "unavailable"} minutes")
                Text("Depends on: ${task.requires.joinToString().ifEmpty { "Nothing" }}")
                Text("Slack: ${result?.slack?.get(task.id) ?: "unavailable"} minutes; makespan: ${result?.makespan ?: "unavailable"}")
                Text("One critical route: ${result?.critical?.joinToString(" → ") ?: "cycle prevents scheduling"}")
                if (analysis.cycles.isNotEmpty()) Text("Feedback components: ${analysis.cycles.joinToString { it.joinToString(" ↔ ") }}. Added edge test → spec is not drawn in the baseline model.")
                if (analysis.errors.isNotEmpty()) Text(analysis.errors.joinToString())
                Button(onClick = { criticalOnly = !criticalOnly }) { Text(if (criticalOnly) "Show selected task" else "Highlight critical path") }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { durations = durations + (selected to maxOf(5, task.minutes - 5)) }) { Text("−5 min") }
                    Button(onClick = { durations = durations + (selected to minOf(120, task.minutes + 5)) }) { Text("+5 min") }
                }
                Button(onClick = { injectCycle = !injectCycle; criticalOnly = false }) { Text(if (injectCycle) "Remove feedback edge" else "Add feedback edge") }
                Button(onClick = { durations = tasks.associate { it.id to it.minutes }; injectCycle = false; criticalOnly = false }) { Text("Reset scenario") }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            tasks.take(3).forEach { item -> Button(onClick = { selected = item.id; criticalOnly = false }) { Text(item.label) } }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            tasks.drop(3).forEach { item -> Button(onClick = { selected = item.id; criticalOnly = false }) { Text(item.label) } }
        }
    }
}
