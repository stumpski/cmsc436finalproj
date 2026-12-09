package com.example.finalproj

import android.content.Intent
import android.location.Address
import android.location.Geocoder
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import java.util.Locale

class ConcertDetailsActivity : AppCompatActivity(), OnMapReadyCallback {
    private val concertModel: ConcertModel = ConcertModel()
    private val reviewModel: ReviewModel = ReviewModel()
    private val authModel: AuthModel = AuthModel()
    private var concert: Concert? = null
    private var map: GoogleMap? = null
    private var concertId: String = ""
    private var mapStarted: Boolean = false
    private var reviewRequest: Int = 0
    private lateinit var averageText: TextView
    private lateinit var reviewContainer: LinearLayout
    private lateinit var mapStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_concert_details)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detailsRoot)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        concertId = intent.getStringExtra(WriteReviewActivity.EXTRA_CONCERT_ID) ?: ""
        if (concertId.isEmpty()) {
            Toast.makeText(this, "No concert selected", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        averageText = findViewById<TextView>(R.id.detailsAverage)
        reviewContainer = findViewById<LinearLayout>(R.id.detailsReviews)
        mapStatus = findViewById<TextView>(R.id.detailsMapStatus)
        val reviewButton = findViewById<Button>(R.id.detailsReviewButton)
        // Disables the review button until the concert has loaded.
        reviewButton.isEnabled = false
        findViewById<Button>(R.id.detailsBackButton).setOnClickListener { finish() }

        // Opens the review screen and passes the concert information.
        reviewButton.setOnClickListener {
            val selected = concert
            if (selected != null) {
                val intent = Intent(this, WriteReviewActivity::class.java)
                intent.putExtra(WriteReviewActivity.EXTRA_CONCERT_ID, concertId)
                intent.putExtra(WriteReviewActivity.EXTRA_CONCERT_TITLE, "${selected.artist} · ${selected.venue}")
                startActivity(intent)
            }
        }

        val fragment = supportFragmentManager.findFragmentById(R.id.detailsMap) as SupportMapFragment
        fragment.getMapAsync(this)
        concertModel.getConcert(concertId) { result ->
            if (isFinishing || isDestroyed) return@getConcert
            if (result == null) {
                Toast.makeText(this, "Unable to load concert", Toast.LENGTH_SHORT).show()
                finish()
            }
            else {
                concert = result
                findViewById<TextView>(R.id.detailsArtist).text = result.artist
                findViewById<TextView>(R.id.detailsVenue).text = result.venue
                findViewById<TextView>(R.id.detailsLocation).text = result.location
                findViewById<TextView>(R.id.detailsDate).text = result.date
                reviewButton.isEnabled = true
                showVenue()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (concertId.isNotEmpty() && !isFinishing) loadReviews()
    }

    // Loads reviews and calculates the concert’s average rating.
    private fun loadReviews() {
        reviewRequest++
        val currentRequest: Int = reviewRequest
        reviewContainer.removeAllViews()
        averageText.text = "Loading reviews..."
        reviewModel.getConcertReviews(concertId) { reviews ->
            if (currentRequest != reviewRequest || isFinishing || isDestroyed) return@getConcertReviews
            if (reviews == null) {
                averageText.text = "Unable to load reviews"
            }
            else if (reviews.isEmpty()) {
                averageText.text = "No reviews yet"
            }
            else {
                var total: Float = 0f
                // Creates a view for each review and adds it to the review container.
                for (review in reviews) {
                    total += review.rating
                    val row = layoutInflater.inflate(R.layout.discovery_review_item, reviewContainer, false)
                    val name = row.findViewById<TextView>(R.id.discoveryReviewer)
                    name.text = "Community member"
                    row.findViewById<TextView>(R.id.discoveryReviewRating).text = String.format(Locale.US, "%.1f / 5", review.rating)
                    row.findViewById<TextView>(R.id.discoveryReviewComment).text = review.comment.ifBlank { "No written comment" }
                    reviewContainer.addView(row)
                    if (review.userId.isNotEmpty()) {
                        authModel.getUsername(review.userId) { username ->
                            if (!isDestroyed && currentRequest == reviewRequest && !username.isNullOrBlank()) {
                                name.text = username
                            }
                        }
                    }
                }
                // Displays average rating and num of reviews
                averageText.text = String.format(Locale.US, "Average rating: %.1f / 5 (%d reviews)", total / reviews.size, reviews.size)
            }
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        showVenue()
    }

    private fun showVenue() {
        val selected: Concert = concert ?: return
        if (map == null || mapStarted) return
        mapStarted = true
        // Waits for the map and prevents placing the venue more than once.
        if (selected.latitude != 0.0 || selected.longitude != 0.0) {
            placeMarker(selected.latitude, selected.longitude)
        }
        else if (Build.VERSION.SDK_INT >= 33 && Geocoder.isPresent()) {
            mapStatus.text = "Looking up venue..."
            val coder = Geocoder(this)
            try {
                coder.getFromLocationName("${selected.venue}, ${selected.location}", 1, GeocodingHandler())
            }
            catch (e: Exception) {
                mapStatus.text = "Venue coordinates unavailable"
            }
        }
        else {
            mapStatus.text = "Venue coordinates unavailable"
        }
    }

    // Places a marker at the venue and moves the camera to its location.
    private fun placeMarker(latitude: Double, longitude: Double) {
        val googleMap: GoogleMap = map ?: return
        val selected: Concert = concert ?: return
        val point = LatLng(latitude, longitude)
        googleMap.addMarker(MarkerOptions().position(point).title(selected.venue))
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(point, 15f))
        mapStatus.text = selected.venue
    }

    @androidx.annotation.RequiresApi(33)
    inner class GeocodingHandler : Geocoder.GeocodeListener {
        override fun onGeocode(addresses: List<Address>) {
            runOnUiThread {
                if (!isFinishing && !isDestroyed) {
                    if (addresses.isNotEmpty() && addresses[0].hasLatitude() && addresses[0].hasLongitude()) {
                        placeMarker(addresses[0].latitude, addresses[0].longitude)
                    }
                    else mapStatus.text = "Venue coordinates unavailable"
                }
            }
        }
        override fun onError(errorMessage: String?) {
            runOnUiThread {
                if (!isFinishing && !isDestroyed) mapStatus.text = "Venue coordinates unavailable"
            }
        }
    }
}