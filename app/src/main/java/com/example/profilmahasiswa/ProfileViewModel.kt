package com.example.profilmahasiswa

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.core.content.edit
import java.io.File
import java.io.FileOutputStream

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val sharedPreferences = application.getSharedPreferences("user_profile", Context.MODE_PRIVATE)

    var email by mutableStateOf(sharedPreferences.getString("email", "ari.yuka@student.ac.id") ?: "ari.yuka@student.ac.id")
    var telepon by mutableStateOf(sharedPreferences.getString("telepon", "+62 857-1234-5678") ?: "+62 857-1234-5678")
    var alamat by mutableStateOf(sharedPreferences.getString("alamat", "Surabaya, Jawa Timur") ?: "Surabaya, Jawa Timur")
    
    // Ambil path gambar dari SharedPreferences dan ubah ke Uri
    var profileImageUri by mutableStateOf<Uri?>(sharedPreferences.getString("profile_image_path", null)?.let { Uri.fromFile(File(it)) })

    fun updateProfile(newEmail: String, newTelepon: String, newAlamat: String, newImageUri: Uri?) {
        var finalImagePath: String? = sharedPreferences.getString("profile_image_path", null)

        // Jika ada URI baru (berarti user baru saja memilih foto dari galeri)
        if (newImageUri != null && newImageUri != profileImageUri) {
            finalImagePath = saveImageToInternalStorage(newImageUri)
        }

        email = newEmail
        telepon = newTelepon
        alamat = newAlamat
        profileImageUri = finalImagePath?.let { Uri.fromFile(File(it)) }
        
        sharedPreferences.edit(commit = true) {
            putString("email", newEmail)
            putString("telepon", newTelepon)
            putString("alamat", newAlamat)
            putString("profile_image_path", finalImagePath)
        }
    }

    private fun saveImageToInternalStorage(uri: Uri): String? {
        val context = getApplication<Application>().applicationContext
        val fileName = "profile_picture.jpg"
        val file = File(context.filesDir, fileName)

        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(file).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
