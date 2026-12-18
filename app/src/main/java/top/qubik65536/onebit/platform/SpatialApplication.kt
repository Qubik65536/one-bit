package top.qubik65536.onebit.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import top.qubik65536.onebit.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
