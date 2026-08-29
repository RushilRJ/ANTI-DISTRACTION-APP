package com.antiphone.app.domain.blocking

object Allowlist {
    const val SELF = "com.antiphone.app"

    private val always = setOf(
        SELF,
        "android",
        "com.android.systemui",
        "com.android.phone",
        "com.android.server.telecom",
        "com.android.dialer",
        "com.google.android.dialer",
        "com.android.emergency",
        "com.android.incallui",
        "com.google.android.permissioncontroller",
        "com.android.permissioncontroller",
        "com.google.android.packageinstaller",
        "com.android.packageinstaller",
        "com.android.settings",
        "com.android.bluetooth",
        "com.google.android.gms",
        "com.android.intentresolver",
        "com.google.android.inputmethod.latin",
        "com.android.inputmethod.latin",
    )

    fun isProtected(packageName: String): Boolean {
        if (packageName in always) return true
        if (packageName.startsWith("com.android.system")) return true
        return false
    }
}
