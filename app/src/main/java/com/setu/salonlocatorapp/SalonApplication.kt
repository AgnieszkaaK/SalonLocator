package com.setu.salonlocatorapp

import android.app.Application
import android.app.UiModeManager
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import com.setu.salonlocatorapp.models.SalonJSONStore

class SalonApplication : Application() {

    private companion object {
        const val DARK_MODE_KEY = "dark_mode"
    }

    // SharedPreferences stores small app settings such as the theme choice.
    private val themePreferences by lazy {
        getSharedPreferences("salon_settings", MODE_PRIVATE)
    }

    override fun onCreate() {
        super.onCreate()

        // Applies the saved theme before the first screen opens.
        applySavedTheme()

        // Loads the salon records from their JSON file.
        AppData.salons = SalonJSONStore(this)
    }

    fun setDarkMode(enabled: Boolean) {
        // Saves the switch setting for the next launch, then applies it now.
        themePreferences.edit().putBoolean(DARK_MODE_KEY, enabled).apply()
        applySavedTheme()
    }

    private fun applySavedTheme() {
        // A missing setting means the app still follows the phone's theme.
        if (!themePreferences.contains(DARK_MODE_KEY)) return

        val darkMode = themePreferences.getBoolean(DARK_MODE_KEY, false)

        // Android 12 and newer have an app-specific theme setting.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val mode = if (darkMode) UiModeManager.MODE_NIGHT_YES else UiModeManager.MODE_NIGHT_NO
            getSystemService(UiModeManager::class.java)?.setApplicationNightMode(mode)
        } else {
            // AppCompat applies the theme on the older Android versions the app supports.
            val mode = if (darkMode) {
                AppCompatDelegate.MODE_NIGHT_YES
            } else {
                AppCompatDelegate.MODE_NIGHT_NO
            }
            AppCompatDelegate.setDefaultNightMode(mode)
        }
    }
}