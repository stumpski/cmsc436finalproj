package com.example.finalproj

import com.google.firebase.database.FirebaseDatabase

class TestData {

    private val database: FirebaseDatabase =
        FirebaseDatabase.getInstance()

    fun addTestData() {

        val userId: String = "8ZHOefX6qJh6VkgS9cnllXHtk312"

        val concert1: Concert = Concert(
            "testConcert1",
            "Coldplay",
            "Capital One Arena",
            "Washington, DC",
            38.898,
            -77.021,
            "2026-10-15",
        )

        val concert2: Concert = Concert(
            "testConcert2",
            "The Weeknd",
            "Northwest Stadium",
            "Landover, MD",
            38.908,
            -76.864,
            "2026-09-20",
        )

        val concert3: Concert = Concert(
            "testConcert3",
            "Drake",
            "Capital One Arena",
            "Washington, DC",
            38.898,
            -77.021,
            "2026-08-12",
        )

        val review1: Review = Review(
            "testReview1",
            concert1.concertId,
            userId,
            5.0f,
            "One of the best concerts I have been to."
        )

        val review2: Review = Review(
            "testReview2",
            concert2.concertId,
            userId,
            4.5f,
            "Great performance and atmosphere."
        )

        val review3: Review = Review(
            "testReview3",
            concert3.concertId,
            userId,
            3.5f,
            "Good concert but the sound could have been better."
        )

        database.getReference("concerts")
            .child(concert1.concertId).setValue(concert1)

        database.getReference("concerts")
            .child(concert2.concertId).setValue(concert2)

        database.getReference("concerts")
            .child(concert3.concertId).setValue(concert3)

        database.getReference("reviews")
            .child(review1.concertId).setValue(review1)

        database.getReference("reviews")
            .child(review2.concertId).setValue(review2)

        database.getReference("reviews")
            .child(review3.concertId).setValue(review3)
    }
}