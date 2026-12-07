package com.example.finalproj

class Review {

    // Example of what the class could look like
    data class Review(
        val uid: String = "",
        val concertId: String = "",
        val userId: String = "",
        val rating: Float = 0f,
        val comment: String = ""
    )
}