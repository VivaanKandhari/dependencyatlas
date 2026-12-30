# DependencyAtlas

Native spatial dependency-graph explorer for PICO OS6. Six original example tasks form a dependency network. Select tasks using native controls to inspect prerequisites, illustrative duration and earliest finish. Highlight the critical path in a locally generated3D graph. No network, models downloaded at runtime, accounts or personal data are used by the app.

## Actual status

Source and seven original GLB assets are prepared. **Not compiled, installed or run in an emulator. No APK exists.** PICO rendering and interaction are unverified. Java/Gradle/Android SDK/PICO SDK were not found on PATH or in the inspected standard installation locations. No tools have been installed and no licence terms accepted.

## Setup after toolchain provisioning

Open this folder in a compatible Android Studio/PICO Spatial plugin environment. The SDK6.0.0 dependency line and AGP8.13.2/Kotlin2.0.0 follow the current official teaching sample; compatibility and current support must be checked before installing. Provision JDK17+, Android platform35, the PICO Spatial SDK and emulator. No Gradle wrapper binaries are bundled: generate a wrapper using an officially provisioned compatible Gradle, then use `gradlew.bat assembleDebug`. Do not auto-accept SDK licences. Build output would be `app/build/outputs/apk/debug/app-debug.apk`; that path is not evidence of a built file.

## Files and verification

`Graph.kt` computes longest prerequisite-chain finishes and rejects missing dependencies, duplicate IDs, nonpositive durations and cycles. `AtlasScreen.kt` renders the graph in a SpatialModelView inside PicoTheme and uses native PICO Text/Button components. Task selection chooses a separately generated highlighted graph asset. No3D ray-picking is claimed; selection is through native controls. `tools/generate-assets.mjs` creates seven local GLB2.0 scenes with nodes and elbow dependency links. Run `node tools/generate-assets.mjs` and `node --test tools/assets.test.mjs` to inspect asset chunks, bounds and finite geometry. These are asset-format checks, **not Kotlin compile or runtime tests**.

The task durations are illustrative. Longest route is spec → schema → model → integration → test,90 minutes; UI work is a parallel branch. Geometry is diagrammatic and not physically scaled. Cumulative integer overflow is explicitly rejected rather than silently wrapping.

Run `node --test tools/assets.test.mjs tools/graph-fixtures.test.mjs` for all10 executed asset/data checks. Independent path enumeration confirms the two source-to-leaf example routes take65 and90 minutes and each task has its selected asset. Eight Kotlin JUnit tests are prepared in `app/src/test`, but **have not run**. See TOOLCHAIN.md for actual provisioning decisions and licence gates. Source is provided under the MIT licence in LICENSE.

## API provenance

APIs were checked against the official resource-linked XRBootcamp sample: SpatialAppScope/DefaultWindowContainer, Application launch, SpatialLaunchActivity, SpatialModelView/Source.assets/Resizability/ModelLoadingState, requiredDepth and PicoTheme/Button/Text. This implementation and graph assets are original; no tutorial model/media assets are copied. No new spatial API has been invented to fill a missing renderer.

References:
- https://developer.picoxr.com/document/?platform=spatial
- https://github.com/XRBootcamp/pico-space-spatial-track

## Pending device acceptance

Build/sync with actual dependencies; install intended package; launch and observe crash logs; verify all six native selections update details and gold highlight; switch critical-path view and back; verify depth/readability, resizing and model loading error; keep running60seconds after scene readiness; record real walkthrough. Do not claim emulator compatibility or publish an APK until these checks pass.

## Graph analysis and perturbation extension

General Kotlin input graphs now receive Tarjan SCC feedback diagnostics, earliest/latest starts, total slack and makespan. Duration buttons vary each selected task by5minutes within5-120 and recompute the bottleneck. Nine GLB variants include critical model/UI branches and their union. The feedback-edge toggle adds test-to-spec for SCC diagnostics, explicitly noting the injected edge is not drawn in the baseline model. Reset restores the example. Source features remain unbuilt and visually unverified.

Current checks: node --test tools/*.test.mjs passes16asset/data/oracle tests. Independent exhaustive path enumeration checks24UI-duration increments and matching critical-color variants.13KotlinJUnit cases are prepared but UNRUN. JS tests do not execute Kotlin. Added native controls need emulator readability/overflow checks.
