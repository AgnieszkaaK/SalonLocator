package com.setu.salonlocatorapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import timber.log.Timber

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (Timber.treeCount == 0) {
            Timber.plant(Timber.DebugTree())
        }

        val viewSalonsButton = findViewById<Button>(R.id.viewSalonsButton)
        val reviewSalonsButton = findViewById<Button>(R.id.reviewSalonsButton)
        val addSalonButton = findViewById<Button>(R.id.addSalonButton)

        viewSalonsButton.setOnClickListener {
            startActivity(Intent(this, SalonListActivity::class.java))
        }
        findViewById<Button>(R.id.viewSalonMapButton).setOnClickListener {
            startActivity(Intent(this, MapListActivity::class.java))
        }
        reviewSalonsButton.setOnClickListener {
            val reviewListIntent = Intent(this, SalonListActivity::class.java)
            reviewListIntent.putExtra("reviewMode", true)
            startActivity(reviewListIntent)
        }

        addSalonButton.setOnClickListener {
            startActivity(Intent(this, AddEditActivity::class.java))
        }
    }
}