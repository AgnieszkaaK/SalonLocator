package com.setu.salonlocatorapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CompoundButton
import android.widget.Spinner
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.setu.salonlocatorapp.models.SalonModel
import timber.log.Timber

class SalonListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: SalonAdapter
    private lateinit var ratingFilterSwitch: CompoundButton
    private lateinit var sortSpinner: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_salon_list)

        recyclerView = findViewById(R.id.SalonRecyclerView)
        sortSpinner = findViewById(R.id.sortSpinner)

        val sortOptions = listOf(
            "Sort by",
            "Name: A–Z",
            "Rating: highest first"
        )

        val sortAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            sortOptions
        )
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        sortSpinner.adapter = sortAdapter

        // Changing the sort order or the rating switch refreshes the same list.
        sortSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                refreshSalons()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        ratingFilterSwitch = findViewById(R.id.ratingFilterSwitch)
        ratingFilterSwitch.setOnCheckedChangeListener { _, _ ->
            refreshSalons()
        }

        // A tap opens the salon. Holding the card brings up the delete prompt.
        adapter = SalonAdapter(
            salons = AppData.salons.findAll(),
            listener = object : OnSalonListener {
                override fun onSalonClick(salon: SalonModel) {
                    editSalon(salon)
                }

                override fun onSalonLongClick(salon: SalonModel): Boolean {
                    deleteSalon(salon)
                    return true
                }
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        val returnButton = findViewById<Button>(R.id.returnButton)
        returnButton.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()

        // Pick up any changes made on the edit or review screen when the user comes back.
        if (::adapter.isInitialized) {
            refreshSalons()
        }
    }

    private fun refreshSalons() {
        val salons = AppData.salons.findAll()

        // With the filter on, only salons rated four stars or higher are shown.
        val filteredSalons = if (ratingFilterSwitch.isChecked) {
            salons.filter { it.personalRating >= 4 }
        } else {
            salons
        }

        // Sort the filtered list. The default option keeps the order from the salon store.
        val sortedSalons = when (sortSpinner.selectedItemPosition) {
            1 -> filteredSalons.sortedBy { it.name.lowercase() }
            2 -> filteredSalons.sortedByDescending { it.personalRating }
            else -> filteredSalons
        }

        adapter.updateSalons(sortedSalons)
    }

    private fun editSalon(salon: SalonModel) {
        Timber.d("Editing salon id=${salon.id}, name=${salon.name}")

        // The menu option used to open the list decides which screen a tap opens.
        val destination = if (intent.getBooleanExtra("reviewMode", false)) {
            SalonReviewActivity::class.java
        } else {
            AddEditActivity::class.java
        }

        // Pass the ID so the next screen knows exactly which salon was tapped.
        val salonIntent = Intent(this, destination)
        salonIntent.putExtra("id", salon.id)
        startActivity(salonIntent)
    }

    private fun deleteSalon(salon: SalonModel) {
        // AI helped with choosing AlertDialog.Builder and explaining the confirmation callbacks.
        AlertDialog.Builder(this)
            .setTitle("Delete salon?")
            .setMessage("Delete ${salon.name}?")
            .setPositiveButton("Delete") { _, _ ->
                // Keep the current filter and sort order when refreshing after a delete.
                AppData.salons.delete(salon.id)
                refreshSalons()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}