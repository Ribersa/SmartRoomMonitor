package com.smartroommonitor.data.user

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.database.FirebaseDatabase
import com.smartroommonitor.domain.model.Role
import kotlinx.coroutines.tasks.await

/** Isi `users/{uid}` yang dipakai aplikasi (SRS v1.0 §7.1, PRD F6). */
data class UserProfile(
    val role: Role = Role.Unknown,
    val name: String? = null,
)

class UserRepository(private val context: Context) {

    /**
     * Membaca `users/{uid}` sekali: `role` + `name`.
     * `Role.Unknown` bila rules menolak, data tidak ada, atau Firebase belum siap.
     */
    suspend fun fetch(uid: String): UserProfile {
        if (FirebaseApp.getApps(context).isEmpty()) return UserProfile()
        return try {
            val snapshot = FirebaseDatabase.getInstance()
                .getReference("users").child(uid)
                .get().await()
            UserProfile(
                role = Role.from(snapshot.child("role").getValue(String::class.java)),
                name = snapshot.child("name").getValue(String::class.java)?.takeIf { it.isNotBlank() },
            )
        } catch (e: Exception) {
            UserProfile()
        }
    }
}
