package com.kurdautolink.app.core

/**
 * Local diagnostics hook. Kurd Auto Link deliberately does not ship analytics or
 * third-party telemetry. Calls remain available to the UI so diagnostics stay
 * local and the transport code does not need to know about reporting policy.
 */
object Analytics {
    fun init(app: com.kurdautolink.app.FTApp) {
        DiagLog.i("Analytics", "Remote analytics disabled; events stay on device")
    }
    fun apply(enabled: Boolean) = Unit
    fun screen(name: String) = Unit
    fun log(name: String, vararg params: Pair<String, Any?>) {
        if (name.isNotBlank()) DiagLog.i("Event", name)
    }
    fun prop(name: String, value: String?) = Unit
    fun refreshProfile(context: android.content.Context = com.kurdautolink.app.FTApp.instance) = Unit
}


