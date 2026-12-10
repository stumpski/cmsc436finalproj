package com.example.finalproj

import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

/*
USEFUL FUNCTIONS:

addReview(): Takes in a review and callback. It will take the review passed in a put it in firebase.
             The callback function passed in should be the code you want to execute if the
             firebase setValue fails (false) or passes (true)

getReview(): Takes in a reviewId string and a callback function. It will look through the firebase
             database and place the review queried into the callback functions parameter.

getConcertReviews(): Takes in a concertId and a callback function. The reviews associated with the
                     concertId are placed into an ArrayList<Review> where they will then be passed into
                     the callback function.

getUserReviews(): Same concept as getConcertReviews but with a userId instead
 */
class ReviewModel {

    private val database: DatabaseReference =
        FirebaseDatabase.getInstance().getReference("reviews")

    fun addReview(review: Review, callback: (Boolean) -> Unit) {

        database.orderByChild("userId")
            .equalTo(review.userId)
            .addListenerForSingleValueEvent(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {

                    for (child in snapshot.children) {
                        val existingReview = child.getValue(Review::class.java)

                        if (existingReview?.concertId == review.concertId) {
                            callback(false)
                            return
                        }
                    }

                    val id: String? = database.push().key

                    if (id == null) {
                        callback(false)
                        return
                    }

                    val newReview = Review(
                        reviewId = id, concertId = review.concertId,
                        userId = review.userId, rating = review.rating,
                        comment = review.comment
                    )

                    database.child(id).setValue(newReview)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                callback(true)
                            }
                            else {
                                callback(false)
                            }
                        }
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(false)
                }
            })
    }

    fun getConcertReviews(concertId: String, callback: (ArrayList<Review>?) -> Unit) {
        database.orderByChild("concertId").equalTo(concertId)
            .addListenerForSingleValueEvent( object: ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val reviews: ArrayList<Review> = ArrayList()

                    for (child in snapshot.children) {
                        val review: Review? = child.getValue(Review::class.java)

                        if (review != null) {
                            reviews.add(review)
                        }
                    }

                    callback(reviews)
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(null)
                }
            })
    }

    fun getUserReviews(userId: String, callback: (ArrayList<Review>?) -> Unit) {
        database.orderByChild("userId").equalTo(userId)
            .addListenerForSingleValueEvent( object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val reviews: ArrayList<Review> = ArrayList()

                    for (child in snapshot.children) {
                        val review: Review? = child.getValue(Review::class.java)

                        if (review != null) {
                            reviews.add(review)
                        }
                    }

                    callback(reviews)
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(null)
                }
            })
    }

    fun getAverageRating (concertId: String, callback: (Float?) -> Unit) {
        getConcertReviews(concertId, {reviews ->
            if (reviews == null) {
                callback(null)
            }
            else if (reviews.isEmpty()) {
                callback(0f)
            }
            else {
                var total = 0f

                for (review in reviews) {
                    total += review.rating
                }

                val average = total / reviews.size

                callback(average)
            }
        })
    }

}