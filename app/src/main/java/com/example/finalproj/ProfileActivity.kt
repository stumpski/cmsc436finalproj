package com.example.finalproj

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {

    private val authModel: AuthModel = AuthModel()
    private val concertModel: ConcertModel = ConcertModel()
    private val reviewModel: ReviewModel = ReviewModel()
    private lateinit var preferencesModel: PreferencesModel

    private lateinit var usernameTextView: TextView
    private lateinit var concertCountTextView: TextView
    private lateinit var averageRatingTextView: TextView
    private lateinit var emptyHistoryTextView: TextView
    private lateinit var concertHistoryListView: ListView
    private lateinit var settingsButton: ImageButton

    private val history: ArrayList<ConcertHistory> = ArrayList()
    private lateinit var adapter: ConcertHistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        preferencesModel = PreferencesModel(this)

        usernameTextView = findViewById<TextView>(R.id.usernameTextView)
        concertCountTextView = findViewById<TextView>(R.id.concertCountTextView)
        averageRatingTextView = findViewById<TextView>(R.id.averageRatingTextView)
        emptyHistoryTextView = findViewById<TextView>(R.id.emptyHistoryTextView)
        concertHistoryListView = findViewById<ListView>(R.id.concertHistoryListView)
        settingsButton = findViewById<ImageButton>(R.id.settingsButton)

        adapter = ConcertHistoryAdapter(this, history)
        concertHistoryListView.adapter = adapter

        settingsButton.setOnClickListener {
            val intent: Intent = Intent(this, SettingActivity::class.java)
            startActivity(intent)
        }
        findViewById<ImageButton>(R.id.profileBackButton).setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()

        val userId: String? = authModel.getUserId()

        if (userId == null) {
            val intent: Intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
        else {
            loadUsername(userId)
            loadConcertHistory(userId)
        }

    }

    fun loadUsername(userId: String) {
        authModel.getUsername(userId, { username ->
            if (username != null) {
                usernameTextView.text = "@$username"
            }
            else {
                usernameTextView.text = "Unknown User"
            }

        })
    }

    fun loadConcertHistory(userId: String) {
        reviewModel.getUserReviews(userId, { reviews ->
            if (reviews == null) {
                Toast.makeText(this, "Unable to load reviews", Toast.LENGTH_SHORT).show()
            }
            else {
                updateStatistics(reviews)

                if (reviews.isEmpty()) {
                    history.clear()
                    adapter.notifyDataSetChanged()

                    emptyHistoryTextView.visibility = View.VISIBLE
                }
                else {
                    emptyHistoryTextView.visibility = View.GONE
                    loadConcerts(reviews)
                }
            }
        })
    }

    fun loadConcerts(reviews: ArrayList<Review>) {
        concertModel.getConcerts { concerts ->
            if (concerts == null) {
                Toast.makeText(this, "Unable to load concerts", Toast.LENGTH_SHORT).show()
            }
            else {
                history.clear()

                for (review in reviews) {
                    for (concert in concerts) {
                        if (review.concertId == concert.concertId) {
                            val item: ConcertHistory = ConcertHistory(concert, review)

                            history.add(item)
                            break
                        }
                    }
                }
                sortConcertHistory()

                concertHistoryListView.visibility = View.VISIBLE
                adapter.notifyDataSetChanged()
            }
        }
    }

    fun updateStatistics(reviews: ArrayList<Review>) {
        var totalRating: Float = 0f
        val concertIds: ArrayList<String> = ArrayList()

        for (review in reviews) {
            totalRating += review.rating

            if (!concertIds.contains(review.concertId)) {
                concertIds.add(review.concertId)
            }
        }

        concertCountTextView.text = concertIds.size.toString()

        if (reviews.isEmpty()) {
            averageRatingTextView.text = "--"
        }
        else {
            val average: Float = totalRating / reviews.size
            averageRatingTextView.text = String.format("%.1f", average)
        }
    }

    fun sortConcertHistory() {

        val sort: String = preferencesModel.getDefaultSort()

        if (sort == "Newest") {
            history.sortByDescending { item: ConcertHistory -> item.concert.date  }
        }
        else if (sort == "Oldest") {
            history.sortBy { item: ConcertHistory -> item.concert.date  }
        }
        else if (sort == "Highest Rated") {
            history.sortByDescending { item: ConcertHistory -> item.review.rating  }
        }
        else if (sort == "Lowest Rated") {
            history.sortBy { item: ConcertHistory -> item.review.rating  }
        }
    }

}