package com.kurdautolink.app

import android.app.Application
import android.content.Intent
import com.kurdautolink.app.core.DiagLog
import com.kurdautolink.app.core.Prefs
import com.kurdautolink.app.core.CarProfiles
import com.kurdautolink.app.core.CarConnection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import com.kurdautolink.app.core.Lang
import com.kurdautolink.app.core.Looks

/**
 * Application entry point holding global preferences, vehicle profiles,
 * an app-wide coroutine scope, and MediaProjection screen-mirroring consent state.
 */
class FTApp : Application() {
    /** Active vehicle profile preferences; updated whenever the user switches cars. */
    lateinit var prefs: Prefs
        private set
    /** Manager for saved vehicle profiles and active-profile selection. */
    lateinit var cars: CarProfiles
        private set
    /** Application-scoped coroutine scope backed by a [SupervisorJob] so child failures stay isolated. */
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    /** Result code returned by Android's MediaProjection consent prompt. */
    @Volatile var mirrorResultCode: Int = 0
    /** Token Intent returned by Android's MediaProjection consent prompt. */
    @Volatile var mirrorData: Intent? = null
    /** Emits `true` once screen-mirroring consent has been granted for this process. */
    val mirrorGranted = MutableStateFlow(false)

    override fun onCreate() {
        super.onCreate()
        instance = this
        prefs = Prefs(this)
        Lang.init(prefs)
        Looks.init(prefs)
        com.kurdautolink.app.core.PhoneStyle.init(prefs)
        DiagLog.attach(getExternalFilesDir("logs"))
        // Log uncaught exceptions to DiagLog before delegating to the system handler.
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching { DiagLog.crash(thread, error) }
            previous?.uncaughtException(thread, error)
        }
        com.kurdautolink.app.supercast.SuperCast.freshToken()
        com.kurdautolink.app.ui.car.CarStyles.reload()
        cars = CarProfiles(this, prefs,
            canSwitch = { !CarConnection.isBusy },
            onSelected = { selected ->
                prefs = selected
                com.kurdautolink.app.core.CarAudioBus.guidance = selected.guidanceMode
                com.kurdautolink.app.ui.car.CarStyles.reload()
                com.kurdautolink.app.core.Analytics.refreshProfile(this)
            },
            onDeleted = { id ->
                com.kurdautolink.app.iccoa.IccoaVehicleStores.clear(this, id)
                com.kurdautolink.app.ui.car.CarStyles.photoFile(this, id).delete()
            })
        com.kurdautolink.app.ui.car.CarStyles.watchDayNight(scope)
        com.kurdautolink.app.core.Analytics.init(this)
        val version = runCatching { packageManager.getPackageInfo(packageName, 0).versionName }.getOrNull()?.takeIf { it.isNotBlank() } ?: "unknown"
        val chip = if (android.os.Build.VERSION.SDK_INT >= 31) "${android.os.Build.SOC_MANUFACTURER} ${android.os.Build.SOC_MODEL}" else android.os.Build.HARDWARE
        DiagLog.i("App", "FT application ready | version=$version")
        DiagLog.i("App", "Device environment identified | manufacturer=${android.os.Build.MANUFACTURER} model=${android.os.Build.MODEL} device=${android.os.Build.DEVICE} android=${android.os.Build.VERSION.RELEASE} sdk=${android.os.Build.VERSION.SDK_INT} chip=$chip build=${android.os.Build.DISPLAY}")
        // Defer disk/root initialization off the main thread during app startup.
        scope.launch(Dispatchers.IO) {
            com.kurdautolink.app.aa.AaInstaller.forgetOldCopy(this@FTApp)
            if (com.kurdautolink.app.core.Root.ensure()) com.kurdautolink.app.core.RootPrep.grants(this@FTApp)
            com.kurdautolink.app.core.AutoBackup.trigger(this@FTApp, com.kurdautolink.app.core.AutoBackup.Trigger.APP_START)
        }
    }

    companion object {
        /** Singleton [FTApp] instance initialized in [onCreate]. */
        lateinit var instance: FTApp
            private set
    }
}



