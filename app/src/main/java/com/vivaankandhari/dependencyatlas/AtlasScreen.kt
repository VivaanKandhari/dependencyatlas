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
    val result = remember { schedule(tasks) }
    val task = tasks.first { it.id == selected }
    Column(Modifier.fillMaxWidth().padding(28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("DependencyAtlas", style = PicoTheme.typography.displayLarge)
        Text("Inspect a dependency network in depth. Example durations are illustrative.")
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            key(selected, criticalOnly) {
                SpatialModelView(
                    source = Source.assets(if (criticalOnly) "critical.glb" else "node-$selected.glb"),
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
                Text("Earliest finish: ${result.finish.getValue(task.id)} minutes")
                Text("Depends on: ${task.requires.joinToString().ifEmpty { "Nothing" }}")
                Text(if (selected in result.critical) "On the critical path" else "Parallel task; not on this critical path")
                Text("Critical route: ${result.critical.joinToString(" → ")}")
                Button(onClick = { criticalOnly = !criticalOnly }) { Text(if (criticalOnly) "Show selected task" else "Highlight critical path") }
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
