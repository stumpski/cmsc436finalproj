package com.example.finalproj

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeActivity : AppCompatActivity() {
    private val concertModel: ConcertModel = ConcertModel()
    private val reviewModel: ReviewModel = ReviewModel()
    private lateinit var preferencesModel: PreferencesModel
    private lateinit var searchInput: EditText
    private lateinit var sortSpinner: Spinner
    private lateinit var filterSpinner: Spinner
    private lateinit var status: TextView
    private lateinit var adView: AdView
    private lateinit var adapter: ArrayAdapter<String>

    private val concerts: ArrayList<Concert> = ArrayList()
    private val visibleConcerts: ArrayList<Concert> = ArrayList()
    private val ratings: HashMap<String, Float> = HashMap()
    private val rows: ArrayList<String> = ArrayList()
    private var loading: Boolean = true
    private var loadFailed: Boolean = false
    private var requestNumber: Int = 0
    private var defaultSort: String = "Newest"
    private val sorts = arrayOf("Newest", "Oldest", "Highest Rated", "Lowest Rated")
    private val filters = arrayOf("All concerts", "Past concerts", "Upcoming concerts")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.homeRoot)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        preferencesModel = PreferencesModel(this)
        searchInput = findViewById<EditText>(R.id.concertSearchInput)
        sortSpinner = findViewById<Spinner>(R.id.discoverySortSpinner)
        filterSpinner = findViewById<Spinner>(R.id.discoveryFilterSpinner)
        status = findViewById<TextView>(R.id.discoveryStatus)
        val list = findViewById<ListView>(R.id.discoveryList)

        // Connects the concert list to the xml row layout
        adapter = ArrayAdapter(this, R.layout.discovery_concert_item, rows)
        list.adapter = adapter
        setupSpinner(sortSpinner, sorts)
        setupSpinner(filterSpinner, filters)
        defaultSort = preferencesModel.getDefaultSort()
        sortSpinner.setSelection(sorts.indexOf(defaultSort).coerceAtLeast(0))

        // Updates the concert list when a search is present
        findViewById<Button>(R.id.discoverySearchButton).setOnClickListener {
            showConcerts()
        }
        // Opens the add concert and profile screens.
        findViewById<Button>(R.id.discoveryAddButton).setOnClickListener {
            startActivity(Intent(this, AddConcertActivity::class.java))
        }
        findViewById<Button>(R.id.discoveryProfileButton).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        // Opens the details screen and passes the selected concert ID.
        list.setOnItemClickListener { parent, view, position, id ->
            val concert: Concert = visibleConcerts[position]
            val intent = Intent(this, ConcertDetailsActivity::class.java)
            intent.putExtra(WriteReviewActivity.EXTRA_CONCERT_ID, concert.concertId)
            startActivity(intent)
        }

        adView = findViewById<AdView>(R.id.discoveryAdView)
        MobileAds.initialize(this)
        val request: AdRequest = AdRequest.Builder().build()
        adView.loadAd(request)
    }

    // Populates a spinner and updates the list when an option is selected.
    private fun setupSpinner(spinner: Spinner, options: Array<String>) {
        val spinnerAdapter: ArrayAdapter<String> = ArrayAdapter(
            this, android.R.layout.simple_spinner_item, options
        )

        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = spinnerAdapter

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                if (view is TextView) {
                    view.setTextColor(getColor(R.color.text_primary))
                }
                showConcerts()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    // Refreshes the concert list and checks for changes to the saved sorting preference.
    override fun onResume() {
        super.onResume()
        adView.resume()

        if (!AuthModel().isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        val savedSort: String = preferencesModel.getDefaultSort()

        if (savedSort != defaultSort) {
            defaultSort = savedSort
            sortSpinner.setSelection(sorts.indexOf(defaultSort).coerceAtLeast(0))
        }

        loadConcerts()
    }

    // Retrieves concerts and their average ratings from Firebase.
    private fun loadConcerts() {
        requestNumber++
        val currentRequest: Int = requestNumber
        loading = true
        loadFailed = false
        concerts.clear()
        ratings.clear()
        showConcerts()

        concertModel.getConcerts { results ->
            if (currentRequest != requestNumber || isFinishing || isDestroyed)
                return@getConcerts

            if (results == null) {
                loadFailed = true
                loading = false
                showConcerts()
            } else {
                concerts.addAll(results)
                var remaining: Int = concerts.size

                if (remaining == 0) {
                    loading = false
                    showConcerts()
                }

                // Gets the average rating for each concert.
                for (concert in concerts) {
                    reviewModel.getAverageRating(concert.concertId) { rating ->
                        if (currentRequest != requestNumber || isFinishing || isDestroyed)
                            return@getAverageRating

                        if (rating != null)
                            ratings[concert.concertId] = rating

                        remaining--

                        if (remaining == 0) {
                            loading = false
                            showConcerts()
                        }
                    }
                }
            }
        }
    }

    // Searches, filters, and sorts concerts based on the selected options.
    private fun showConcerts() {
        if (!::adapter.isInitialized || sortSpinner.selectedItem == null || filterSpinner.selectedItem == null) return
        rows.clear()
        visibleConcerts.clear()
        if (loading || loadFailed) {
            status.text = if (loading) "Loading concerts..." else "Unable to load concerts."
            adapter.notifyDataSetChanged()
            return
        }

        // Filters concerts by the search text and selected date range.
        val search: String = searchInput.text.toString().trim()
        val today: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val filter: String = filterSpinner.selectedItem.toString()
        for (concert in concerts) {
            val matches: Boolean = concert.artist.contains(search, ignoreCase = true) ||
                    concert.venue.contains(search, ignoreCase = true) ||
                    concert.location.contains(search, ignoreCase = true)
            val matchesFilter: Boolean = when (filter) {
                "Past concerts" -> concert.date.isNotEmpty() && concert.date < today
                "Upcoming concerts" -> concert.date.isNotEmpty() && concert.date >= today
                else -> true
            }
            if (matches && matchesFilter) visibleConcerts.add(concert)
        }

        // Sorts the filtered concerts by date or rating.
        val sort: String = sortSpinner.selectedItem.toString()
        if (sort == "Newest") visibleConcerts.sortByDescending { it.date }
        else if (sort == "Oldest") visibleConcerts.sortBy { it.date }
        else if (sort == "Highest Rated") visibleConcerts.sortByDescending {
            ratingForSort(
                it,
                true
            )
        }
        else if (sort == "Lowest Rated") visibleConcerts.sortBy { ratingForSort(it, false) }

        // Formats concert information for each row in the ListView.
        for (concert in visibleConcerts) {
            val rating: Float? = ratings[concert.concertId]
            val ratingText: String = if (rating == null) {
                "Rating unavailable"
            } else if (rating == 0f) "No ratings yet"
            else String.format(Locale.US, "%.1f / 5", rating)
            rows.add("${concert.artist}\n${concert.venue} · ${concert.location}\n${concert.date} · $ratingText")
        }
        status.text = if (rows.isEmpty()) "No concerts found" else "${rows.size} concert(s)"
        adapter.notifyDataSetChanged()
    }

    // Unrated concerts go last, whichever rating sort is selected.
    private fun ratingForSort(concert: Concert, highest: Boolean): Float {
        val rating: Float? = ratings[concert.concertId]
        if (rating == null || rating == 0f) return if (highest) -1f else 6f
        return rating
    }

    override fun onPause() {
        adView.pause()
        super.onPause()
    }

    override fun onDestroy() {
        adView.destroy()
        super.onDestroy()
    }

}