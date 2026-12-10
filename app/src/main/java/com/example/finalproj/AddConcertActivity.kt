package com.example.finalproj

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.util.Log
import android.widget.Button
import android.widget.CalendarView
import android.widget.EditText
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.widget.Toast
import android.widget.ImageButton


class AddConcertActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_concert)
        findViewById<ImageButton>(R.id.addConcertBackButton).setOnClickListener {
            finish()
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // inputs + editable fields
        val artistInput = findViewById<EditText>(R.id.artistEditText)
        val venueInput = findViewById<EditText>(R.id.venueEditText)
        val locationInput = findViewById<EditText>(R.id.locationEditText)
        val calendar = findViewById<CalendarView>(R.id.concertCalendarView)
        val dateLabel = findViewById<TextView>(R.id.selectedDateTextView)
        val saveButton = findViewById<Button>(R.id.saveConcertButton)

        // set up format for date label
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        var selectedDate = dateFormat.format(Date(calendar.date))
        dateLabel.text = selectedDate

        // handle changing date on calendarview
        calendar.setOnDateChangeListener { calview, year, month, day ->
            selectedDate = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)
            dateLabel.text = selectedDate
        }

        // handle saving after user input is complete for adding a concert
        saveButton.setOnClickListener {
            val artist = artistInput.text.toString().trim()
            val venue = venueInput.text.toString().trim()
            val location = locationInput.text.toString().trim()

            if (artist.isBlank()) {
                artistInput.error = "Enter an artist"
            }
            if (venue.isBlank()) {
                venueInput.error = "Enter a venue"
            }
            if (location.isBlank()) {
                locationInput.error = "Enter a city or location"
            }

            // do not process if any field is blank
            if (artist.isBlank() || venue.isBlank() || location.isBlank()) {
                return@setOnClickListener
            }

            // add a concert for this user
            val concert = Concert(
                artist = artist,
                venue = venue,
                location = location,
                date = selectedDate
            )
            // now we must add concert to firebase
            val concertModel = ConcertModel()

            saveButton.isEnabled = false
            concertModel.addConcert(concert) { success, concertId ->
                if (success && concertId != null) {
                    Log.d("AddConcertActivity", "Saved concert: $concertId")
                    startActivity(Intent(this, WriteReviewActivity::class.java).apply {
                        // passes id to review so review is attached to concert on firebase
                        putExtra(WriteReviewActivity.EXTRA_CONCERT_ID, concertId)
                        // displays artist and venue on review page
                        putExtra(WriteReviewActivity.EXTRA_CONCERT_TITLE, "$artist · $venue")
                    })
                    // Added in so app goes back to home screen after reviewing
                    finish()
                } else {
                    // Makes it so dup concerts wont save while firebase is processing
                    saveButton.isEnabled = true
                    Toast.makeText(this, "Couldn't save concert", Toast.LENGTH_SHORT).show()
                }
            }
            // placeholder to see if it works
            Log.d("AddConcertActivity", "Form validated: $concert")
        }

    }
}