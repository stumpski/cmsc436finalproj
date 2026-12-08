package com.example.finalproj

import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

/*
USEFUL FUNCTIONS:
addConcert(): Takes in a concert and a callback function. This function will take the concert you created
              and add it to firebase so it is stored. The callback will be the logic you want to execute.
              For instance, if it returns (true, concertId) you might want to print the concertId

getConcert(): This takes in a concertId and a callback function.
              It finds the concert with the concertId in firebase and passes it into the callback function

getConcerts(): Takes in a callback function. It will get all the concerts in firebase and pass the
               arraylist into the callback function.

searchConcerts(): Takes in a string for the search query and callback function.
                  Not sure if we are going to have search functionality but this checks a query
                  against the venues and artists of the concerts in firebase
 */

class ConcertModel {

    private val database: DatabaseReference =
        FirebaseDatabase.getInstance().getReference("concerts")

    fun addConcert(concert: Concert, callback: (Boolean, String?) -> Unit) {
        val concertId: String? = database.push().key

        if ( concertId == null) {
            callback(false, null)
            return
        }

        val newConcert: Concert = Concert(
            concertId, concert.artist, concert.venue, concert.location,
            concert.latitude, concert.longitude, concert.date
        )

        database.child(concertId).setValue(newConcert).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                callback(true, concertId)
            }
            else {
                callback(false, null)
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