package com.setu.salonlocatorapp

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.setu.salonlocatorapp.models.SalonModel
import timber.log.Timber

class SalonAdapter(
    private var salons: List<SalonModel>,
    private val listener: OnSalonListener
) : RecyclerView.Adapter<SalonAdapter.SalonViewHolder>() {

    // Keep references to the views in each row so they can be filled in again as the list scrolls.
    class SalonViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val markImage: ImageView = itemView.findViewById(R.id.markImage)
        val nameText: TextView = itemView.findViewById(R.id.nameText)
        val locationText: TextView = itemView.findViewById(R.id.locationText)
        val detailsText: TextView = itemView.findViewById(R.id.detailsText)
        val personalRatingText: TextView = itemView.findViewById(R.id.personalRatingText)
        val personalReviewText: TextView = itemView.findViewById(R.id.personReviewText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SalonViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.salon_item, parent, false)

        return SalonViewHolder(view)
    }

    override fun onBindViewHolder(holder: SalonViewHolder, position: Int) {
        val salon = salons[position]
        val imageUri = salon.imageUri?.let { Uri.parse(it) }

        // Set the image every time so a reused row doesn't keep another salon's photo.
        if (imageUri != null) {
            holder.markImage.setImageURI(imageUri)
        } else {
            holder.markImage.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        holder.nameText.text = "${salon.id}: ${salon.name}"
        holder.locationText.text = salon.location
        holder.detailsText.text = "Price: €${salon.price}, Distance: ${salon.distanceKm} km"

        // A rating of zero means the salon hasn't been rated yet.
        holder.personalRatingText.text =
            if (salon.personalRating > 0) {
                "Your rating: ${salon.personalRating}/5"
            } else {
                "Not rated yet"
            }

        // Hide the review when it's blank and show it again when the row has a review.
        holder.personalReviewText.text = salon.personalReview
        holder.personalReviewText.visibility =
            if (salon.personalReview.isBlank()) {
                View.GONE
            } else {
                View.VISIBLE
            }

        // The list screen decides what to do when a salon is tapped or held.
        holder.itemView.setOnClickListener {
            Timber.d("Salon tapped id=${salon.id}")
            listener.onSalonClick(salon)
        }

        holder.itemView.setOnLongClickListener {
            Timber.d("Salon long-pressed id=${salon.id}")
            listener.onSalonLongClick(salon)
        }
    }

    override fun getItemCount(): Int {
        return salons.size
    }

    fun updateSalons(newSalons: List<SalonModel>) {
        // Refresh the rows when the list changes, such as after sorting or filtering.
        salons = newSalons
        notifyDataSetChanged()
    }
}