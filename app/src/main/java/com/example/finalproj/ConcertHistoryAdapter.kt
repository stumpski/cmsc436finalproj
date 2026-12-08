package com.example.finalproj

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.RatingBar
import android.util.Log

class ConcertHistoryAdapter : ArrayAdapter<ConcertHistory> {

    private val history: ArrayList<ConcertHistory>

    constructor(context: Context, history: ArrayList<ConcertHistory>) : super(context, R.layout.concert_layout, history) {
        this.history = history
    }

    override fun getView(position: Int, convertView: View?, parent:ViewGroup): View {

        var row: View

        if (convertView == null) {
            val inflater: LayoutInflater = LayoutInflater.from(context)

            row = inflater.inflate(R.layout.concert_layout, parent, false)
        }
        else {
            row = convertView
        }

        val item: ConcertHistory = history[position]

        val artistTextView: TextView = row.findViewById<TextView>(R.id.artistTextView)
        val venueTextView: TextView = row.findViewById<TextView>(R.id.venueTextView)
        val dateTextView: TextView = row.findViewById<TextView>(R.id.dateTextView)
        val concertRatingBar: RatingBar = row.findViewById<RatingBar>(R.id.concertRatingBar)

        artistTextView.text = item.concert.artist
        venueTextView.text = item.concert.venue
        dateTextView.text = item.concert.date
        concertRatingBar.rating = item.review.rating

        return row
    }

}
