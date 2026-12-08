package com.example.finalproj

import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class ConcertModel {

    private val database: DatabaseReference =
        FirebaseDatabase.getInstance().getReference("concerts")

    fun addConcert(concert: Concert, callback: (Boolean) -> Unit) {
        val id: String? = database.push().key

        if ( id == null) {
            callback(false)
            return
        }

        val newConcert: Concert = Concert(
            id, concert.artist, concert.venue, concert.location,
            concert.latitude, concert.longitude, concert.date
        )

        database.child(id).setValue(newConcert).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                callback(true)
            }
            else {
                callback(false)
            }
        }
    }

    fun getConcert(id: String, callback: (Concert?) -> Unit) {
        database.child(id).addListenerForSingleValueEvent(
            object: ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val concert: Concert? = snapshot.getValue(Concert::class.java)

                    callback(concert)
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(null)
                }
            }
        )
    }

    fun getConcerts(callback: (ArrayList<Concert>?) -> Unit) {
        database.addListenerForSingleValueEvent(
            object: ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val concerts: ArrayList<Concert> = ArrayList()

                    for (child in snapshot.children) {
                        val concert: Concert? =
                            child.getValue(Concert::class.java)

                        if (concert != null) {
                            concerts.add(concert)
                        }
                    }

                    callback(concerts)
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(null)
                }
            }
        )
    }

    fun searchConcerts(search: String, callback: (ArrayList<Concert>?) -> Unit) {
        getConcerts ({concerts ->
            if (concerts == null) {
                callback(null)
            }
            else {
                val results: ArrayList<Concert> = ArrayList()

                for (concert in concerts) {
                    if (concert.artist.contains(search, ignoreCase = true) ||
                        concert.venue.contains(search, ignoreCase = true)) {
                        results.add(concert)
                    }
                }

                callback(results)
            }
        })
    }
}