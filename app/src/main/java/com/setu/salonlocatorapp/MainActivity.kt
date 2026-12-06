package com.setu.salonlocatorapp

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import com.google.android.material.switchmaterial.SwitchMaterial
import timber.log.Timber

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (Timber.treeCount == 0) {
            Timber.plant(Timber.DebugTree())
        }

        val drawer = findViewById<DrawerLayout>(R.id.mainDrawer)
        val navigation = findViewById<NavigationView>(R.id.salonNavigationView)
        val darkModeSwitch = navigation.menu.findItem(R.id.drawerDarkMode).actionView as SwitchMaterial

        // The switch should already be on if the app opens in dark mode.
        val currentMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        darkModeSwitch.isSaveEnabled = false
        darkModeSwitch.isChecked = currentMode == Configuration.UI_MODE_NIGHT_YES

        // SalonApplication changes the theme and remembers the choice for next time.
        darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            (application as SalonApplication).setDarkMode(isChecked)
        }

        findViewById<ImageButton>(R.id.openDrawerButton).setOnClickListener {
            drawer.openDrawer(GravityCompat.START)
        }

        findViewById<Button>(R.id.viewSalonsButton).setOnClickListener {
            openSalonList()
        }

        navigation.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.drawerViewSalons -> openSalonList()
                R.id.drawerAddSalon -> startActivity(Intent(this, AddEditActivity::class.java))
                R.id.drawerReviewSalon -> openSalonList(reviewMode = true)
                R.id.drawerViewSalonMap -> startActivity(Intent(this, MapListActivity::class.java))
                R.id.drawerDarkMode -> {
                    // Tapping the words “Dark mode” works too.
                    darkModeSwitch.toggle()
                    return@setNavigationItemSelectedListener true
                }
                else -> return@setNavigationItemSelectedListener false
            }

            // Close the drawer so it’s tucked away when the user comes back.
            drawer.closeDrawer(GravityCompat.START)
            true
        }
    }

    private fun openSalonList(reviewMode: Boolean = false) {
        // Both options use the same list. Review mode opens the review for the selected salon.
        val listIntent = Intent(this, SalonListActivity::class.java)
        listIntent.putExtra("reviewMode", reviewMode)
        startActivity(listIntent)
    }
}