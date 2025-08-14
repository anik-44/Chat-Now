package com.anik.chatnow.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.anik.chatnow.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.storage.storage
import io.github.jan.supabase.storage.upload
import kotlinx.coroutines.tasks.await
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val supabaseClient: SupabaseClient,
    @ApplicationContext private val context: Context,
) : UserRepository {

    override suspend fun uploadProfileImage(uri: Uri): Result<String> {
        val uid = auth.currentUser?.uid
        val file = getFileFromUri(context, uri)
        return try {
            val bucket = supabaseClient.storage["profile-images"]
            val filePath = "profile_images/${uid}.jpg"
            bucket.upload(path = filePath, file = file, upsert = true)
            val publicUrl = bucket.publicUrl(filePath)
            Result.success(publicUrl)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            file.delete()
        }
    }

    private fun getFileFromUri(context: Context, uri: Uri): File {
        val inputStream = context.contentResolver.openInputStream(uri)
        val tempFile = File.createTempFile("upload", ".jpg")
        inputStream?.use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
            }
        }
        return tempFile
    }

    override suspend fun createProfile(
        name: String,
        imageUrl: String,
        thumbnail: String,
        status: String,
        onlineStatus: Boolean,
    ) {
        try {
            val uid = auth.currentUser?.uid
            if (uid != null) {
                val user = createUser(name, uid, imageUrl, imageUrl, status, onlineStatus)
                firestore.collection("users").document(uid).set(user).await()
                Result.success(Unit)
            } else {
                Result.failure<Unit>(exception = Exception("User not Found"))
            }
        } catch (e: Exception) {
            Result.failure<Unit>(e)
        }
    }

    override suspend fun setOnlineStatus(isOnline: Boolean) {
        val users = firestore.collection("users")

        val uid = auth.currentUser?.uid
        val data = if (isOnline) {
            mapOf(
                "onlineStatus" to isOnline,
            )
        } else {
            mapOf(
                "onlineStatus" to isOnline, "lastSeen" to System.currentTimeMillis()
            )
        }

        try {
            users.document(uid!!).update(data).await()
        } catch (e: Exception) {
            Log.e("Chat", e.message.toString())
        }
    }

    fun createUser(
        name: String,
        uid: String = "",
        imageUrl: String = "",
        thumbnail: String = "",
        status: String = "",
        onlineStatus: Boolean = false,
    ): User {
        return User(
            name = name,
            uid = uid,
            imageUrl = imageUrl,
            thumbNail = thumbnail,
            status = if (status.isEmpty()) "Hey there !" else status,
            onlineStatus = onlineStatus,
            lastSeen = System.currentTimeMillis(),
            chatIds = listOf()
        )
    }
}