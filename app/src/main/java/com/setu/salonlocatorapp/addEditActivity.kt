package com.setu.salonlocatorapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.setu.salonlocatorapp.models.SalonModel
import timber.log.Timber
import android.widget.RatingBar
import android.net.Uri
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Intent

class AddEditActivity : AppCompatActivity() {

    //fields initialised when interface is created
    private lateinit var nameInput: EditText
    private lateinit var locationInput: EditText
    private lateinit var priceInput: EditText
    private lateinit var distanceInput: EditText

    private lateinit var personalRatingInput: RatingBar
    private lateinit var personalReviewInput: EditText
    private var editingId: Long? = null
    private lateinit var imagePreview: ImageView
    private var selectedImageUri: Uri? = null

    // Stores the coordinates selected from the map
    private var selectedLatitude: Double? = null
    private var selectedLongitude: Double? = null

    val imagePicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri != null) {
                // Keep access to the document URI for later use, when supported.
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) {
                    // Some providers may not grant persistable access.
                }

                selectedImageUri = uri
                imagePreview.setImageURI(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createUserInterface()
        // Gets the coordinates back from the map
        val mapPicker =

            registerForActivityResult(
                ActivityResultContracts.StartActivityForResult()
            ) { result ->
                if (result.resultCode == RESULT_OK) {
                    val data = result.data ?: return@registerForActivityResult

                    selectedLatitude = data.getDoubleExtra("latitude", 0.0)
                    selectedLongitude = data.getDoubleExtra("longitude", 0.0)
                    // Shows that a location has been selected
                    findViewById<Button>(R.id.buttonLoc).text = "✓ Location Selected"
                }

            }

        // if ID is missing, it means adding new salon
        editingId = intent.getLongExtra("id", -1L)
        // Opens the map so the user can select a salon location
        findViewById<Button>(R.id.buttonLoc).setOnClickListener {
            val intent = Intent(this, MapPickerActivity::class.java)

            // Opens the map at the previously selected location
            selectedLatitude?.let {
                intent.putExtra("latitude", it)
            }

            selectedLongitude?.let {
                intent.putExtra("longitude", it)
            }
            // Passes the salon name to the map
            intent.putExtra("title", nameInput.text.toString())
            mapPicker.launch(intent)
        }
        if (editingId != -1L) {
            findViewById<TextView>(R.id.formTitle).text = "Edit Salon"
            loadExistingSalon(editingId!!)
        }
    }

    private fun createUserInterface() {

        // layout settings are not defined in activityaddedit.xml
        setContentView(R.layout.activityaddedit)

        nameInput = findViewById(R.id.nameInput)
        locationInput = findViewById(R.id.locationInput)

        // XML inputType setting
        //requests numeric input (with possible decimal) for price
        priceInput = findViewById(R.id.priceInput)

        // distance is entered in kilometers
        distanceInput = findViewById(R.id.distanceInput)
        imagePreview = findViewById(R.id.imageViewAdd)

        findViewById<Button>(R.id.imagePickButton).setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        personalRatingInput =
            findViewById(R.id.ratingBar) //connects the rating and review to the controls in layout
        personalReviewInput = findViewById(R.id.reviewInput)

        val saveButton = findViewById<Button>(R.id.saveButton)

        //validates the form and saves when button is tapped
        saveButton.setOnClickListener {
            saveSalon()
        }

        val cancelButton = findViewById<Button>(R.id.cancelButton)

        //closes screen without saving
        cancelButton.setOnClickListener {
            finish()
        }
    }

    private fun loadExistingSalon(id: Long) {

        val salon = AppData.salons.findOne(id)

        if (salon == null) {
            Toast.makeText(
                this,
                "Salon not found",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        nameInput.setText(salon.name)
        locationInput.setText(salon.location)
        // Loads the saved coordinates when editing a salon
        selectedLatitude = salon.latitude
        selectedLongitude = salon.longitude

        if (selectedLatitude != null && selectedLongitude != null) {
            findViewById<Button>(R.id.buttonLoc).text = "✓ Location Selected"
        }
        priceInput.setText(salon.price.toString())
        distanceInput.setText(salon.distanceKm.toString())
        personalRatingInput.rating =
            salon.personalRating.toFloat() //sets stars to save rating. Ratingbar needs a float
        personalReviewInput.setText(salon.personalReview)
        selectedImageUri = salon.imageUri?.let { Uri.parse(it) }

        if (selectedImageUri != null) {
            imagePreview.setImageURI(selectedImageUri)
        } else {
            imagePreview.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    private fun saveSalon() { //reads text and removes any spaces from start or end
        val name = nameInput.text.toString().trim()
        val location = locationInput.text.toString().trim()
        // reads the selected stars and personal review
        val personalRating = personalRatingInput.rating.toInt()
        val personalReview = personalReviewInput.text.toString().trim()
        if (name.isEmpty()) {
            nameInput.error = "Salon name is required" //show error is nothing entered
            return
        }

        if (location.isEmpty()) {
            locationInput.error = "Location is required"
            return
        }

        val price = priceInput.text.toString().toDoubleOrNull() // converts price to double

        if (price == null || !price.isFinite() || price < 0) { // checks that the number is not infinity or not a number or invalid numbers
            priceInput.error = "Enter a valid price of 0 or more"
            return
        }

        val distance = distanceInput.text.toString().toDoubleOrNull()

        if (distance == null || !distance.isFinite() || distance < 0) {
            distanceInput.error = "Enter a valid distance of 0 or more"
            return
        }
        try {
        if (editingId == null || editingId == -1L) {
                val salon = SalonModel(
                    name = name,
                    location = location,
                    price = price,
                    distanceKm = distance,
                    personalRating = personalRating,
                    personalReview = personalReview,
                    imageUri = selectedImageUri?.toString(),

                    // Saves the location selected on the map
                    latitude = selectedLatitude,
                    longitude = selectedLongitude
                )

                AppData.salons.create(salon) //add salon to shared in-memory store
                Timber.d("Created salon id=${salon.id}")

                Toast.makeText( //confirm success and return to the previous screen
                    this,
                    "Salon created",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                val existingSalon =
                    AppData.salons.findOne(editingId!!) // finds the saved salon so editing its details keeps its visited status, rating and review

                if (existingSalon == null) {
                    Toast.makeText(
                        this,
                        "Salon not found",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                    return
                }

                // keeps the same ID and preserves fields not edited by this form
                val salon = SalonModel(
                    id = editingId!!,
                    name = name,
                    location = location,
                    price = price,
                    distanceKm = distance,
                    visited = existingSalon.visited,
                    personalRating = personalRating,
                    personalReview = personalReview,
                    imageUri = selectedImageUri?.toString(),

                    // Keeps the existing location unless a new one is selected
                    latitude = selectedLatitude ?: existingSalon.latitude,
                    longitude = selectedLongitude ?: existingSalon.longitude
                )

                AppData.salons.update(salon)
                Timber.d("Updated salon id=${salon.id}")

                Toast.makeText(
                    this,
                    "Salon updated",
                    Toast.LENGTH_SHORT
                ).show()
            }

            finish()

        } catch (e: IllegalArgumentException) {
            Toast.makeText(
                this,
                e.message ?: "Please check the entered values.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}