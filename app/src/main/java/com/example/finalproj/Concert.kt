package com.example.finalproj

class Concert(
    val concertId: String = "",
    val artist: String = "",
    val venue: String = "",
    val location: String = "",
    val latitude: Double = 0.0,     // Need long and lat for google maps
    val longitude: Double = 0.0,
    val date: String = "",
)