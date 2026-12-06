package com.example.sipengembangandiridtedi

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.sipengembangandiridtedi.data.local.SessionManager
import com.example.sipengembangandiridtedi.navigation.AppNavHost
import com.example.sipengembangandiridtedi.ui.theme.AppTheme

/**
 * Activity 1 (Launcher & Auth):
 * Mengecek sesi login tersimpan di SharedPreferences (auto-login).
 * Jika belum login, menampilkan alur Landing -> Login -> Register -> OTP -> Reset Password.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Auto-login jika token sudah tersimpan di penyimpanan internal (SharedPreferences)
        if (SessionManager(this).isLoggedIn()) {
            bukaHome()
            return
        }

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )

        setContent {
            AppTheme {
                AppNavHost(onAuthSuccess = { bukaHome() })
            }
        }
    }

    private fun bukaHome() {
        val intent = Intent(this, HomeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
