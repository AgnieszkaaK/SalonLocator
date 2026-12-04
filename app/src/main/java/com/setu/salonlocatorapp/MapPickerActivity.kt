package com.setu.salonlocatorapp

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import androidx.core.content.ContextCompat
class MapPickerActivity : AppCompatActivity() {

    private lateinit var map: MapView

    // Keeps track of the selected location and its marker
    private var selectedPoint: GeoPoint? = null
    private var marker: Marker? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().userAgentValue = packageName
        setContentView(R.layout.activity_map_picker)

        // Sets up the map and allows pinch to zoom
        map = findViewById(R.id.map)
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)

        // Defaults to Waterford if no coordinates are provided
        val lat = intent.getDoubleExtra("latitude", 52.245954)
        val lon = intent.getDoubleExtra("longitude", -7.139539)
        val start = GeoPoint(lat, lon)

        map.controller.setZoom(18.0)
        map.controller.setCenter(start)

        setSelectedPoint(start)
        showExistingMarkers()
        // Lets the user select a location by tapping or holding the map
        val receiver = object : MapEventsReceiver {

            override fun singleTapConfirmedHelper(point: GeoPoint): Boolean {
                setSelectedPoint(point)
                return true
            }

            override fun longPressHelper(point: GeoPoint): Boolean {
                setSelectedPoint(point)
                return true
            }
        }

        // Lets markers handle taps before the map picks a new spot
        map.overlays.add(0, MapEventsOverlay(receiver))
        // Sends the selected coordinates back to the salon form
        findViewById<Button>(R.id.confirmLocationButton).setOnClickListener {
            val point = selectedPoint ?: return@setOnClickListener

            val result = intent
                .putExtra("latitude", point.latitude)
                .putExtra("longitude", point.longitude)

            setResult(Activity.RESULT_OK, result)
            finish()
        }
    }
    private fun setSelectedPoint(point: GeoPoint) {
        selectedPoint = point

        // Creates a marker if one doesn't already exist
        if (marker == null) {
            marker = Marker(map).apply {
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

                // Uses a pink marker for the selected location
                icon = ContextCompat.getDrawable(
                    this@MapPickerActivity,
                    R.drawable.ic_selected_location
                )
            }
            map.overlays.add(marker)
        }

        // Moves the marker to the selected location
        marker?.position = point
        // Uses the salon name if one has been entered
        marker?.title = intent.getStringExtra("title")
            ?.takeIf { it.isNotBlank() } ?: "Selected location"
        map.invalidate()
    }
    // Resumes the map when the user returns to the screen
    override fun onResume() {
        super.onResume()
        map.onResume()
    }

    // Pauses the map when the user leaves the screen
    override fun onPause() {
        map.onPause()
        super.onPause()
    }
    private fun showExistingMarkers() {
        val salons = AppData.salons.findAll()

        salons.forEach { salon ->

            // Skips salons that don't have a saved map location
            val latitude = salon.latitude ?: return@forEach
            val longitude = salon.longitude ?: return@forEach

            val point = GeoPoint(latitude, longitude)

            // Adds a marker for each saved salon
            val marker = Marker(map).apply {
                position = point
                title = salon.name
                snippet = salon.location
                setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_BOTTOM
                )
            }

            map.overlays.add(marker)
        }

        map.invalidate()
    }

}