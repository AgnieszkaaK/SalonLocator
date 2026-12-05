package com.setu.salonlocatorapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RatingBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SalonReviewActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_salon_review)

        val salonId = intent.getLongExtra("id", -1L)
        val salon = AppData.salons.findOne(salonId)

        if (salon == null) {
            Toast.makeText(this, "Salon not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val ratingInput = findViewById<RatingBar>(R.id.reviewRatingInput)
        val reviewInput = findViewById<EditText>(R.id.reviewTextInput)

        // Shows the review already saved for this salon
        ratingInput.rating = salon.personalRating.toFloat()
        reviewInput.setText(salon.personalReview)

        findViewById<Button>(R.id.saveReviewButton).setOnClickListener {
            // Updates the rating and review on the existing salon
            val updatedSalon = salon.copy(
                personalRating = ratingInput.rating.toInt(),
                personalReview = reviewInput.text.toString().trim()
            )

            if (AppData.salons.update(updatedSalon)) {
                finish()
            } else {
                Toast.makeText(this, "Could not save review", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.backFromReviewButton).setOnClickListener {
            finish()
        }
    }
}