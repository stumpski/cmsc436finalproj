package com.example.finalproj

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.FirebaseDatabase
import com.example.finalproj.User

class AuthModel {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()

    fun register ( email: String, password: String, username: String,
                   callback: (Boolean, String?) -> Unit) {
        // Creates an account in firebase auth using email and password
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {
                    val userId = auth.currentUser!!.uid
                    val user: User = User(userId, username, email)

                    // Adds the username to the correct user's database entry
                    database.getReference("users").child(userId)
                        .setValue(user)
                        .addOnCompleteListener { databaseTask ->
                            callback(
                                databaseTask.isSuccessful,
                                databaseTask.exception?.message
                            )
                        }
                }
                else {
                    callback(false, task.exception?.message)
                }
            }
    }

    fun login ( email: String, password: String,
                callback: (Boolean, String?) -> Unit) {

        // Users login using email and password
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                callback(
                    task.isSuccessful,
                    task.exception?.message
                )
            }
    }

    fun logout () {
        auth.signOut()
    }

    // Returns FirebaseUser in case there is a need for accessing variables like uid
    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }

    // Returns the uid of the current user
    fun getUserId(): String? {
        return auth.currentUser?.uid
    }

    fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    // Gets the username from the database entry associated with the uid
    fun getUsername(userId: String, callback: (String?) -> Unit) {
        database.getReference("users")
            .child(userId)
            .child("username")
            .get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(task.result.getValue(String::class.java))
                }
                else {
                    callback(null)
                }
            }
    }

}