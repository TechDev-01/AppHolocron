package com.steban.holocron

import android.app.Application
import com.steban.holocron.di.AppContainer

/**
 * Application que mantiene vivo el contenedor de dependencias.
 * Está registrada en AndroidManifest.xml con android:name=".HolocronApp".
 */
class HolocronApp : Application() {
    val container = AppContainer()
}
