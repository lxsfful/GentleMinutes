package com.lx.gentleminutes

import android.app.Application

class GentleMinutesApplication : Application() {
    val appContainer: AppContainer by lazy { AppContainer(this) }
}
