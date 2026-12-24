package com.tervixa.wavemuzix.data

import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

object FirebaseGuard {
    fun isReady(): Boolean {
        return try {
            FirebaseApp.getInstance()
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun safeCurrentUser(): FirebaseUser? {
        if (!isReady()) return null
        return try {
            Firebase.auth.currentUser
        } catch (_: Throwable) {
            null
        }
    }
}
