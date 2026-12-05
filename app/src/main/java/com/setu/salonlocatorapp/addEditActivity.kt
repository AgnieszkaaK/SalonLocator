package com.setu.salonlocatorapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.setu.salonlocatorapp.models.SalonModel
import timber.log.Timber

class AddEditActivity : AppCompatActivity() {

    private lateinit var nameInput: EditText
    private lateinit var locationInput: EditText
    private lateinit var priceInput: EditText
    private lateinit var distanceInput: EditText
    private lateinit var imagePreview: ImageView

    private var editingId: Long? = null

    // Uses the same salon store as the rest of the app.
    private val presenter by lazy { SalonPresenter(AppData.salons) }

    private var selectedImageUri: Uri? = null

    // Stores the coordinates selected on the map.
    private var selectedLatitude: Double? = null
    private var selectedLongitude: Double? = null

    val imagePicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri != null) {
                try {
                    // Keeps access to the photo so it can still load later.
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) {
                    // Some providers only give temporary access to the photo.
                }

                selectedImageUri = uri
                imagePreview.setImageURI(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createUserInterface()

        // Gets the coordinates back from the map after a location is picked.
        val mapPicker =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == RESULT_OK) {
                    val data = result.data ?: return@registerForActivityResult

                    selectedLatitude = data.getDoubleExtra("latitude", 0.0)
                    selectedLongitude = data.getDoubleExtra("longitude", 0.0)
                    findViewById<Button>(R.id.buttonLoc).text = "✓ Location Selected"
                }
            }

        // A missing ID means this screen was opened to add a salon.
        val salonId = intent.getLongExtra("id", -1L)
        editingId = salonId

        findViewById<Button>(R.id.buttonLoc).setOnClickListener {
            val mapIntent = Intent(this, MapPickerActivity::class.java)

            // Opens the map at the previous location if one was already picked.
            selectedLatitude?.let {
                mapIntent.putExtra("latitude", it)
            }

            selectedLongitude?.let {
                mapIntent.putExtra("longitude", it)
            }

            mapIntent.putExtra("title", nameInput.text.toString())
            mapPicker.launch(mapIntent)
        }

        if (salonId != -1L) {
            findViewById<TextView>(R.id.formTitle).text = "Edit Salon"
            loadExistingSalon(salonId)
        }
    }

    private fun createUserInterface() {
        setContentView(R.layout.activityaddedit)

        nameInput = findViewById(R.id.nameInput)
        locationInput = findViewById(R.id.locationInput)
        priceInput = findViewById(R.id.priceInput)
        distanceInput = findViewById(R.id.distanceInput)
        imagePreview = findViewById(R.id.imageViewAdd)

        findViewById<Button>(R.id.imagePickButton).setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        findViewById<Button>(R.id.saveButton).setOnClickListener {
            saveSalon()
        }

        findViewById<Button>(R.id.cancelButton).setOnClickListener {
            finish()
        }
    }

    private fun loadExistingSalon(id: Long) {
        val salon = AppData.salons.findOne(id)

        if (salon == null) {
            Toast.makeText(this, "Salon not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        nameInput.setText(salon.name)
        locationInput.setText(salon.location)
        priceInput.setText(salon.price.toString())
        distanceInput.setText(salon.distanceKm.toString())

        // Loads the saved coordinates so the location can be changed on the map.
        selectedLatitude = salon.latitude
        selectedLongitude = salon.longitude

        if (selectedLatitude != null && selectedLongitude != null) {
            findViewById<Button>(R.id.buttonLoc).text = "✓ Location Selected"
        }

        selectedImageUri = salon.imageUri?.let { Uri.parse(it) }

        if (selectedImageUri != null) {
            imagePreview.setImageURI(selectedImageUri)
        } else {
            imagePreview.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    private fun saveSalon() {
        // Trims spaces from the start and end of both text fields.
        val name = nameInput.text.toString().trim()
        val location = locationInput.text.toString().trim()

        if (name.isEmpty()) {
            nameInput.error = "Salon name is required"
            return
        }

        if (location.isEmpty()) {
            locationInput.error = "Location is required"
            return
        }

        // Checks that the price and distance are valid numbers and are at least zero.
        val price = priceInput.text.toString().toDoubleOrNull()
        if (price == null || !price.isFinite() || price < 0) {
            priceInput.error = "Enter a valid price of 0 or more"
            return
        }

        val distance = distanceInput.text.toString().toDoubleOrNull()
        if (distance == null || !distance.isFinite() || distance < 0) {
            distanceInput.error = "Enter a valid distance of 0 or more"
            return
        }

        // Puts the form details, photo and map pin together before sending them to the presenter.
        val salon = SalonModel(
            name = name,
            location = location,
            price = price,
            distanceKm = distance,
            imageUri = selectedImageUri?.toString(),
            latitude = selectedLatitude,
            longitude = selectedLongitude
        )

        try {
            // The presenter saves the salon and tells the screen which message to show.
            val message = when (presenter.save(salon, editingId)) {
                SalonPresenter.SaveResult.CREATED -> {
                    Timber.d("Created salon id=${salon.id}")
                    "Salon created"
                }

                SalonPresenter.SaveResult.UPDATED -> {
                    Timber.d("Updated salon id=$editingId")
                    "Salon updated"
                }

                SalonPresenter.SaveResult.NOT_FOUND -> "Salon not found"
            }

            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            finish()
        } catch (e: IllegalArgumentException) {
            // Keeps the form open so the user can fix the value that caused the error.
            Toast.makeText(
                this,
                e.message ?: "Please check the entered values.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}