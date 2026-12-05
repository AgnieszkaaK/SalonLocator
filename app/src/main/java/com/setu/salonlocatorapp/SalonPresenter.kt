package com.setu.salonlocatorapp

import com.setu.salonlocatorapp.models.SalonModel
import com.setu.salonlocatorapp.models.SalonStore

// Handles the save part of Add/Edit using the salon store we already have.
class SalonPresenter(private val salons: SalonStore) {

    // Sends a result back so Add/Edit can show the right message.
    enum class SaveResult {
        CREATED,
        UPDATED,
        NOT_FOUND
    }

    // Gets the details from the form and the ID of the salon being edited.
    // The create or update flow is based on the SETU Placemark MVP slides.
    fun save(salon: SalonModel, editingId: Long?): SaveResult {
        // Add/Edit uses -1L when it opens without a salon ID.
        if (editingId == null || editingId == -1L) {
            salons.create(salon)
            return SaveResult.CREATED
        }

        // Finds the saved salon first so we can keep the details that aren't on the form.
        val existingSalon = salons.findOne(editingId) ?: return SaveResult.NOT_FOUND

        // Starts with the saved salon so its ID, rating, review and visited status carry over.
        val updatedSalon = existingSalon.copy(
            // Replaces the details the user can change on Add/Edit.
            name = salon.name,
            location = salon.location,
            price = salon.price,
            distanceKm = salon.distanceKm,
            imageUri = salon.imageUri,

            // Keeps the old map pin if the form has no coordinates to save.
            latitude = salon.latitude ?: existingSalon.latitude,
            longitude = salon.longitude ?: existingSalon.longitude
        )

        // The store returns true if it finds and updates the salon.
        return if (salons.update(updatedSalon)) {
            SaveResult.UPDATED
        } else {
            SaveResult.NOT_FOUND
        }
    }
}