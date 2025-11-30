package com.inventaris.app.controller

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.inventaris.app.utils.FirebaseUtils

class AuthController {

    private val auth = FirebaseUtils.auth

    fun register(email: String, password: String): Task<AuthResult> {
        return auth.createUserWithEmailAndPassword(email, password)
    }

    fun login(email: String, password: String): Task<AuthResult> {
        return auth.signInWithEmailAndPassword(email, password)
    }

    fun logout() {
        auth.signOut()
    }

    fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }
}
