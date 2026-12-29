package com.vivaankandhari.dependencyatlas

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.pico.spatial.ui.platform.stub.SpatialLaunchActivity

class LaunchActivity : SpatialLaunchActivity()
class AtlasApplication : Application() {
    override fun onCreate() { super.onCreate(); launch(::atlasApp) }
}
