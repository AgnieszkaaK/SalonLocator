package com.setu.salonlocatorapp.models

import android.content.Context
import com.google.gson.Gson
import timber.log.Timber
import java.io.File
import java.util.concurrent.atomic.AtomicLong

// Based on SalonMemStore, with a JSON file to keep salons between app launches.
class SalonJSONStore(context: Context) : SalonStore {

    private val gson = Gson()

    // Keep salons.json in the app's private files folder.
    private val file = File(context.filesDir, "salons.json")
    private val salons = ArrayList<SalonModel>()
    private val lastId = AtomicLong(0L)

    init {
        // Load any saved salons as soon as the store is created.
        load()
    }

    override fun findAll(): List<SalonModel> {
        return salons
    }

    override fun create(salon: SalonModel) {
        salon.validate()

        // Give the new salon the next available ID before saving it.
        salon.id = lastId.incrementAndGet()
        salons.add(salon)
        save()

        Timber.d("JSON store: created salon id=${salon.id}")
    }

    override fun update(salon: SalonModel): Boolean {
        salon.validate()
        val foundSalon = findOne(salon.id)

        return if (foundSalon != null) {
            foundSalon.name = salon.name
            foundSalon.location = salon.location
            foundSalon.price = salon.price
            foundSalon.distanceKm = salon.distanceKm
            foundSalon.visited = salon.visited
            foundSalon.personalRating = salon.personalRating
            foundSalon.personalReview = salon.personalReview
            foundSalon.imageUri = salon.imageUri

            // Save both coordinates so the map shows the new pin after a restart.
            foundSalon.latitude = salon.latitude
            foundSalon.longitude = salon.longitude
            save()

            Timber.d("JSON store: updated salon id=${salon.id}")
            true
        } else {
            false
        }
    }

    override fun delete(id: Long): Boolean {
        val foundSalon = findOne(id)

        return if (foundSalon != null) {
            salons.remove(foundSalon)
            save()
            Timber.d("Memory store: deleted salon id=$id")
            true
        } else {
            false
        }
    }

    private fun save() {
        // Turn the whole list into JSON and replace the old file contents.
        val json = gson.toJson(salons)
        file.writeText(json)
    }

    private fun load() {
        // On the first launch, the list starts empty because there's no saved file yet.
        if (!file.exists()) {
            return
        }

        // Turn the saved JSON back into salon objects so the list can show them again.
        val json = file.readText()
        val savedSalons = gson.fromJson(json, Array<SalonModel>::class.java)
        salons.addAll(savedSalons)

        // Start from the highest saved ID so a new salon doesn't reuse an existing ID.
        for (salon in salons) {
            if (salon.id > lastId.get()) {
                lastId.set(salon.id)
            }
        }
    }

    override fun findOne(id: Long): SalonModel? {
        return salons.find { salon -> salon.id == id }
    }
}