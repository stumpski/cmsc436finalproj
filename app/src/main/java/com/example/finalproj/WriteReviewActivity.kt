package com.example.finalproj

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.ImageButton

class WriteReviewActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_CONCERT_ID = "com.example.finalproj.CONCERT_ID"
        const val EXTRA_CONCERT_TITLE = "com.example.finalproj.CONCERT_TITLE"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_write_review)
        findViewById<ImageButton>(R.id.writeReviewBackButton).setOnClickListener {
            finish()
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // concert id from adding a concert
        val concertId = intent.getStringExtra(EXTRA_CONCERT_ID)
        if (concertId.isNullOrBlank()) {
            Toast.makeText(this, R.string.review_missing_concert, Toast.LENGTH_LONG).show()
            finish()
            return
        }
        // get concert title
        val concertTitle = intent.getStringExtra(EXTRA_CONCERT_TITLE)
        if (!concertTitle.isNullOrBlank()) {
            val concertLabel = findViewById<TextView>(R.id.reviewConcertTextView)
            concertLabel.text = concertTitle
            concertLabel.visibility = View.VISIBLE
        }

        // get inputs + model to submit reviews to database
        val ratingBar = findViewById<RatingBar>(R.id.reviewRatingBar)
        val ratingLabel = findViewById<TextView>(R.id.reviewRatingTextView)
        val commentInput = findViewById<EditText>(R.id.reviewCommentEditText)
        val submitButton = findViewById<Button>(R.id.submitReviewButton)
        val authModel = AuthModel()

        // handle ratings
        ratingBar.setOnRatingBarChangeListener { bar, rating, bool ->
            val hasRating = rating >= 1f
            submitButton.isEnabled = hasRating
            // dim if theres no stars selected
            submitButton.alpha = if (hasRating) 1f else 0.55f
            ratingLabel.text = if (hasRating) {
                getString(R.string.review_rating_value, rating.toInt(), bar.numStars)
            } else {
                getString(R.string.review_rating_prompt)
            }
        }

        // do nothing if input is not valid
        submitButton.setOnClickListener {
            val userId = authModel.getUserId()
            if (userId == null) {
                Toast.makeText(this, R.string.review_sign_in_required, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // create a review from user input
            val review = Review(
                concertId = concertId,
                userId = userId,
                rating = ratingBar.rating,
                comment = commentInput.text.toString().trim()
            )
            // now we must add the review to firebase and go back to diff screen!
            val reviewModel = ReviewModel()

            submitButton.isEnabled = false
            reviewModel.addReview(review) { success ->
                if (success) {
                    Log.d("WriteReviewActivity", "Saved review for concert: $concertId")
                    Toast.makeText(this, "Review saved.", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    // No dup reviews when firebase is loading
                    submitButton.isEnabled = true
                    Toast.makeText(this, "Couldn't save review", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
