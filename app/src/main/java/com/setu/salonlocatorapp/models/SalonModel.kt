package com.setu.salonlocatorapp.models

data class SalonModel(
    var id: Long = 0L,
    var name: String = "",
    var location: String = "",
    var price: Double = 0.0,
    var distanceKm: Double = 0.0,
    var visited: Boolean = false,
    var personalRating: Int = 0,
    var personalReview: String = "",
    var imageUri: String? = null,

// Stores the salon's position on the map
    var latitude: Double? = null,
    var longitude: Double? = null
) {
    fun validate() {
        require(name.isNotBlank()) {
            "Salon name is required."
        }
        require(location.isNotBlank()) {
            "Location is required."
        }
        require(price.isFinite() && price >= 0) {
            "Price must be 0 or more."
        }
        require(distanceKm.isFinite() && distanceKm >= 0) {
            "Distance must be 0 or more."
        }
    }
}