package com.setu.salonlocatorapp

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.setu.salonlocatorapp.models.SalonModel
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker

class MapListActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private lateinit var salonName: TextView
    private lateinit var salonLocation: TextView
    private lateinit var salonPhoto: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        Configuration.getInstance().userAgentValue = packageName
        setContentView(R.layout.activity_map_list)

        // Keep the map and buttons clear of the phone's status and navigation bars.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        mapView = findViewById(R.id.mapList)
        salonName = findViewById(R.id.mapTitleText)
        salonLocation = findViewById(R.id.mapDescText)
        salonPhoto = findViewById(R.id.mapImageView)

        findViewById<Button>(R.id.backFromMapButton).setOnClickListener {
            finish()
        }

        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        mapView.overlays.add(CopyrightOverlay(this))

        loadMarkers()
    }

    private fun loadMarkers() {
        var firstPoint: GeoPoint? = null

        for (salon in AppData.salons.findAll()) {
            // A salon needs both coordinates before it can have a pin.
            val latitude = salon.latitude ?: continue
            val longitude = salon.longitude ?: continue
            val point = GeoPoint(latitude, longitude)

            if (firstPoint == null) {
                firstPoint = point
            }

            val marker = Marker(mapView)
            marker.position = point
            marker.title = salon.name
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

            // Tapping a pin updates the details panel below the map.
            marker.setOnMarkerClickListener { _, _ ->
                showSalonDetails(salon)
                true
            }

            mapView.overlays.add(marker)
        }

        // Start at the first saved pin. If there are no pins yet, start in Waterford.
        mapView.controller.setZoom(17.0)
        mapView.controller.setCenter(firstPoint ?: GeoPoint(52.245954, -7.139539))
        mapView.invalidate()
    }

    private fun showSalonDetails(salon: SalonModel) {
        salonName.text = salon.name
        salonLocation.text = salon.location

        // Clear the last photo if the salon that was tapped has none.
        val photoUri = salon.imageUri
        if (photoUri.isNullOrBlank()) {
            salonPhoto.setImageDrawable(null)
        } else {
            salonPhoto.setImageURI(Uri.parse(photoUri))
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        mapView.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        // Release the map's resources when this screen closes.
        mapView.onDetach()
        super.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()

        // Free up memory by clearing the cached map tiles.
        mapView.tileProvider.clearTileCache()
        mapView.invalidate()
    }
}