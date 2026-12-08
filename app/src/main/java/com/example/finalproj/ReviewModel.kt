package com.example.finalproj

import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class ReviewModel {

    private val database: DatabaseReference =
        FirebaseDatabase.getInstance().getReference("reviews")

    fun addReview(review: Review, callback: (Boolean) -> Unit) {
        val id: String? = database.push().key

        if (id == null) {
            callback(false)
            return
        }

        val newReview: Review = Review(
            id, review.userId,
            review.concertId, review.rating, review.comment
        )

        database.child(id).setValue(newReview).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                callback(true)
            }
            else {
                callback(false)
            }
        }
    }

    fun getReview(id: String, callback: (Review?) -> Unit) {
        database.child(id).addListenerForSingleValueEvent(
            object: ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val review: Review? = snapshot.getValue(Review::class.java)

                    callback(review)
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(null)
                }
            }
        )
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

    fun deleteReview(id: String, callback: (Boolean) -> Unit) {
        if (id.isEmpty()) {
            callback(false)
            return
        }

        database.child(id).removeValue()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true)
                }
                else {
                    callback(false)
                }
            }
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