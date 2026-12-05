package com.setu.salonlocatorapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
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
                else -> return@setNavigationItemSelectedListener false
            }

            // Closes the drawer so the home screen is clear when the user comes back.
            drawer.closeDrawer(GravityCompat.START)
            true
        }
    }

    private fun openSalonList(reviewMode: Boolean = false) {
        // Review mode tells the list to open the review screen when a salon is tapped.
        val listIntent = Intent(this, SalonListActivity::class.java)
        listIntent.putExtra("reviewMode", reviewMode)
        startActivity(listIntent)
    }
}