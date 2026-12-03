package com.setu.salonlocatorapp.models

import java.util.concurrent.atomic.AtomicLong
import timber.log.Timber

class SalonMemStore : SalonStore {

    private val salons = ArrayList<SalonModel>()
    private val lastId = AtomicLong(0L)

    override fun findAll(): List<SalonModel> {
        return salons
    }

    override fun create(salon: SalonModel) {
        salon.validate()
        salon.id = lastId.incrementAndGet()
        salons.add(salon)
        Timber.d("Memory store: created salon id=${salon.id}")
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
            Timber.d("Memory store: updated salon id=${salon.id}")
            true
        } else {
            false
        }
    }

    override fun delete(id: Long): Boolean {
        val foundSalon = findOne(id)

        return if (foundSalon != null) {
            salons.remove(foundSalon)
            Timber.d("Memory store: deleted salon id=$id")
            true
        } else {
            false
        }
    }

    override fun findOne(id: Long): SalonModel? {
        return salons.find { salon -> salon.id == id }
    }
}