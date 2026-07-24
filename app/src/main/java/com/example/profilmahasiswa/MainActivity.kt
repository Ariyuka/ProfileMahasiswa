package com.example.profilmahasiswa

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.profilmahasiswa.screens.ProfileEditScreen
import com.example.profilmahasiswa.screens.ProfileScreen
import com.example.profilmahasiswa.ui.theme.ProfilMahasiswaTheme

/**
 * MainActivity - Entry point aplikasi.
 *
 * Di Jetpack Compose, kita tidak lagi menggunakan XML layout.
 * Semua UI didefinisikan sebagai fungsi @Composable di dalam setContent { }.
 */
class MainActivity : ComponentActivity() {
    private val profileViewModel: ProfileViewModel by viewModels()
    private var startScreen by mutableStateOf("edit") // Default ke edit seperti sebelumnya

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // Menggunakan full screen edge-to-edge

        handleIntent(intent)

        setContent {
            // Theme membungkus seluruh UI agar konsisten
            ProfilMahasiswaTheme {
                // Navigasi sederhana berdasarkan intent
                if (startScreen == "view") {
                    ProfileScreen(
                        viewModel = profileViewModel,
                        onNavigateToEdit = { startScreen = "edit" }
                    )
                } else {
                    ProfileEditScreen(
                        viewModel = profileViewModel,
                        onNavigateToView = { startScreen = "view" }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent) {
        val shortcut = intent.getStringExtra("shortcut")
        if (shortcut != null) {
            startScreen = shortcut
        }
    }
}
