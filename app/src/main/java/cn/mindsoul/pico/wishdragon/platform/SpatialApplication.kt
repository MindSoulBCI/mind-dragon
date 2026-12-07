package cn.mindsoul.pico.wishdragon.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import cn.mindsoul.pico.wishdragon.mainApp
import cn.mindsoul.pico.wishdragon.i18n.initAppLang

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initAppLang(this)
        launch(::mainApp)
    }
}
