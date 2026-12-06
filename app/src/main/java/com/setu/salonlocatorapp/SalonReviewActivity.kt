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

        // The list passes the ID of the salon that was tapped.
        val salonId = intent.getLongExtra("id", -1L)
        val salon = AppData.salons.findOne(salonId)

        if (salon == null) {
            Toast.makeText(this, "Salon not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val ratingInput = findViewById<RatingBar>(R.id.reviewRatingInput)
        val reviewInput = findViewById<EditText>(R.id.reviewTextInput)

        // Fill in the stars and text from the last saved review.
        ratingInput.rating = salon.personalRating.toFloat()
        reviewInput.setText(salon.personalReview)

        findViewById<Button>(R.id.saveReviewButton).setOnClickListener {
            // Copy the salon so changing the review keeps its other details.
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
            // Any changes made on this screen are discarded when Back is tapped.
            finish()
        }
    }
}